package hospital.service;

import hospital.model.Appointment;
import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.model.PaymentTransaction;
import hospital.model.TimeSlot;

/**
 * Coordinates appointment booking, cancellation, rescheduling, and check-in workflows.
 * Depends on service abstractions injected through the constructor (DIP) and delegates
 * refund calculation and notification dispatch to dedicated collaborators (SRP).
 */
public class AppointmentMgr {
    private int holdDurationMinutes;
    private String currentSessionId;
    private SlotRepository slotRepository;
    private PaymentProcessor paymentProcessor;
    private AppointmentRepository appointmentRepository;
    private AuditLogger auditLogger;
    private NotificationService notificationService;
    private CancellationPolicy cancellationPolicy;
    private PatientRepository patientRepository;
    private String lastMessage;
    private double lastRefundAmount;

    public AppointmentMgr(SlotRepository slotRepository, PaymentProcessor paymentProcessor,
                          AppointmentRepository appointmentRepository, AuditLogger auditLogger,
                          NotificationService notificationService, CancellationPolicy cancellationPolicy,
                          PatientRepository patientRepository) {
        this.holdDurationMinutes = 10;
        this.currentSessionId = "SESSION-1";
        this.slotRepository = slotRepository;
        this.paymentProcessor = paymentProcessor;
        this.appointmentRepository = appointmentRepository;
        this.auditLogger = auditLogger;
        this.notificationService = notificationService;
        this.cancellationPolicy = cancellationPolicy;
        this.patientRepository = patientRepository;
        this.lastMessage = "Ready";
        this.lastRefundAmount = 0;
    }

    public AppointmentMgr(SlotRepository slots, PaymentProcessor payments, AppointmentRepository database,
                          AuditLogger audit, NotificationChannel[] channels, Patient patient) {
        this(slots, payments, database, audit, new NotificationDispatcher(channels),
                new CancellationPolicy(24, 50.0), new PatientDirectory(new Patient[] { patient }, 10));
    }

    public TimeSlot[] searchSlots(String specialty, String location, String date) {
        return slotRepository.searchSlots(specialty, location, date);
    }

    public boolean holdSlot(String patientId, String slotId) {
        TimeSlot slot = slotRepository.findSlot(slotId);
        if (slot == null || !slot.placeHold(patientId, holdDurationMinutes)) {
            lastMessage = "Slot not found or already reserved.";
            auditLogger.record(patientId, "BOOKING_HOLD_FAILED", "TimeSlot", slotId, "DENIED");
            return false;
        }
        return true;
    }

    public Appointment bookAppointment(String patientId, String slotId, String complaint,
                                       String paymentDetails, int hoursUntilVisit) {
        Patient patient = patientRepository.findPatient(patientId);
        TimeSlot slot = slotRepository.findSlot(slotId);
        Doctor doctor = slot == null ? null : slotRepository.findDoctor(slot.getDoctorId());
        if (patient == null || doctor == null || complaint == null || complaint.trim().length() == 0
                || hoursUntilVisit <= 0) {
            lastMessage = "Invalid patient, slot, complaint or hours until visit.";
            return null;
        }
        if (!holdSlot(patient.getUserId(), slotId)) return null;

        PaymentTransaction payment = processPayment(patient.getUserId(), doctor.getConsultationFee(), paymentDetails);
        if (payment == null || !payment.isSuccessful()) {
            slotRepository.releaseSlot(slotId);
            lastMessage = "Payment declined. Slot released; no appointment created.";
            auditLogger.record(patient.getUserId(), "PAYMENT_DECLINED", "TimeSlot", slotId, "DENIED");
            return null;
        }

        Appointment appointment = buildAppointment(patient.getUserId(), slot, complaint.trim(),
                doctor.getConsultationFee(), hoursUntilVisit);
        if (!appointmentRepository.saveAppointment(appointment)) {
            paymentProcessor.refund(payment.getTransactionId(), payment.getAmount());
            slotRepository.releaseSlot(slotId);
            lastMessage = "Appointment capacity reached; simulated payment refunded.";
            return null;
        }
        payment.setAppointmentId(appointment.getAppointmentId());
        appointment.confirm(payment.getTransactionId());
        slot.markBooked(appointment.getAppointmentId());
        auditLogger.record(patient.getUserId(), "BOOKING_CONFIRMED", "Appointment",
                appointment.getAppointmentId(), "SUCCESS");
        notificationService.notifyConfirmation(patient, appointment);
        lastMessage = paymentProcessor.createReceipt(payment.getTransactionId());
        return appointment;
    }

    private Appointment buildAppointment(String patientId, TimeSlot slot, String complaint,
                                         double deposit, int hoursUntilVisit) {
        return new Appointment("A-" + (appointmentRepository.getAppointmentCount() + 1), patientId,
                slot.getDoctorId(), slot.getSlotId(), slot.getStartAt(), complaint, deposit, hoursUntilVisit);
    }

    public PaymentTransaction processPayment(String patientId, double amount, String details) {
        return paymentProcessor.authorizeDeposit(patientId, amount, details);
    }

    public boolean cancelOrReschedule(String appointmentId, String action, String newSlotId,
                                      int elapsedHours, int newHoursUntilVisit) {
        Appointment appointment = appointmentRepository.findAppointment(appointmentId);
        if (appointment == null || !appointment.getStatus().equals("CONFIRMED")) {
            lastMessage = "Only a confirmed appointment can be cancelled or rescheduled.";
            return false;
        }
        Patient patient = patientRepository.findPatient(appointment.getPatientId());
        if (patient == null) {
            lastMessage = "Patient record not found for this appointment.";
            return false;
        }

        if (action.equalsIgnoreCase("cancel")) {
            if (elapsedHours < 0 || elapsedHours > appointment.getHoursFromBooking()) {
                lastMessage = "Elapsed hours must be between 0 and the original hours until visit ("
                        + appointment.getHoursFromBooking() + ").";
                return false;
            }
            int hoursLeft = appointment.hoursUntilStart(elapsedHours);
            double refundPercent = cancellationPolicy.calculateRefundPercent(hoursLeft);
            PaymentTransaction payment = paymentProcessor.findTransaction(appointment.getPaymentTransactionId());
            if (payment == null) {
                lastMessage = "No matching payment transaction.";
                return false;
            }
            double refund = cancellationPolicy.calculateRefundAmount(payment.getAmount(), hoursLeft);
            if (!paymentProcessor.refund(payment.getTransactionId(), refund)) {
                lastMessage = "Refund simulation failed; booking unchanged.";
                return false;
            }
            appointment.cancel("Patient cancellation");
            slotRepository.releaseSlot(appointment.getSlotId());
            lastRefundAmount = refund;
            lastMessage = "Cancelled. " + refundPercent + "% simulated refund = PKR " + refund;
            auditLogger.record(patient.getUserId(), "APPOINTMENT_CANCELLED", "Appointment",
                    appointmentId, "SUCCESS");
            notificationService.notifyCancellation(patient, appointment);
            return true;
        } else if (action.equalsIgnoreCase("reschedule")) {
            TimeSlot replacement = slotRepository.findSlot(newSlotId);
            if (replacement == null || newHoursUntilVisit <= 0
                    || !slotRepository.swapSlots(appointment.getSlotId(), newSlotId, appointmentId)) {
                lastMessage = "New slot unavailable or belongs to another doctor.";
                return false;
            }
            appointment.reschedule(newSlotId, replacement.getStartAt(), newHoursUntilVisit);
            lastMessage = "Rescheduled to " + replacement.getStartAt() + " (deposit transferred).";
            auditLogger.record(patient.getUserId(), "APPOINTMENT_RESCHEDULED", "Appointment",
                    appointmentId, "SUCCESS");
            notificationService.notifyConfirmation(patient, appointment);
            return true;
        }
        lastMessage = "Unknown action.";
        return false;
    }

    public boolean checkIn(String qrToken, String receptionistId) {
        if (qrToken == null || qrToken.trim().length() == 0
                || receptionistId == null || receptionistId.trim().length() == 0) {
            lastMessage = "QR token and receptionist ID are required.";
            return false;
        }
        Appointment appointment = appointmentRepository.findByQr(qrToken.trim());
        if (appointment == null || !appointment.markCheckedIn(receptionistId.trim())) {
            lastMessage = "QR pass not found or appointment not eligible for check-in.";
            return false;
        }
        auditLogger.record(receptionistId.trim(), "PATIENT_CHECKED_IN", "Appointment",
                appointment.getAppointmentId(), "SUCCESS");
        lastMessage = "Checked in appointment " + appointment.getAppointmentId();
        return true;
    }

    public int getHoldDurationMinutes() { return holdDurationMinutes; }
    public void setHoldDurationMinutes(int value) { holdDurationMinutes = value; }
    public CancellationPolicy getCancellationPolicy() { return cancellationPolicy; }
    public NotificationService getNotificationService() { return notificationService; }
    public String getCurrentSessionId() { return currentSessionId; }
    public void setCurrentSessionId(String value) { currentSessionId = value; }
    public String getLastMessage() { return lastMessage; }
    public double getLastRefundAmount() { return lastRefundAmount; }
}
