package hospital.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import hospital.model.Doctor;
import hospital.model.TimeSlot;
import hospital.service.AppointmentMgr;
import hospital.service.SlotRepository;

/**
 * Screen 2: Doctor Availability Search (UC-02).
 */
public class DoctorSearchPanel extends JPanel {
    private HospitalAppFrame parentFrame;
    private AppointmentMgr appointmentMgr;
    private SlotRepository slotRepository;

    private JTextField specialtyField;
    private JTextField locationField;
    private JTextField dateField;
    private DefaultTableModel resultsModel;
    private JTable resultsTable;
    private JLabel statusLabel;

    public DoctorSearchPanel(HospitalAppFrame parentFrame, AppointmentMgr appointmentMgr,
                             SlotRepository slotRepository) {
        this.parentFrame = parentFrame;
        this.appointmentMgr = appointmentMgr;
        this.slotRepository = slotRepository;
        initLayout();
        performSearch();
    }

    private void initLayout() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filterCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterCard.setBackground(UITheme.CARD_BG);
        filterCard.setBorder(UITheme.createCardBorder("UC-02: Search Doctor Availability"));

        specialtyField = new JTextField(12);
        locationField = new JTextField(12);
        dateField = new JTextField(10);

        JButton searchBtn = UITheme.createPrimaryButton("Search Slots");
        JButton clearBtn = UITheme.createSecondaryButton("Show All Open");

        filterCard.add(new JLabel("Specialty:"));
        filterCard.add(specialtyField);
        filterCard.add(new JLabel("Location:"));
        filterCard.add(locationField);
        filterCard.add(new JLabel("Date (YYYY-MM-DD):"));
        filterCard.add(dateField);
        filterCard.add(searchBtn);
        filterCard.add(clearBtn);
        add(filterCard, BorderLayout.NORTH);

        String[] cols = {"Slot ID", "Doctor ID", "Doctor Name", "Specialty", "Location", "Start Time", "End Time", "Fee (PKR)", "Status"};
        resultsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        resultsTable = new JTable(resultsModel);
        UITheme.styleTable(resultsTable);

        JPanel tableCard = new JPanel(new BorderLayout(6, 6));
        tableCard.setBackground(UITheme.CARD_BG);
        tableCard.setBorder(UITheme.createCardBorder("Available Consultation Slots"));
        tableCard.add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout(10, 8));
        bottomBar.setBackground(UITheme.CARD_BG);
        bottomBar.setBorder(UITheme.createCardBorder(""));
        statusLabel = new JLabel("Showing open slots.");
        statusLabel.setFont(UITheme.FONT_BODY);
        statusLabel.setForeground(UITheme.TEXT_MUTED);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(UITheme.CARD_BG);
        JButton bookSelectedBtn = UITheme.createPrimaryButton("Select Slot & Book Appointment");
        btnPanel.add(bookSelectedBtn);

        bottomBar.add(statusLabel, BorderLayout.WEST);
        bottomBar.add(btnPanel, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { performSearch(); }
        });

        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                specialtyField.setText("");
                locationField.setText("");
                dateField.setText("");
                performSearch();
            }
        });

        bookSelectedBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = resultsTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(DoctorSearchPanel.this,
                            "Please select an available slot from the table first.",
                            "Selection Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String slotId = resultsModel.getValueAt(row, 0).toString();
                parentFrame.navigateToBookWithSlot(slotId);
            }
        });
    }

    public void performSearch() {
        String specialty = specialtyField.getText().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();
        TimeSlot[] matches = appointmentMgr.searchSlots(specialty, location, date);

        resultsModel.setRowCount(0);
        int count = 0;
        if (matches != null) {
            for (int i = 0; i < matches.length; i++) {
                TimeSlot slot = matches[i];
                if (slot != null) {
                    Doctor doc = slotRepository.findDoctor(slot.getDoctorId());
                    String docName = doc != null ? doc.getFullName() : slot.getDoctorId();
                    String spec = doc != null ? doc.getSpecialty() : "-";
                    String loc = doc != null ? doc.getClinicLocation() : "-";
                    double fee = doc != null ? doc.getConsultationFee() : 0.0;
                    resultsModel.addRow(new Object[] {
                        slot.getSlotId(), slot.getDoctorId(), docName, spec, loc,
                        slot.getStartAt(), slot.getEndAt(), fee, slot.getStatus()
                    });
                    count++;
                }
            }
        }
        statusLabel.setText(count == 0
                ? "No open appointments match the current search criteria."
                : "Found " + count + " open consultation slot(s).");
    }
}
