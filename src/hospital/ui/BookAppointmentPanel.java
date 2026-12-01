package hospital.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import hospital.model.Appointment;
import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.model.TimeSlot;
import hospital.service.AppointmentMgr;
import hospital.service.PatientRepository;
import hospital.service.SlotRepository;

/**
 * Screen 3: Book Appointment & Deposit Payment Simulation (UC-01, UC-07).
 */
public class BookAppointmentPanel extends JPanel {
    private HospitalAppFrame parentFrame;
    private AppointmentMgr appointmentMgr;
    private SlotRepository slotRepository;
    private PatientRepository patientRepository;

    private JComboBox<String> patientCombo;
    private JTextField patientNameField;
    private JTextField patientContactField;
    private JComboBox<String> slotCombo;
    private JTextField complaintField;
    private JTextField hoursField;
    private JComboBox<String> paymentCombo;
    private JTextArea outputArea;

    public BookAppointmentPanel(HospitalAppFrame parentFrame, AppointmentMgr appointmentMgr,
                                SlotRepository slotRepository, PatientRepository patientRepository) {
        this.parentFrame = parentFrame;
        this.appointmentMgr = appointmentMgr;
        this.slotRepository = slotRepository;
        this.patientRepository = patientRepository;
        initLayout();
        refreshData();
    }

    private void initLayout() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBackground(UITheme.CARD_BG);
        formCard.setBorder(UITheme.createCardBorder("UC-01: Book Appointment & Deposit Simulation"));

        JPanel fieldsGrid = new JPanel(new GridLayout(0, 2, 10, 10));
        fieldsGrid.setBackground(UITheme.CARD_BG);

        patientCombo = new JComboBox<String>();
        patientNameField = new JTextField(20);
        patientContactField = new JTextField(20);
        slotCombo = new JComboBox<String>();
        complaintField = new JTextField(20);
        hoursField = new JTextField("48", 10);
        paymentCombo = new JComboBox<String>(new String[] {"approve", "decline"});

        fieldsGrid.add(new JLabel("Registered Patient:"));
        fieldsGrid.add(patientCombo);
        fieldsGrid.add(new JLabel("Patient Full Name:"));
        fieldsGrid.add(patientNameField);
        fieldsGrid.add(new JLabel("Patient Phone / Contact:"));
        fieldsGrid.add(patientContactField);
        fieldsGrid.add(new JLabel("Available Time Slot:"));
        fieldsGrid.add(slotCombo);
        fieldsGrid.add(new JLabel("Chief Complaint:"));
        fieldsGrid.add(complaintField);
        fieldsGrid.add(new JLabel("Hours Until Visit (e.g. 48):"));
        fieldsGrid.add(hoursField);
        fieldsGrid.add(new JLabel("Payment Gateway Simulation (UC-07):"));
        fieldsGrid.add(paymentCombo);

        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        buttonBar.setBackground(UITheme.CARD_BG);
        JButton submitBtn = UITheme.createPrimaryButton("Book & Pay Deposit");
        JButton clearBtn = UITheme.createSecondaryButton("Clear Form");
        buttonBar.add(submitBtn);
        buttonBar.add(clearBtn);
        formCard.add(buttonBar, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);

        JPanel logCard = new JPanel(new BorderLayout(6, 6));
        logCard.setBackground(UITheme.CARD_BG);
        logCard.setBorder(UITheme.createCardBorder("Booking Confirmation, Receipt & Notification Output"));
        outputArea = new JTextArea(10, 50);
        outputArea.setEditable(false);
        outputArea.setFont(UITheme.FONT_MONO);
        outputArea.setText("Ready to book an appointment. Select a slot and enter consultation details.\n");
        logCard.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        add(logCard, BorderLayout.CENTER);

        patientCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                populateSelectedPatientFields();
            }
        });

        submitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleBooking();
            }
        });

        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                complaintField.setText("");
                hoursField.setText("48");
                paymentCombo.setSelectedIndex(0);
            }
        });
    }

    private void populateSelectedPatientFields() {
        Object sel = patientCombo.getSelectedItem();
        if (sel == null) return;
        String patientId = sel.toString().split(" - ")[0].trim();
        Patient p = patientRepository.findPatient(patientId);
        if (p != null) {
            patientNameField.setText(p.getFullName());
            patientContactField.setText(p.getPhone());
        }
    }

    public void selectSlotId(String slotId) {
        if (slotId == null) return;
        for (int i = 0; i < slotCombo.getItemCount(); i++) {
            String item = slotCombo.getItemAt(i);
            if (item.startsWith(slotId + " |")) {
                slotCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void handleBooking() {
        Object patientItem = patientCombo.getSelectedItem();
        if (patientItem == null) {
            showValidationError("No patient is selected.");
            return;
        }
        String patientId = patientItem.toString().split(" - ")[0].trim();
        String name = patientNameField.getText().trim();
        String contact = patientContactField.getText().trim();
        if (name.length() == 0 || contact.length() < 7) {
            showValidationError("Please enter a valid patient name and contact number (at least 7 digits).");
            return;
        }

        Object slotItem = slotCombo.getSelectedItem();
        if (slotItem == null || slotItem.toString().startsWith("No open")) {
            showValidationError("No available time slot is selected.");
            return;
        }
        String slotId = slotItem.toString().split(" \\| ")[0].trim();

        String complaint = complaintField.getText().trim();
        if (complaint.length() == 0) {
            showValidationError("Chief complaint cannot be empty.");
            return;
        }

        int hoursUntilVisit;
        try {
            hoursUntilVisit = Integer.parseInt(hoursField.getText().trim());
        } catch (NumberFormatException ex) {
            showValidationError("Hours until visit must be a valid whole number (e.g., 48).");
            return;
        }
        if (hoursUntilVisit <= 0) {
            showValidationError("Hours until visit must be greater than 0.");
            return;
        }

        String paymentDecision = paymentCombo.getSelectedItem().toString();
        Appointment booked = appointmentMgr.bookAppointment(
                patientId, slotId, complaint, paymentDecision, hoursUntilVisit);

        if (booked == null) {
            String err = appointmentMgr.getLastMessage();
            outputArea.append("[FAILED] " + err + "\n");
            showValidationError(err);
            parentFrame.refreshAllTabs();
            return;
        }

        String notifySummary = appointmentMgr.getNotificationService().getLastDispatchSummary();
        String confirmationMsg = "Appointment Confirmed!\n"
                + "Appointment ID: " + booked.getAppointmentId() + "\n"
                + "Patient: " + name + " (" + patientId + ")\n"
                + "Slot: " + booked.getSlotId() + " at " + booked.getScheduledAt() + "\n"
                + "QR Pass Token: " + booked.getQrToken() + "\n"
                + appointmentMgr.getLastMessage() + "\n"
                + "Notifications: " + notifySummary;

        outputArea.append("[BOOKED] " + booked.getAppointmentId() + " | QR: " + booked.getQrToken()
                + " | " + appointmentMgr.getLastMessage()
                + " | Notified: " + notifySummary + "\n");
        complaintField.setText("");
        parentFrame.refreshAllTabs();

        JOptionPane.showMessageDialog(this, confirmationMsg,
                "Booking Confirmed (UC-01)", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    public void refreshData() {
        Object prevPatient = patientCombo.getSelectedItem();
        patientCombo.removeAllItems();
        Patient[] patients = patientRepository.getPatients();
        if (patients != null) {
            for (int i = 0; i < patientRepository.getPatientCount(); i++) {
                if (patients[i] != null) {
                    patientCombo.addItem(patients[i].getUserId() + " - " + patients[i].getFullName());
                }
            }
        }
        if (prevPatient != null) patientCombo.setSelectedItem(prevPatient);
        populateSelectedPatientFields();

        slotCombo.removeAllItems();
        TimeSlot[] slots = slotRepository.getSlots();
        int openCount = 0;
        if (slots != null) {
            for (int i = 0; i < slots.length; i++) {
                TimeSlot s = slots[i];
                if (s != null && s.isAvailable()) {
                    Doctor d = slotRepository.findDoctor(s.getDoctorId());
                    String docName = d != null ? d.getFullName() : s.getDoctorId();
                    double fee = d != null ? d.getConsultationFee() : 0.0;
                    slotCombo.addItem(s.getSlotId() + " | " + docName + " | " + s.getStartAt() + " | PKR " + fee);
                    openCount++;
                }
            }
        }
        if (openCount == 0) {
            slotCombo.addItem("No open slots available");
        }
    }
}
