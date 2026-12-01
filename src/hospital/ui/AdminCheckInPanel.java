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
import hospital.model.ClinicReceptionist;
import hospital.model.Doctor;
import hospital.model.HospitalAdministrator;
import hospital.service.AppointmentMgr;
import hospital.service.AuditLogger;
import hospital.service.ReportService;
import hospital.service.SlotRepository;

/**
 * Screen 5: QR Check-In (UC-05), Doctor Schedule Management (UC-03),
 * and Utilization Report / Audit Log (UC-08).
 */
public class AdminCheckInPanel extends JPanel {
    private HospitalAppFrame parentFrame;
    private AppointmentMgr appointmentMgr;
    private SlotRepository slotRepository;
    private AuditLogger auditLogger;
    private ReportService reportService;
    private HospitalAdministrator administrator;
    private ClinicReceptionist receptionist;

    private JTextField qrTokenField;
    private JTextField staffIdField;
    private JComboBox<String> doctorCombo;
    private JTextField weeklyHoursField;
    private JTextField blackoutDateField;
    private JTextArea reportArea;

    public AdminCheckInPanel(HospitalAppFrame parentFrame, AppointmentMgr appointmentMgr,
                             SlotRepository slotRepository, AuditLogger auditLogger,
                             ReportService reportService, HospitalAdministrator administrator,
                             ClinicReceptionist receptionist) {
        this.parentFrame = parentFrame;
        this.appointmentMgr = appointmentMgr;
        this.slotRepository = slotRepository;
        this.auditLogger = auditLogger;
        this.reportService = reportService;
        this.administrator = administrator;
        this.receptionist = receptionist;
        initLayout();
        refreshData();
    }

    private void initLayout() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topGrid = new JPanel(new GridLayout(1, 2, 12, 12));
        topGrid.setBackground(UITheme.BG_LIGHT);

        // Left: QR Check-In (UC-05)
        JPanel checkInCard = new JPanel(new GridLayout(0, 2, 8, 8));
        checkInCard.setBackground(UITheme.CARD_BG);
        checkInCard.setBorder(UITheme.createCardBorder("UC-05: Receptionist QR Check-In"));
        qrTokenField = new JTextField("QR-A-1", 12);
        staffIdField = new JTextField(receptionist.getStaffId(), 12);
        JButton checkInBtn = UITheme.createPrimaryButton("Check In Patient");

        checkInCard.add(new JLabel("QR Pass Token:"));
        checkInCard.add(qrTokenField);
        checkInCard.add(new JLabel("Receptionist Staff ID:"));
        checkInCard.add(staffIdField);
        checkInCard.add(new JLabel(""));
        checkInCard.add(checkInBtn);

        // Right: Doctor Schedule (UC-03)
        JPanel scheduleCard = new JPanel(new GridLayout(0, 2, 8, 8));
        scheduleCard.setBackground(UITheme.CARD_BG);
        scheduleCard.setBorder(UITheme.createCardBorder("UC-03: Manage Doctor Schedule"));
        doctorCombo = new JComboBox<String>();
        weeklyHoursField = new JTextField("Mon-Fri 09:00-17:00", 16);
        blackoutDateField = new JTextField("", 12);
        JButton updateScheduleBtn = UITheme.createPrimaryButton("Update Schedule");

        scheduleCard.add(new JLabel("Doctor:"));
        scheduleCard.add(doctorCombo);
        scheduleCard.add(new JLabel("Weekly Hours:"));
        scheduleCard.add(weeklyHoursField);
        scheduleCard.add(new JLabel("Blackout Date (optional):"));
        scheduleCard.add(blackoutDateField);
        scheduleCard.add(new JLabel(""));
        scheduleCard.add(updateScheduleBtn);

        topGrid.add(checkInCard);
        topGrid.add(scheduleCard);
        add(topGrid, BorderLayout.NORTH);

        // Center: Reports & Audit (UC-08)
        JPanel reportCard = new JPanel(new BorderLayout(8, 8));
        reportCard.setBackground(UITheme.CARD_BG);
        reportCard.setBorder(UITheme.createCardBorder("UC-08: Utilization Report & System Audit Log"));

        JPanel reportToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        reportToolbar.setBackground(UITheme.CARD_BG);
        JButton refreshReportBtn = UITheme.createSecondaryButton("Refresh Report & Audit Log");
        reportToolbar.add(refreshReportBtn);
        reportCard.add(reportToolbar, BorderLayout.NORTH);

        reportArea = new JTextArea(12, 60);
        reportArea.setEditable(false);
        reportArea.setFont(UITheme.FONT_MONO);
        reportCard.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        add(reportCard, BorderLayout.CENTER);

        checkInBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { handleCheckIn(); }
        });

        updateScheduleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { handleScheduleUpdate(); }
        });

        refreshReportBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { refreshReportOnly(); }
        });
    }

    private void handleCheckIn() {
        String token = qrTokenField.getText().trim();
        String staff = staffIdField.getText().trim();
        if (token.length() == 0 || staff.length() == 0) {
            JOptionPane.showMessageDialog(this, "Both QR token and Staff ID are required.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean ok = appointmentMgr.checkIn(token, staff);
        if (!ok) {
            JOptionPane.showMessageDialog(this, appointmentMgr.getLastMessage(),
                    "Check-In Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        parentFrame.refreshAllTabs();
        JOptionPane.showMessageDialog(this, appointmentMgr.getLastMessage(),
                "Check-In Successful (UC-05)", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleScheduleUpdate() {
        Object docItem = doctorCombo.getSelectedItem();
        if (docItem == null) {
            JOptionPane.showMessageDialog(this, "Please select a doctor.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String doctorId = docItem.toString().split(" - ")[0].trim();
        String hours = weeklyHoursField.getText().trim();
        String blackout = blackoutDateField.getText().trim();
        if (hours.length() == 0) {
            JOptionPane.showMessageDialog(this, "Weekly hours cannot be empty.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean ok = slotRepository.updateDoctorSchedule(doctorId, hours, blackout);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Could not update doctor schedule.",
                    "Schedule Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        auditLogger.record(doctorId, "SCHEDULE_UPDATED", "Doctor", doctorId, "SUCCESS");
        parentFrame.refreshAllTabs();
        JOptionPane.showMessageDialog(this, "Schedule updated for " + docItem.toString(),
                "Schedule Updated (UC-03)", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshData() {
        Object prevDoc = doctorCombo.getSelectedItem();
        doctorCombo.removeAllItems();
        Doctor[] doctors = slotRepository.getDoctors();
        if (doctors != null) {
            for (int i = 0; i < doctors.length; i++) {
                if (doctors[i] != null) {
                    doctorCombo.addItem(doctors[i].getUserId() + " - " + doctors[i].getFullName());
                }
            }
        }
        if (prevDoc != null) doctorCombo.setSelectedItem(prevDoc);
        refreshReportOnly();
    }

    private void refreshReportOnly() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== CLINIC UTILIZATION REPORT ===\n");
        sb.append(administrator.requestUtilizationReport(reportService)).append("\n");
        sb.append("=== SYSTEM AUDIT LOG ===\n");
        sb.append(administrator.reviewAuditLog(auditLogger, ""));
        reportArea.setText(sb.toString());
    }
}
