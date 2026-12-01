package inventory.gui;

import inventory.model.Supplier;
import inventory.service.InventoryManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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
    private InventoryManager manager;
    private MainFrame mainFrame;

    public SupplierPanel(MainFrame mainFrame, InventoryManager manager) {
        this.mainFrame = mainFrame;
        this.manager = manager;
        setLayout(null); // Pure absolute layout
        setBounds(0, 0, 950, 620);
        setBackground(UIStyle.PANEL_BG);

        initSearchBar();
        initTable();
        initFormFields();
        initActionButtons();
        refreshTable();
    }

    private void initSearchBar() {
        JLabel lblSearch = new JLabel("Search Supplier:");
        lblSearch.setBounds(25, 15, 115, 30);
        lblSearch.setFont(UIStyle.LABEL_FONT);
        lblSearch.setForeground(UIStyle.TEXT_DARK);
        add(lblSearch);

        searchField = new JTextField();
        searchField.setBounds(140, 15, 280, 30);
        UIStyle.styleTextField(searchField);
        add(searchField);

        searchButton = createButton("Search (Hash)", 430, 15, 135, 30, new Color(37, 99, 235));
        showAllButton = createButton("Show All", 575, 15, 110, 30, new Color(100, 116, 139));
    }

    private void initTable() {
        tableModel = new DefaultTableModel(new String[]{"Supplier ID", "Name", "Contact Info", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(25, 55, 895, 255);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                populateFormFromSelectedRow();
            }
        });
    }

    private void initFormFields() {
        idField = addLabeledField("Supplier ID:", 25, 340, 135, 300);
        nameField = addLabeledField("Name:", 485, 340, 595, 300);
        contactField = addLabeledField("Contact:", 25, 385, 135, 300);
        addressField = addLabeledField("Address:", 485, 385, 595, 300);
    }

    private void initActionButtons() {
        addButton = createButton("Add Supplier", 25, 445, 160, 36, new Color(16, 185, 129));
        updateButton = createButton("Update Selected", 200, 445, 165, 36, new Color(37, 99, 235));
        deleteButton = createButton("Delete Supplier", 380, 445, 160, 36, new Color(220, 38, 38));
        clearButton = createButton("Clear Form", 555, 445, 140, 36, new Color(100, 116, 139));
    }

    private JTextField addLabeledField(String text, int lblX, int y, int fieldX, int fieldW) {
        JLabel label = new JLabel(text);
        label.setBounds(lblX, y, 100, 28);
        label.setFont(UIStyle.LABEL_FONT);
        label.setForeground(UIStyle.TEXT_DARK);
        add(label);

        JTextField field = new JTextField();
        field.setBounds(fieldX, y, fieldW, 28);
        UIStyle.styleTextField(field);
        add(field);
        return field;
    }

    private JButton createButton(String text, int x, int y, int w, int h, Color bg) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, w, h);
        UIStyle.styleButton(btn, bg);
        btn.addActionListener(this);
        add(btn);
        return btn;
    }

    public void refreshTable() {
        loadRows(manager.getAllSuppliers());
    }

    private void loadRows(List<Supplier> suppliers) {
        tableModel.setRowCount(0);
        for (Supplier s : suppliers) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getContactInfo(), s.getAddress()});
        }
    }

    private void populateFormFromSelectedRow() {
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

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == searchButton) {
            handleSearch();
        } else if (src == showAllButton) {
            searchField.setText("");
            refreshTable();
        } else if (src == addButton) {
            handleAddSupplier();
        } else if (src == updateButton) {
            handleUpdateSupplier();
        } else if (src == deleteButton) {
            handleDeleteSupplier();
        } else if (src == clearButton) {
            clearForm();
        }
    }

    private void handleSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a Supplier ID or Name to search.", "Search Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Supplier> matches = manager.searchSuppliers(query);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No suppliers matched '" + query + "'.", "No Results", JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } else {
            loadRows(matches);
        }
    }

    private void handleAddSupplier() {
        if (!idField.isEnabled()) {
            JOptionPane.showMessageDialog(this,
                    "You have selected an existing supplier row.\nClick 'Clear Form' to enter a new Supplier ID, or click 'Update Selected' to update this supplier.",
                    "Action Not Allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Supplier s = parseSupplierForm(false);
        if (s == null) return;

        try {
            manager.addSupplier(s);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Supplier added successfully.");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == InventoryManager.ERR_DUPLICATE_KEY) {
                JOptionPane.showMessageDialog(this, "Supplier ID '" + s.getId() + "' already exists.\nPlease use a unique Supplier ID.", "Duplicate Supplier ID", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error adding supplier: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleUpdateSupplier() {
        Supplier s = parseSupplierForm(true);
        if (s == null) return;

        try {
            boolean updated = manager.updateSupplier(s);
            refreshTable();
            clearForm();
            if (updated) {
                JOptionPane.showMessageDialog(this, "Supplier updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Supplier ID '" + s.getId() + "' no longer exists. Nothing was updated.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating supplier: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteSupplier() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a supplier to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete Supplier '" + id + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = manager.deleteSupplier(id);
            clearForm();
            if (mainFrame != null) {
                mainFrame.refreshAllPanels();
            } else {
                refreshTable();
            }
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Supplier deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Supplier ID '" + id + "' no longer exists. Nothing was deleted.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == InventoryManager.ERR_STILL_REFERENCED) {
                JOptionPane.showMessageDialog(this, "Cannot delete Supplier '" + id + "' because existing products still reference it.\nDelete or reassign those products first.", "Supplier In Use", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting supplier: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Supplier parseSupplierForm(boolean isUpdate) {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String address = addressField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || contact.isEmpty() || address.isEmpty()) {
            String msg = isUpdate
                    ? "Select a supplier from the table to update, and make sure all fields are filled."
                    : "All fields (Supplier ID, Name, Contact, Address) are required!";
            JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Supplier(id, name, contact, address);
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