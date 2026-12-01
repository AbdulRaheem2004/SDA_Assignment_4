package hospital.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import hospital.model.Appointment;
import hospital.model.Doctor;
import hospital.model.TimeSlot;
import hospital.service.AppointmentRepository;
import hospital.service.PatientRepository;
import hospital.service.SlotRepository;

/**
 * Screen 1: Home / Dashboard showing system metrics, doctors directory, and navigation.
 */
public class DashboardPanel extends JPanel {
    private HospitalAppFrame parentFrame;
    private SlotRepository slotRepository;
    private AppointmentRepository appointmentRepository;
    private PatientRepository patientRepository;

    private JLabel doctorsCountLabel;
    private JLabel openSlotsCountLabel;
    private JLabel activeApptsCountLabel;
    private JLabel patientsCountLabel;
    private DefaultTableModel doctorsTableModel;

    public DashboardPanel(HospitalAppFrame parentFrame, SlotRepository slotRepository,
                          AppointmentRepository appointmentRepository, PatientRepository patientRepository) {
        this.parentFrame = parentFrame;
        this.slotRepository = slotRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        initLayout();
        refreshData();
    }

    private void initLayout() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topSection = new JPanel(new BorderLayout(10, 10));
        topSection.setBackground(UITheme.BG_LIGHT);
        topSection.add(UITheme.createHeaderBanner(
                "Hospital Appointment System",
                "Welcome to the Clinical Scheduling & Appointment Portal | Abdul Raheem (23P-0591)"),
                BorderLayout.NORTH);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 12, 12));
        statsGrid.setBackground(UITheme.BG_LIGHT);
        doctorsCountLabel = createStatValueLabel();
        openSlotsCountLabel = createStatValueLabel();
        activeApptsCountLabel = createStatValueLabel();
        patientsCountLabel = createStatValueLabel();

        statsGrid.add(createStatCard("Available Doctors", doctorsCountLabel));
        statsGrid.add(createStatCard("Open Time Slots", openSlotsCountLabel));
        statsGrid.add(createStatCard("Active Appointments", activeApptsCountLabel));
        statsGrid.add(createStatCard("Registered Patients", patientsCountLabel));
        topSection.add(statsGrid, BorderLayout.CENTER);
        add(topSection, BorderLayout.NORTH);

        String[] cols = {"Doctor ID", "Doctor Name", "Specialty", "Clinic Location", "Fee (PKR)", "Weekly Hours", "Blackout"};
        doctorsTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable doctorsTable = new JTable(doctorsTableModel);
        UITheme.styleTable(doctorsTable);

        JPanel centerCard = new JPanel(new BorderLayout(6, 6));
        centerCard.setBackground(UITheme.CARD_BG);
        centerCard.setBorder(UITheme.createCardBorder("Available Doctors & Consultation Summary"));
        centerCard.add(new JScrollPane(doctorsTable), BorderLayout.CENTER);
        add(centerCard, BorderLayout.CENTER);

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        navBar.setBackground(UITheme.CARD_BG);
        navBar.setBorder(UITheme.createCardBorder("Quick Navigation"));

        JButton searchBtn = UITheme.createPrimaryButton("Search Doctors (UC-02)");
        JButton bookBtn = UITheme.createPrimaryButton("Book Appointment (UC-01)");
        JButton manageBtn = UITheme.createSecondaryButton("Manage Appointments (UC-04)");
        JButton adminBtn = UITheme.createSecondaryButton("Check-In & Admin (UC-03/05/08)");

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { parentFrame.switchToTab(1); }
        });
        bookBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { parentFrame.switchToTab(2); }
        });
        manageBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { parentFrame.switchToTab(3); }
        });
        adminBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { parentFrame.switchToTab(4); }
        });

        navBar.add(searchBtn);
        navBar.add(bookBtn);
        navBar.add(manageBtn);
        navBar.add(adminBtn);
        add(navBar, BorderLayout.SOUTH);
    }

    private JLabel createStatValueLabel() {
        JLabel label = new JLabel("0", SwingConstants.CENTER);
        label.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 24));
        label.setForeground(UITheme.PRIMARY);
        return label;
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1, 4, 4));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(UITheme.createCardBorder(""));
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(UITheme.FONT_BOLD);
        titleLabel.setForeground(UITheme.TEXT_MUTED);
        card.add(titleLabel);
        card.add(valueLabel);
        return card;
    }

    public void refreshData() {
        Doctor[] doctors = slotRepository.getDoctors();
        int docCount = 0;
        doctorsTableModel.setRowCount(0);
        if (doctors != null) {
            for (int i = 0; i < doctors.length; i++) {
                Doctor d = doctors[i];
                if (d != null) {
                    docCount++;
                    doctorsTableModel.addRow(new Object[] {
                        d.getUserId(), d.getFullName(), d.getSpecialty(),
                        d.getClinicLocation(), d.getConsultationFee(),
                        d.getWeeklyHours(), d.getBlackoutDate()
                    });
                }
            }
        }

        TimeSlot[] slots = slotRepository.getSlots();
        int openSlots = 0;
        if (slots != null) {
            for (int i = 0; i < slots.length; i++) {
                if (slots[i] != null && slots[i].isAvailable()) openSlots++;
            }
        }

        Appointment[] appts = appointmentRepository.getAppointments();
        int activeAppts = 0;
        if (appts != null) {
            for (int i = 0; i < appts.length; i++) {
                if (appts[i] != null && !appts[i].getStatus().equals("CANCELLED")) activeAppts++;
            }
        }

        doctorsCountLabel.setText(String.valueOf(docCount));
        openSlotsCountLabel.setText(String.valueOf(openSlots));
        activeApptsCountLabel.setText(String.valueOf(activeAppts));
        patientsCountLabel.setText(String.valueOf(patientRepository.getPatientCount()));
    }
}
