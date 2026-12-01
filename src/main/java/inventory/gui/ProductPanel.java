package inventory.gui;

import inventory.model.Product;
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

public class ProductPanel extends JPanel implements ActionListener {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField, idField, nameField, categoryField, qtyField, supplierField, priceField;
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
        JLabel lblSearch = new JLabel("Search Product:");
        lblSearch.setBounds(25, 15, 115, 30);
        lblSearch.setFont(UIStyle.LABEL_FONT);
        lblSearch.setForeground(UIStyle.TEXT_DARK);
        add(lblSearch);

        searchField = new JTextField();
        searchField.setBounds(140, 15, 280, 30);
        UIStyle.styleTextField(searchField);
        add(searchField);

        searchButton = createButton("Search (BST)", 430, 15, 130, 30, new Color(37, 99, 235));
        showAllButton = createButton("Show All", 570, 15, 110, 30, new Color(100, 116, 139));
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
        idField = addLabeledField("Product ID:", 25, 335, 135, 285);
        nameField = addLabeledField("Name:", 485, 335, 595, 285);
        categoryField = addLabeledField("Category:", 25, 378, 135, 285);
        qtyField = addLabeledField("Quantity:", 485, 378, 595, 285);
        supplierField = addLabeledField("Supplier ID:", 25, 421, 135, 285);
        priceField = addLabeledField("Price ($):", 485, 421, 595, 285);
    }

    private void initActionButtons() {
        addButton = createButton("Add Product", 25, 480, 150, 36, new Color(16, 185, 129));
        updateButton = createButton("Update Selected", 188, 480, 155, 36, new Color(37, 99, 235));
        deleteButton = createButton("Delete Product", 356, 480, 150, 36, new Color(220, 38, 38));
        sortBstButton = createButton("Sort by Price (BST)", 519, 480, 180, 36, new Color(124, 58, 237));
        clearButton = createButton("Clear Form", 712, 480, 140, 36, new Color(100, 116, 139));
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
        loadRows(manager.getAllProducts());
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
            supplierField.setText(sup == null ? "" : sup.toString());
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
        String supplierId = supplierField.getText().trim();
        String qtyStr = qtyField.getText().trim();
        String priceStr = priceField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || category.isEmpty() || supplierId.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            String msg = isUpdate
                    ? "Select a product from the table to update, and make sure all fields are filled."
                    : "Please fill in all text fields before adding a product.";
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
        supplierField.setText("");
        priceField.setText("");
        table.clearSelection();
    }
}