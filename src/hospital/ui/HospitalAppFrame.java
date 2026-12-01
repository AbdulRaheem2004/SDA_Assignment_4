package hospital.ui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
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

        setJMenuBar(createAppMenuBar());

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

    private JMenuBar createAppMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem refreshItem = new JMenuItem("Refresh All Data");
        JMenuItem exitItem = new JMenuItem("Exit");
        refreshItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { refreshAllTabs(); }
        });
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { dispose(); }
        });
        fileMenu.add(refreshItem);
        fileMenu.add(exitItem);

        JMenu navMenu = new JMenu("Screens");
        String[] tabNames = {
            "1. Dashboard", "2. Doctor Search", "3. Book Appointment",
            "4. Manage Appointments", "5. Check-In & Admin"
        };
        for (int i = 0; i < tabNames.length; i++) {
            final int index = i;
            JMenuItem item = new JMenuItem(tabNames[i]);
            item.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) { switchToTab(index); }
            });
            navMenu.add(item);
        }

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(HospitalAppFrame.this,
                        "Hospital Appointment System\nSDA Assignment 5 — SOLID Refactoring & Java Swing GUI\n"
                                + "Student: Abdul Raheem (23P-0591) | BS (CS 9A)",
                        "About", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(navMenu);
        menuBar.add(helpMenu);
        return menuBar;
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
