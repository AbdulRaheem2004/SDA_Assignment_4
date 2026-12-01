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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import hospital.model.Appointment;
import hospital.model.Doctor;
import hospital.model.TimeSlot;
import hospital.service.AppointmentMgr;
import hospital.service.AppointmentRepository;
import hospital.service.SlotRepository;

/**
 * Screen 4: View, Cancel (24-hour notice policy), and Reschedule Appointments (UC-04).
 */
public class ManageAppointmentsPanel extends JPanel {
    private HospitalAppFrame parentFrame;
    private AppointmentMgr appointmentMgr;
    private AppointmentRepository appointmentRepository;
    private SlotRepository slotRepository;

    private JTextField searchField;
    private DefaultTableModel tableModel;
    private JTable appointmentsTable;
    private JTextField elapsedHoursField;
    private JComboBox<String> newSlotCombo;
    private JTextField newHoursField;

    public ManageAppointmentsPanel(HospitalAppFrame parentFrame, AppointmentMgr appointmentMgr,
                                   AppointmentRepository appointmentRepository, SlotRepository slotRepository) {
        this.parentFrame = parentFrame;
        this.appointmentMgr = appointmentMgr;
        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
        initLayout();
        refreshData();
    }

    private void initLayout() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterBar.setBackground(UITheme.CARD_BG);
        filterBar.setBorder(UITheme.createCardBorder("UC-04: Manage Appointments (View / Cancel / Reschedule)"));

        searchField = new JTextField(16);
        JButton filterBtn = UITheme.createPrimaryButton("Filter");
        JButton showAllBtn = UITheme.createSecondaryButton("Show All");

        filterBar.add(new JLabel("Search (Appt ID / Patient ID / Status):"));
        filterBar.add(searchField);
        filterBar.add(filterBtn);
        filterBar.add(showAllBtn);
        add(filterBar, BorderLayout.NORTH);

        String[] cols = {"Appt ID", "Patient ID", "Doctor", "Slot ID", "Scheduled At", "Status", "QR Token", "Deposit (PKR)", "Complaint"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        appointmentsTable = new JTable(tableModel);
        UITheme.styleTable(appointmentsTable);

        JPanel tableCard = new JPanel(new BorderLayout(6, 6));
        tableCard.setBackground(UITheme.CARD_BG);
        tableCard.setBorder(UITheme.createCardBorder("Appointment Records"));
        tableCard.add(new JScrollPane(appointmentsTable), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        JPanel actionsGrid = new JPanel(new GridLayout(1, 2, 12, 12));
        actionsGrid.setBackground(UITheme.BG_LIGHT);

        // Cancel card
        JPanel cancelCard = new JPanel(new GridLayout(0, 2, 8, 8));
        cancelCard.setBackground(UITheme.CARD_BG);
        cancelCard.setBorder(UITheme.createCardBorder("Cancel Appointment (24h Refund Policy)"));
        elapsedHoursField = new JTextField("0", 8);
        JButton cancelBtn = UITheme.createDangerButton("Cancel Selected Appointment");

        cancelCard.add(new JLabel("Elapsed Hours Since Booking:"));
        cancelCard.add(elapsedHoursField);
        cancelCard.add(new JLabel("Policy: >=24h = 100%, <24h = 50%"));
        cancelCard.add(cancelBtn);

        // Reschedule card
        JPanel rescheduleCard = new JPanel(new GridLayout(0, 2, 8, 8));
        rescheduleCard.setBackground(UITheme.CARD_BG);
        rescheduleCard.setBorder(UITheme.createCardBorder("Reschedule Appointment (Same Doctor)"));
        newSlotCombo = new JComboBox<String>();
        newHoursField = new JTextField("72", 8);
        JButton rescheduleBtn = UITheme.createPrimaryButton("Reschedule Selected");

        rescheduleCard.add(new JLabel("New Open Slot:"));
        rescheduleCard.add(newSlotCombo);
        rescheduleCard.add(new JLabel("Hours Until New Visit:"));
        rescheduleCard.add(newHoursField);
        rescheduleCard.add(new JLabel("Deposit transferred automatically"));
        rescheduleCard.add(rescheduleBtn);

        actionsGrid.add(cancelCard);
        actionsGrid.add(rescheduleCard);
        add(actionsGrid, BorderLayout.SOUTH);

        filterBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { refreshTable(searchField.getText().trim()); }
        });

        showAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                refreshTable("");
            }
        });

        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { handleCancel(); }
        });

        rescheduleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { handleReschedule(); }
        });
    }

    private void handleCancel() {
        int row = appointmentsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment from the table first.",
                    "Selection Required", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String appointmentId = tableModel.getValueAt(row, 0).toString();
        int elapsedHours;
        try {
            elapsedHours = Integer.parseInt(elapsedHoursField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Elapsed hours must be a valid integer.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok = appointmentMgr.cancelOrReschedule(appointmentId, "cancel", "", elapsedHours, 0);
        if (!ok) {
            JOptionPane.showMessageDialog(this, appointmentMgr.getLastMessage(),
                    "Cancellation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        parentFrame.refreshAllTabs();
        JOptionPane.showMessageDialog(this, appointmentMgr.getLastMessage(),
                "Appointment Cancelled (UC-04)", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleReschedule() {
        int row = appointmentsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment from the table first.",
                    "Selection Required", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String appointmentId = tableModel.getValueAt(row, 0).toString();
        Object slotItem = newSlotCombo.getSelectedItem();
        if (slotItem == null || slotItem.toString().startsWith("No open")) {
            JOptionPane.showMessageDialog(this, "No open replacement slot is available.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String newSlotId = slotItem.toString().split(" \\| ")[0].trim();

        int newHours;
        try {
            newHours = Integer.parseInt(newHoursField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "New hours until visit must be a valid positive integer.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok = appointmentMgr.cancelOrReschedule(appointmentId, "reschedule", newSlotId, 0, newHours);
        if (!ok) {
            JOptionPane.showMessageDialog(this, appointmentMgr.getLastMessage(),
                    "Reschedule Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        parentFrame.refreshAllTabs();
        JOptionPane.showMessageDialog(this, appointmentMgr.getLastMessage(),
                "Appointment Rescheduled (UC-04)", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshData() {
        refreshTable(searchField != null ? searchField.getText().trim() : "");
        newSlotCombo.removeAllItems();
        TimeSlot[] slots = slotRepository.getSlots();
        int openCount = 0;
        if (slots != null) {
            for (int i = 0; i < slots.length; i++) {
                TimeSlot s = slots[i];
                if (s != null && s.isAvailable()) {
                    Doctor d = slotRepository.findDoctor(s.getDoctorId());
                    String docName = d != null ? d.getFullName() : s.getDoctorId();
                    newSlotCombo.addItem(s.getSlotId() + " | " + docName + " | " + s.getStartAt());
                    openCount++;
                }
            }
        }
        if (openCount == 0) {
            newSlotCombo.addItem("No open slots available");
        }
    }

    private void refreshTable(String filter) {
        tableModel.setRowCount(0);
        Appointment[] appts = appointmentRepository.getAppointments();
        String q = filter == null ? "" : filter.toLowerCase();
        if (appts != null) {
            for (int i = 0; i < appointmentRepository.getAppointmentCount(); i++) {
                Appointment a = appts[i];
                if (a == null) continue;
                if (q.length() > 0 && !a.getAppointmentId().toLowerCase().contains(q)
                        && !a.getPatientId().toLowerCase().contains(q)
                        && !a.getStatus().toLowerCase().contains(q)) {
                    continue;
                }
                Doctor d = slotRepository.findDoctor(a.getDoctorId());
                String docName = d != null ? d.getFullName() : a.getDoctorId();
                tableModel.addRow(new Object[] {
                    a.getAppointmentId(), a.getPatientId(), docName, a.getSlotId(),
                    a.getScheduledAt(), a.getStatus(), a.getQrToken(),
                    a.getDepositAmount(), a.getChiefComplaint()
                });
            }
        }
    }
}
