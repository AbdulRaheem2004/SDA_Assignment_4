package hospital.ui;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import hospital.model.ClinicReceptionist;
import hospital.model.HospitalAdministrator;
import hospital.service.AppointmentMgr;
import hospital.service.AppointmentRepository;
import hospital.service.AuditLogger;
import hospital.service.PatientRepository;
import hospital.service.ReportService;
import hospital.service.SlotRepository;

/**
 * Main Swing JFrame hosting all 5 Hospital Appointment System screens.
 */
public class HospitalAppFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;
    private DoctorSearchPanel doctorSearchPanel;
    private BookAppointmentPanel bookAppointmentPanel;
    private ManageAppointmentsPanel manageAppointmentsPanel;
    private AdminCheckInPanel adminCheckInPanel;

    public HospitalAppFrame(AppointmentMgr appointmentMgr, SlotRepository slotRepository,
                            AppointmentRepository appointmentRepository, PatientRepository patientRepository,
                            AuditLogger auditLogger, ReportService reportService,
                            HospitalAdministrator administrator, ClinicReceptionist receptionist) {
        super("Hospital Appointment System — SDA Assignment 5 (23P-0591)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BOLD);

        dashboardPanel = new DashboardPanel(this, slotRepository, appointmentRepository, patientRepository);
        doctorSearchPanel = new DoctorSearchPanel(this, appointmentMgr, slotRepository);
        bookAppointmentPanel = new BookAppointmentPanel(this, appointmentMgr, slotRepository, patientRepository);
        manageAppointmentsPanel = new ManageAppointmentsPanel(this, appointmentMgr, appointmentRepository, slotRepository);
        adminCheckInPanel = new AdminCheckInPanel(this, appointmentMgr, slotRepository, auditLogger,
                reportService, administrator, receptionist);

        tabbedPane.addTab("1. Dashboard", dashboardPanel);
        tabbedPane.addTab("2. Doctor Search (UC-02)", doctorSearchPanel);
        tabbedPane.addTab("3. Book Appointment (UC-01)", bookAppointmentPanel);
        tabbedPane.addTab("4. Manage Appointments (UC-04)", manageAppointmentsPanel);
        tabbedPane.addTab("5. Check-In & Admin", adminCheckInPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    public void switchToTab(int index) {
        if (index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(index);
        }
    }

    public void navigateToBookWithSlot(String slotId) {
        bookAppointmentPanel.refreshData();
        bookAppointmentPanel.selectSlotId(slotId);
        switchToTab(2);
    }

    public void refreshAllTabs() {
        dashboardPanel.refreshData();
        doctorSearchPanel.performSearch();
        bookAppointmentPanel.refreshData();
        manageAppointmentsPanel.refreshData();
        adminCheckInPanel.refreshData();
    }
}
