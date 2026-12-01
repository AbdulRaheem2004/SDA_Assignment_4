package hospital.main;

import javax.swing.SwingUtilities;
import hospital.model.ClinicReceptionist;
import hospital.model.Doctor;
import hospital.model.HospitalAdministrator;
import hospital.model.Patient;
import hospital.model.TimeSlot;
import hospital.model.User;
import hospital.service.AppointmentMgr;
import hospital.service.AppointmentRepository;
import hospital.service.ApptDB;
import hospital.service.AuditLog;
import hospital.service.AuditLogger;
import hospital.service.CancellationPolicy;
import hospital.service.EmailNotification;
import hospital.service.InAppNotification;
import hospital.service.NotificationChannel;
import hospital.service.NotificationDispatcher;
import hospital.service.NotificationService;
import hospital.service.PatientDirectory;
import hospital.service.PatientRepository;
import hospital.service.PaymentProcessor;
import hospital.service.PaymentService;
import hospital.service.ReportService;
import hospital.service.SMSNotification;
import hospital.service.SlotRepository;
import hospital.service.SlotService;
import hospital.ui.HospitalAppFrame;

/**
 * Application composition root: assembles domain data, injects service dependencies (DIP),
 * preloads realistic sample hospital records, and launches the Java Swing GUI.
 */
public class Main {
    public static void main(String[] args) {
        Patient[] initialPatients = {
            new Patient("P01", "Ali Raza", "ali.raza@example.com", "03001234567", "PN-01"),
            new Patient("P02", "Sara Ahmed", "sara.ahmed@example.com", "03012345678", "PN-02"),
            new Patient("P03", "Usman Tariq", "usman.tariq@example.com", "03023456789", "PN-03"),
            new Patient("P04", "Ayesha Siddiqui", "ayesha.s@example.com", "03034567890", "PN-04"),
            new Patient("P05", "Bilal Hassan", "bilal.hassan@example.com", "03045678901", "PN-05")
        };

        Doctor[] doctors = {
            new Doctor("D01", "Dr Ayesha Khan", "ayesha@hospital.local", "03000000002", "PR-01", "Cardiology", "Peshawar", 2500),
            new Doctor("D02", "Dr Bilal Ahmad", "bilal@hospital.local", "03000000003", "PR-02", "Dermatology", "Peshawar", 1800),
            new Doctor("D03", "Dr Sara Iqbal", "sara@hospital.local", "03000000004", "PR-03", "Cardiology", "Islamabad", 3000),
            new Doctor("D04", "Dr Kamran Qureshi", "kamran@hospital.local", "03000000005", "PR-04", "Orthopedics", "Peshawar", 2200),
            new Doctor("D05", "Dr Nadia Farooq", "nadia@hospital.local", "03000000006", "PR-05", "Pediatrics", "Lahore", 2000)
        };

        TimeSlot[] slots = {
            new TimeSlot("S01", "D01", "2026-12-05 10:00", "2026-12-05 10:30"),
            new TimeSlot("S02", "D01", "2026-12-05 11:00", "2026-12-05 11:30"),
            new TimeSlot("S03", "D02", "2026-12-05 12:00", "2026-12-05 12:30"),
            new TimeSlot("S04", "D03", "2026-12-06 09:00", "2026-12-06 09:30"),
            new TimeSlot("S05", "D01", "2026-12-06 13:00", "2026-12-06 13:30"),
            new TimeSlot("S06", "D02", "2026-12-06 14:00", "2026-12-06 14:30"),
            new TimeSlot("S07", "D03", "2026-12-07 10:00", "2026-12-07 10:30"),
            new TimeSlot("S08", "D04", "2026-12-07 11:30", "2026-12-07 12:00"),
            new TimeSlot("S09", "D04", "2026-12-08 09:30", "2026-12-08 10:00"),
            new TimeSlot("S10", "D05", "2026-12-08 15:00", "2026-12-08 15:30")
        };

        ClinicReceptionist receptionist = new ClinicReceptionist("R01", "Hina Shah", "ST-01", "CLINIC-01", "SC-01");
        HospitalAdministrator administrator = new HospitalAdministrator("H01", "Hamza Malik", "AD-01", "CLINIC-01");

        // Assemble concrete implementations and inject via interfaces (DIP)
        PatientRepository patientRepository = new PatientDirectory(initialPatients, 30);
        AppointmentRepository appointmentRepository = new ApptDB("HospitalAppointmentSystem", 50);
        SlotRepository slotRepository = new SlotService(slots, doctors);
        PaymentProcessor paymentProcessor = new PaymentService("HOSPITAL-MERCHANT", 100);
        AuditLogger auditLogger = new AuditLog("LOG-01");
        NotificationChannel[] channels = {
            new SMSNotification("HOSPITAL", "+92"),
            new EmailNotification("noreply@hospital.local", "help@hospital.local"),
            new InAppNotification("PatientPortal", "v2")
        };
        NotificationService notificationService = new NotificationDispatcher(channels);
        CancellationPolicy cancellationPolicy = new CancellationPolicy(24, 50.0);

        AppointmentMgr manager = new AppointmentMgr(
                slotRepository, paymentProcessor, appointmentRepository,
                auditLogger, notificationService, cancellationPolicy, patientRepository);
        ReportService reportService = new ReportService(appointmentRepository, doctors);

        // Demonstrate runtime polymorphism across User hierarchy
        User[] people = {initialPatients[0], doctors[0], receptionist, administrator};
        for (int i = 0; i < people.length; i++) {
            auditLogger.record(people[i].getUserId(), "ROLE_LOADED", "User",
                    people[i].getFullName(), people[i].getRolePermissions());
        }

        // Preload 5 realistic sample appointments so the GUI opens with live records
        manager.bookAppointment("P01", "S06", "Skin allergy follow-up", "approve", 72);
        manager.bookAppointment("P02", "S07", "Routine cardiac checkup", "approve", 48);
        manager.bookAppointment("P03", "S09", "Knee joint pain consultation", "approve", 36);
        manager.bookAppointment("P04", "S10", "Pediatric fever check", "approve", 20);
        manager.checkIn("QR-A-4", receptionist.getStaffId());
        manager.bookAppointment("P05", "S05", "Chest discomfort assessment", "approve", 60);
        manager.cancelOrReschedule("A-5", "cancel", "", 10, 0);

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                HospitalAppFrame frame = new HospitalAppFrame(
                        manager, slotRepository, appointmentRepository, patientRepository,
                        auditLogger, reportService, administrator, receptionist);
                frame.setVisible(true);
            }
        });
    }
}
