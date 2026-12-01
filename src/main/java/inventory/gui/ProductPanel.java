package inventory.gui;

import inventory.model.Product;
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
import java.util.ArrayList;
import java.util.List;

public class ProductPanel extends JPanel implements ActionListener {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField, idField, nameField, categoryField, qtyField, priceField;
    private JComboBox<String> supplierBox;
    private List<String> supplierIds = new ArrayList<>(); // supplier IDs in the same order as the dropdown items
    private JButton searchButton, showAllButton, addButton, updateButton, deleteButton, sortBstButton, clearButton;
    private InventoryManager manager;

    public ProductPanel(InventoryManager manager) {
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
        UIStyle.addLabel(this, "Search Product:", 25, 15, 115, 30);

        searchField = UIStyle.addTextField(this, 140, 15, 280, 30);

        searchButton = UIStyle.createButton(this, "Search (BST)", 430, 15, 130, 30, new Color(37, 99, 235), this);
        showAllButton = UIStyle.createButton(this, "Show All", 570, 15, 110, 30, new Color(100, 116, 139), this);
    }

    private void initTable() {
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Quantity", "Supplier ID", "Price ($)"}, 0) {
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
        idField = UIStyle.addLabeledField(this, "Product ID:", 25, 335, 135, 285);
        nameField = UIStyle.addLabeledField(this, "Name:", 485, 335, 595, 285);
        categoryField = UIStyle.addLabeledField(this, "Category:", 25, 378, 135, 285);
        qtyField = UIStyle.addLabeledField(this, "Quantity:", 485, 378, 595, 285);
        UIStyle.addLabel(this, "Supplier:", 25, 421, 100, 28);
        supplierBox = new JComboBox<>();
        supplierBox.setBounds(135, 421, 285, 28);
        UIStyle.styleComboBox(supplierBox);
        add(supplierBox);
        priceField = UIStyle.addLabeledField(this, "Price ($):", 485, 421, 595, 285);
    }

    private void initActionButtons() {
        addButton = UIStyle.createButton(this, "Add Product", 25, 480, 150, 36, new Color(16, 185, 129), this);
        updateButton = UIStyle.createButton(this, "Update Selected", 188, 480, 155, 36, new Color(37, 99, 235), this);
        deleteButton = UIStyle.createButton(this, "Delete Product", 356, 480, 150, 36, new Color(220, 38, 38), this);
        sortBstButton = UIStyle.createButton(this, "Sort by Price (BST)", 519, 480, 180, 36, new Color(124, 58, 237), this);
        clearButton = UIStyle.createButton(this, "Clear Form", 712, 480, 140, 36, new Color(100, 116, 139), this);
    }

    public void refreshTable() {
        loadSupplierChoices();
        loadRows(manager.getAllProducts());
    }

    // Fills the dropdown from the suppliers in the manager (hash table), keeping the current choice if it still exists
    private void loadSupplierChoices() {
        String previous = getSelectedSupplierId();
        supplierBox.removeAllItems();
        supplierIds.clear();
        for (Supplier s : manager.getAllSuppliers()) {
            supplierIds.add(s.getId());
            supplierBox.addItem(s.getId() + " - " + s.getName());
        }
        selectSupplier(previous);
    }

    private String getSelectedSupplierId() {
        int index = supplierBox.getSelectedIndex();
        return (index >= 0 && index < supplierIds.size()) ? supplierIds.get(index) : "";
    }

    // Selects the dropdown item for this supplier ID (or nothing if it is not in the list)
    private void selectSupplier(String supplierId) {
        supplierBox.setSelectedIndex(supplierIds.indexOf(supplierId));
    }

    private void loadRows(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(), p.getQuantity(), p.getSupplierId(), p.getPrice()
            });
        }
    }

    private void populateFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row != -1) {
            idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
            nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
            categoryField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
            qtyField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
            Object sup = tableModel.getValueAt(row, 4);
            selectSupplier(sup == null ? "" : sup.toString());
            priceField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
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
            handleAddProduct();
        } else if (src == updateButton) {
            handleUpdateProduct();
        } else if (src == deleteButton) {
            handleDeleteProduct();
        } else if (src == sortBstButton) {
            loadRows(manager.getProductsSortedByPrice());
            JOptionPane.showMessageDialog(this, "Products sorted by price using Binary Search Tree (BST).");
        } else if (src == clearButton) {
            clearForm();
        }
    }

    private void handleSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a Product ID, Name, Category, or exact Price to search.", "Search Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Product> matches = manager.searchProducts(query);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No products matched '" + query + "'.", "No Results", JOptionPane.INFORMATION_MESSAGE);
            refreshTable();
        } else {
            loadRows(matches);
        }
    }

    private void handleAddProduct() {
        if (!idField.isEnabled()) {
            JOptionPane.showMessageDialog(this,
                    "You have selected an existing product row.\nClick 'Clear Form' to enter a new Product ID, or click 'Update Selected' to update this product.",
                    "Action Not Allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Product p = parseProductForm(false);
        if (p == null) return;

        try {
            manager.addProduct(p);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Product added successfully.");
        } catch (SQLException ex) {
            showProductSqlError(ex, p.getId(), p.getSupplierId());
        }
    }

    private void handleUpdateProduct() {
        Product p = parseProductForm(true);
        if (p == null) return;

        try {
            boolean updated = manager.updateProduct(p);
            refreshTable();
            clearForm();
            if (updated) {
                JOptionPane.showMessageDialog(this, "Product updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Product ID '" + p.getId() + "' no longer exists. Nothing was updated.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            showProductSqlError(ex, p.getId(), p.getSupplierId());
        }
    }

    private void handleDeleteProduct() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a product to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete Product '" + id + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = manager.deleteProduct(id);
            refreshTable();
            clearForm();
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Product deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Product ID '" + id + "' no longer exists. Nothing was deleted.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            showProductSqlError(ex, id, "");
        }
    }

    private Product parseProductForm(boolean isUpdate) {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String supplierId = getSelectedSupplierId();
        String qtyStr = qtyField.getText().trim();
        String priceStr = priceField.getText().trim();

        if (supplierIds.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No suppliers registered yet.\nPlease add a supplier in the Suppliers Directory tab first.", "No Suppliers", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (id.isEmpty() || name.isEmpty() || category.isEmpty() || supplierId.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            String msg = isUpdate
                    ? "Select a product from the table to update, and make sure all fields (including the supplier) are filled."
                    : "Please fill in all fields, including the supplier dropdown, before adding a product.";
            JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        try {
            int quantity = Integer.parseInt(qtyStr);
            double price = Double.parseDouble(priceStr);
            if (quantity < 0 || price <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative and Price must be greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return new Product(id, name, category, quantity, supplierId, price);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Quantity must be an integer and Price must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void showProductSqlError(SQLException ex, String prodId, String supplierId) {
        if (ex.getErrorCode() == InventoryManager.ERR_DUPLICATE_KEY) {
            JOptionPane.showMessageDialog(this, "Product ID '" + prodId + "' already exists.\nPlease use a unique Product ID.", "Duplicate Product ID", JOptionPane.WARNING_MESSAGE);
        } else if (ex.getErrorCode() == InventoryManager.ERR_PARENT_MISSING) {
            JOptionPane.showMessageDialog(this, "Supplier ID '" + supplierId + "' does not exist.\nPlease register this supplier in the Suppliers Directory tab first.", "Invalid Supplier ID", JOptionPane.WARNING_MESSAGE);
        } else if (ex.getErrorCode() == InventoryManager.ERR_STILL_REFERENCED) {
            JOptionPane.showMessageDialog(this, "Cannot delete Product '" + prodId + "' because it has stock order history.", "Product In Use", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        idField.setText("");
        idField.setEnabled(true);
        idField.setBackground(Color.WHITE);
        nameField.setText("");
        categoryField.setText("");
        qtyField.setText("");
        supplierBox.setSelectedIndex(-1);
        priceField.setText("");
        table.clearSelection();
    }
}