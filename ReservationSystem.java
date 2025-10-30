package app;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ReservationSystem extends JFrame {
    private ReservationManager manager;
    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField tfName, tfPhone, tfDate, tfTime, tfPeople, tfTableNo;
    private JButton btnAdd, btnUpdate, btnDelete, btnRefresh, btnClear;

    public ReservationSystem() {
        super("Restaurant Table Reservation System");
        System.out.println("[INFO] Starting ReservationSystem UI...");
        manager = new ReservationManager("reservations.csv");
        initUI();
        loadTable();
        System.out.println("[INFO] UI launched successfully.");
    }

    private void initUI() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) { /* ignore */ }

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900,600);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10,10));
        main.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        add(main);

        // Left: form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(320, 0));
        form.setBorder(BorderFactory.createTitledBorder("Reservation Details"));

        tfName = new JTextField();
        tfPhone = new JTextField();
        tfDate = new JTextField("YYYY-MM-DD");
        tfTime = new JTextField("HH:MM");
        tfPeople = new JTextField();
        tfTableNo = new JTextField();

        form.add(labeled("Customer Name", tfName));
        form.add(labeled("Phone", tfPhone));
        form.add(labeled("Date", tfDate));
        form.add(labeled("Time", tfTime));
        form.add(labeled("People", tfPeople));
        form.add(labeled("Table No.", tfTableNo));

        btnAdd = new JButton("Add Reservation");
        btnUpdate = new JButton("Update Selected");
        btnDelete = new JButton("Delete Selected");
        btnRefresh = new JButton("Refresh");
        btnClear = new JButton("Clear Form");

        JPanel buttons = new JPanel(new GridLayout(5,1,6,6));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnRefresh);
        buttons.add(btnClear);

        form.add(Box.createVerticalStrut(8));
        form.add(buttons);

        main.add(form, BorderLayout.WEST);

        // Right: table
        String[] cols = {"ID","Name","Phone","Date","Time","People","TableNo"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Reservations"));
        main.add(sp, BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnRefresh.addActionListener(e -> loadTable());
        btnClear.addActionListener(e -> clearForm());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) populateFormFromSelection();
            }
        });
    }

    private JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(4,4));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(100,20));
        p.add(l, BorderLayout.WEST);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void onAdd() {
        try {
            String name = tfName.getText().trim();
            String phone = tfPhone.getText().trim();
            String date = tfDate.getText().trim();
            String time = tfTime.getText().trim();
            int people = Integer.parseInt(tfPeople.getText().trim());
            int tableNo = Integer.parseInt(tfTableNo.getText().trim());
            if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter name"); return; }
            manager.add(name, phone, date, time, people, tableNo);
            loadTable();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void onUpdate() {
        int sel = table.getSelectedRow();
        if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a reservation to update"); return; }
        int id = Integer.parseInt(tableModel.getValueAt(sel, 0).toString());
        try {
            String name = tfName.getText().trim();
            String phone = tfPhone.getText().trim();
            String date = tfDate.getText().trim();
            String time = tfTime.getText().trim();
            int people = Integer.parseInt(tfPeople.getText().trim());
            int tableNo = Integer.parseInt(tfTableNo.getText().trim());
            manager.update(id, name, phone, date, time, people, tableNo);
            loadTable();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void onDelete() {
        int sel = table.getSelectedRow();
        if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a reservation to delete"); return; }
        int id = Integer.parseInt(tableModel.getValueAt(sel, 0).toString());
        int ans = JOptionPane.showConfirmDialog(this, "Delete reservation ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ans == JOptionPane.YES_OPTION) {
            manager.delete(id);
            loadTable();
            clearForm();
        }
    }

    private void populateFormFromSelection() {
        int sel = table.getSelectedRow();
        if (sel < 0) return;
        tfName.setText(tableModel.getValueAt(sel,1).toString());
        tfPhone.setText(tableModel.getValueAt(sel,2).toString());
        tfDate.setText(tableModel.getValueAt(sel,3).toString());
        tfTime.setText(tableModel.getValueAt(sel,4).toString());
        tfPeople.setText(tableModel.getValueAt(sel,5).toString());
        tfTableNo.setText(tableModel.getValueAt(sel,6).toString());
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        List<Reservation> list = manager.list();
        for (Reservation r : list) {
            tableModel.addRow(new Object[] {
                r.getId(), r.getName(), r.getPhone(), r.getDate(), r.getTime(), r.getPeople(), r.getTableNo()
            });
        }
    }

    private void clearForm() {
        tfName.setText(""); tfPhone.setText(""); tfDate.setText("YYYY-MM-DD"); tfTime.setText("HH:MM"); tfPeople.setText(""); tfTableNo.setText(""); 
    }

    public static void main(String[] args) {
        try {
            SwingUtilities.invokeLater(() -> {
                ReservationSystem rs = new ReservationSystem();
                rs.setVisible(true);
            });
        } catch (Throwable t) {
            System.err.println("[ERROR] Uncaught exception in main:");
            t.printStackTrace();
        }
    }
}
