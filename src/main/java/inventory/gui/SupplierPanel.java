package inventory.gui;

import inventory.model.Supplier;
import inventory.service.SupplierRegistryService;
import inventory.ds.SupplierHashTable;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class SupplierPanel extends JPanel implements ActionListener {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField, idField, nameField, contactField, addressField;
    private JButton searchButton, showAllButton, addButton, updateButton, deleteButton, clearButton;
    private SupplierRegistryService supplierService;
    private MainFrame mainFrame;

    public SupplierPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        supplierService = new SupplierRegistryService();
        setLayout(null); // Pure absolute layout
        setBounds(0, 0, 950, 620);
        setBackground(new Color(244, 246, 249));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 12);

        Border fieldBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        );

        JLabel lblSearch = new JLabel("Search Supplier:");
        lblSearch.setBounds(25, 15, 115, 30);
        lblSearch.setFont(labelFont);
        lblSearch.setForeground(new Color(31, 41, 55));
        add(lblSearch);

        searchField = new JTextField();
        searchField.setBounds(140, 15, 280, 30);
        styleTextField(searchField, fieldFont, fieldBorder);
        add(searchField);

        searchButton = new JButton("Search (Hash)");
        searchButton.setBounds(430, 15, 135, 30);
        styleButton(searchButton, new Color(37, 99, 235), btnFont);
        searchButton.addActionListener(this);
        add(searchButton);

        showAllButton = new JButton("Show All");
        showAllButton.setBounds(575, 15, 110, 30);
        styleButton(showAllButton, new Color(100, 116, 139), btnFont);
        showAllButton.addActionListener(this);
        add(showAllButton);

        tableModel = new DefaultTableModel(new String[]{"Supplier ID", "Name", "Contact Info", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(25, 55, 895, 255);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                    nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                    contactField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                    addressField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                    idField.setEnabled(false);
                    idField.setBackground(new Color(226, 232, 240));
                }
            }
        });

        JLabel lblId = new JLabel("Supplier ID:");
        lblId.setBounds(25, 340, 100, 28);
        lblId.setFont(labelFont);
        lblId.setForeground(new Color(31, 41, 55));
        add(lblId);

        idField = new JTextField();
        idField.setBounds(135, 340, 300, 28);
        styleTextField(idField, fieldFont, fieldBorder);
        add(idField);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(485, 340, 100, 28);
        lblName.setFont(labelFont);
        lblName.setForeground(new Color(31, 41, 55));
        add(lblName);

        nameField = new JTextField();
        nameField.setBounds(595, 340, 300, 28);
        styleTextField(nameField, fieldFont, fieldBorder);
        add(nameField);

        JLabel lblContact = new JLabel("Contact:");
        lblContact.setBounds(25, 385, 100, 28);
        lblContact.setFont(labelFont);
        lblContact.setForeground(new Color(31, 41, 55));
        add(lblContact);

        contactField = new JTextField();
        contactField.setBounds(135, 385, 300, 28);
        styleTextField(contactField, fieldFont, fieldBorder);
        add(contactField);

        JLabel lblAddress = new JLabel("Address:");
        lblAddress.setBounds(485, 385, 100, 28);
        lblAddress.setFont(labelFont);
        lblAddress.setForeground(new Color(31, 41, 55));
        add(lblAddress);

        addressField = new JTextField();
        addressField.setBounds(595, 385, 300, 28);
        styleTextField(addressField, fieldFont, fieldBorder);
        add(addressField);

        addButton = new JButton("Add Supplier");
        addButton.setBounds(25, 445, 160, 36);
        styleButton(addButton, new Color(16, 185, 129), btnFont);
        addButton.addActionListener(this);
        add(addButton);

        updateButton = new JButton("Update Selected");
        updateButton.setBounds(200, 445, 165, 36);
        styleButton(updateButton, new Color(37, 99, 235), btnFont);
        updateButton.addActionListener(this);
        add(updateButton);

        deleteButton = new JButton("Delete Supplier");
        deleteButton.setBounds(380, 445, 160, 36);
        styleButton(deleteButton, new Color(220, 38, 38), btnFont);
        deleteButton.addActionListener(this);
        add(deleteButton);

        clearButton = new JButton("Clear Form");
        clearButton.setBounds(555, 445, 140, 36);
        styleButton(clearButton, new Color(100, 116, 139), btnFont);
        clearButton.addActionListener(this);
        add(clearButton);

        refreshTable();
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(28);
        t.setGridColor(new Color(226, 232, 240));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(new Color(30, 58, 138));
        t.setShowVerticalLines(false);

        JTableHeader header = t.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(30, 41, 59));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 32));
    }

    private void styleTextField(JTextField field, Font font, Border border) {
        field.setFont(font);
        field.setBackground(Color.WHITE);
        field.setForeground(new Color(15, 23, 42));
        field.setBorder(border);
    }

    private void styleButton(JButton btn, Color bg, Font font) {
        btn.setFont(font);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Supplier> suppliers = supplierService.getAllSuppliers();

            SupplierHashTable hashTable = new SupplierHashTable();
            for (Supplier s : suppliers) {
                hashTable.put(s);
            }

            for (Supplier s : hashTable.getAllSuppliers()) {
                tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getContactInfo(), s.getAddress()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading suppliers: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton) {
            String query = searchField.getText().trim();
            if (query.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a Supplier ID or Name to search.", "Search Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                List<Supplier> suppliers = supplierService.getAllSuppliers();
                SupplierHashTable hashTable = new SupplierHashTable();
                for (Supplier s : suppliers) {
                    hashTable.put(s);
                }

                tableModel.setRowCount(0);
                Supplier exactMatch = hashTable.get(query); // O(1) direct HashTable lookup
                if (exactMatch != null) {
                    tableModel.addRow(new Object[]{
                            exactMatch.getId(), exactMatch.getName(), exactMatch.getContactInfo(), exactMatch.getAddress()
                    });
                } else {
                    String lowerQuery = query.toLowerCase();
                    for (Supplier s : hashTable.getAllSuppliers()) {
                        if (s.getId().toLowerCase().contains(lowerQuery)
                                || s.getName().toLowerCase().contains(lowerQuery)) {
                            tableModel.addRow(new Object[]{
                                    s.getId(), s.getName(), s.getContactInfo(), s.getAddress()
                            });
                        }
                    }
                }

                if (tableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No suppliers matched '" + query + "'.", "No Results", JOptionPane.INFORMATION_MESSAGE);
                    refreshTable();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error searching suppliers: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == showAllButton) {
            searchField.setText("");
            refreshTable();
        } else if (e.getSource() == addButton) {
            if (!idField.isEnabled()) {
                JOptionPane.showMessageDialog(this,
                        "You have selected an existing supplier row.\nClick 'Clear Form' to enter a new Supplier ID, or click 'Update Selected' to update this supplier.",
                        "Action Not Allowed",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String contact = contactField.getText().trim();
            String address = addressField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || contact.isEmpty() || address.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "All fields (Supplier ID, Name, Contact, Address) are required!",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                Supplier s = new Supplier(id, name, contact, address);
                supplierService.addSupplier(s);
                refreshTable();
                clearForm();
                JOptionPane.showMessageDialog(this, "Supplier added successfully.");
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) {
                    JOptionPane.showMessageDialog(this,
                            "Supplier ID '" + id + "' already exists.\nPlease use a unique Supplier ID.",
                            "Duplicate Supplier ID",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error adding supplier: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (e.getSource() == updateButton) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String contact = contactField.getText().trim();
            String address = addressField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || contact.isEmpty() || address.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Select a supplier from the table to update, and make sure all fields are filled.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Supplier s = new Supplier(id, name, contact, address);
                boolean updated = supplierService.updateSupplier(s);
                refreshTable();
                clearForm();
                if (updated) {
                    JOptionPane.showMessageDialog(this, "Supplier updated successfully.");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Supplier ID '" + id + "' no longer exists. Nothing was updated.",
                            "Not Found",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating supplier: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == deleteButton) {
            String id = idField.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a supplier to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete Supplier '" + id + "'?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                boolean deleted = supplierService.deleteSupplier(id);
                clearForm();
                if (mainFrame != null) {
                    mainFrame.refreshDependentPanel();
                } else {
                    refreshTable();
                }
                if (deleted) {
                    JOptionPane.showMessageDialog(this, "Supplier deleted successfully.");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Supplier ID '" + id + "' no longer exists. Nothing was deleted.",
                            "Not Found",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Cannot delete Supplier '" + id + "' because existing products still reference it.\nDelete or reassign those products first.",
                            "Supplier In Use",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error deleting supplier: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (e.getSource() == clearButton) {
            clearForm();
        }
    }

    private void clearForm() {
        idField.setText("");
        idField.setEnabled(true);
        idField.setBackground(Color.WHITE);
        nameField.setText("");
        contactField.setText("");
        addressField.setText("");
        table.clearSelection();
    }
}