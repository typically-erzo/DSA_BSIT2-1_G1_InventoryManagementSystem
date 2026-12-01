package inventory.gui;

import inventory.model.Product;
import inventory.service.InventoryService;
import inventory.ds.ProductBST;
import inventory.ds.InventoryLinkedList;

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

public class ProductPanel extends JPanel implements ActionListener {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField, idField, nameField, categoryField, qtyField, supplierField, priceField;
    private JButton searchButton, showAllButton, addButton, updateButton, deleteButton, sortBstButton, clearButton;
    private InventoryService inventoryService;

    public ProductPanel() {
        inventoryService = new InventoryService();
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

        JLabel lblSearch = new JLabel("Search Product:");
        lblSearch.setBounds(25, 15, 115, 30);
        lblSearch.setFont(labelFont);
        lblSearch.setForeground(new Color(31, 41, 55));
        add(lblSearch);

        searchField = new JTextField();
        searchField.setBounds(140, 15, 280, 30);
        styleTextField(searchField, fieldFont, fieldBorder);
        add(searchField);

        searchButton = new JButton("Search (BST)");
        searchButton.setBounds(430, 15, 130, 30);
        styleButton(searchButton, new Color(37, 99, 235), btnFont);
        searchButton.addActionListener(this);
        add(searchButton);

        showAllButton = new JButton("Show All");
        showAllButton.setBounds(570, 15, 110, 30);
        styleButton(showAllButton, new Color(100, 116, 139), btnFont);
        showAllButton.addActionListener(this);
        add(showAllButton);

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Quantity", "Supplier ID", "Price ($)"}, 0) {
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
                    categoryField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                    qtyField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                    Object sup = tableModel.getValueAt(row, 4);
                    supplierField.setText(sup == null ? "" : sup.toString());
                    priceField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
                    idField.setEnabled(false);
                    idField.setBackground(new Color(226, 232, 240));
                }
            }
        });

        JLabel lblId = new JLabel("Product ID:");
        lblId.setBounds(25, 335, 100, 28);
        lblId.setFont(labelFont);
        lblId.setForeground(new Color(31, 41, 55));
        add(lblId);

        idField = new JTextField();
        idField.setBounds(135, 335, 285, 28);
        styleTextField(idField, fieldFont, fieldBorder);
        add(idField);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(485, 335, 100, 28);
        lblName.setFont(labelFont);
        lblName.setForeground(new Color(31, 41, 55));
        add(lblName);

        nameField = new JTextField();
        nameField.setBounds(595, 335, 285, 28);
        styleTextField(nameField, fieldFont, fieldBorder);
        add(nameField);

        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setBounds(25, 378, 100, 28);
        lblCategory.setFont(labelFont);
        lblCategory.setForeground(new Color(31, 41, 55));
        add(lblCategory);

        categoryField = new JTextField();
        categoryField.setBounds(135, 378, 285, 28);
        styleTextField(categoryField, fieldFont, fieldBorder);
        add(categoryField);

        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setBounds(485, 378, 100, 28);
        lblQty.setFont(labelFont);
        lblQty.setForeground(new Color(31, 41, 55));
        add(lblQty);

        qtyField = new JTextField();
        qtyField.setBounds(595, 378, 285, 28);
        styleTextField(qtyField, fieldFont, fieldBorder);
        add(qtyField);

        JLabel lblSupplier = new JLabel("Supplier ID:");
        lblSupplier.setBounds(25, 421, 100, 28);
        lblSupplier.setFont(labelFont);
        lblSupplier.setForeground(new Color(31, 41, 55));
        add(lblSupplier);

        supplierField = new JTextField();
        supplierField.setBounds(135, 421, 285, 28);
        styleTextField(supplierField, fieldFont, fieldBorder);
        add(supplierField);

        JLabel lblPrice = new JLabel("Price ($):");
        lblPrice.setBounds(485, 421, 100, 28);
        lblPrice.setFont(labelFont);
        lblPrice.setForeground(new Color(31, 41, 55));
        add(lblPrice);

        priceField = new JTextField();
        priceField.setBounds(595, 421, 285, 28);
        styleTextField(priceField, fieldFont, fieldBorder);
        add(priceField);

        addButton = new JButton("Add Product");
        addButton.setBounds(25, 480, 150, 36);
        styleButton(addButton, new Color(16, 185, 129), btnFont);
        addButton.addActionListener(this);
        add(addButton);

        updateButton = new JButton("Update Selected");
        updateButton.setBounds(188, 480, 155, 36);
        styleButton(updateButton, new Color(37, 99, 235), btnFont);
        updateButton.addActionListener(this);
        add(updateButton);

        deleteButton = new JButton("Delete Product");
        deleteButton.setBounds(356, 480, 150, 36);
        styleButton(deleteButton, new Color(220, 38, 38), btnFont);
        deleteButton.addActionListener(this);
        add(deleteButton);

        sortBstButton = new JButton("Sort by Price (BST)");
        sortBstButton.setBounds(519, 480, 180, 36);
        styleButton(sortBstButton, new Color(124, 58, 237), btnFont);
        sortBstButton.addActionListener(this);
        add(sortBstButton);

        clearButton = new JButton("Clear Form");
        clearButton.setBounds(712, 480, 140, 36);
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
            List<Product> products = inventoryService.getAllProducts();
            InventoryLinkedList list = new InventoryLinkedList();
            for (Product p : products) {
                list.add(p);
            }
            for (Product p : list.toList()) {
                tableModel.addRow(new Object[]{
                        p.getId(), p.getName(), p.getCategory(), p.getQuantity(), p.getSupplierId(), p.getPrice()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton) {
            String query = searchField.getText().trim();
            if (query.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a Product ID, Name, Category, or exact Price to search.", "Search Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                List<Product> products = inventoryService.getAllProducts();
                ProductBST bst = new ProductBST();
                for (Product p : products) {
                    bst.insert(p);
                }

                tableModel.setRowCount(0);
                boolean foundByPrice = false;
                try {
                    double targetPrice = Double.parseDouble(query);
                    Product priceMatch = bst.searchByPrice(targetPrice); // O(log n) direct BST lookup
                    if (priceMatch != null) {
                        tableModel.addRow(new Object[]{
                                priceMatch.getId(), priceMatch.getName(), priceMatch.getCategory(),
                                priceMatch.getQuantity(), priceMatch.getSupplierId(), priceMatch.getPrice()
                        });
                        foundByPrice = true;
                    }
                } catch (NumberFormatException ignored) {
                }

                if (!foundByPrice) {
                    List<Product> categoryMatches = bst.searchByCategory(query);
                    if (!categoryMatches.isEmpty()) {
                        for (Product p : categoryMatches) {
                            tableModel.addRow(new Object[]{
                                    p.getId(), p.getName(), p.getCategory(),
                                    p.getQuantity(), p.getSupplierId(), p.getPrice()
                            });
                        }
                    } else {
                        String lowerQuery = query.toLowerCase();
                        for (Product p : bst.inOrderTraversal()) {
                            if (p.getId().toLowerCase().contains(lowerQuery)
                                    || p.getName().toLowerCase().contains(lowerQuery)) {
                                tableModel.addRow(new Object[]{
                                        p.getId(), p.getName(), p.getCategory(),
                                        p.getQuantity(), p.getSupplierId(), p.getPrice()
                                });
                            }
                        }
                    }
                }

                if (tableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No products matched '" + query + "'.", "No Results", JOptionPane.INFORMATION_MESSAGE);
                    refreshTable();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error searching products: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == showAllButton) {
            searchField.setText("");
            refreshTable();
        } else if (e.getSource() == addButton) {
            if (!idField.isEnabled()) {
                JOptionPane.showMessageDialog(this,
                        "You have selected an existing product row.\nClick 'Clear Form' to enter a new Product ID, or click 'Update Selected' to update this product.",
                        "Action Not Allowed",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            String supplierId = supplierField.getText().trim();
            String qtyStr = qtyField.getText().trim();
            String priceStr = priceField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || category.isEmpty() || supplierId.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all text fields before adding a product.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int quantity = Integer.parseInt(qtyStr);
                double price = Double.parseDouble(priceStr);

                if (quantity < 0 || price <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity cannot be negative and Price must be greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Product p = new Product(id, name, category, quantity, supplierId, price);
                inventoryService.addProduct(p);
                refreshTable();
                clearForm();
                JOptionPane.showMessageDialog(this, "Product added successfully.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Quantity must be an integer and Price must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) {
                    JOptionPane.showMessageDialog(this,
                            "Product ID '" + id + "' already exists.\nPlease use a unique Product ID.",
                            "Duplicate Product ID",
                            JOptionPane.WARNING_MESSAGE);
                } else if (ex.getErrorCode() == 1452) {
                    JOptionPane.showMessageDialog(this,
                            "Supplier ID '" + supplierId + "' does not exist.\nPlease register this supplier in the Suppliers Directory tab first.",
                            "Invalid Supplier ID",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error adding product: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (e.getSource() == updateButton) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            String supplierId = supplierField.getText().trim();
            String qtyStr = qtyField.getText().trim();
            String priceStr = priceField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || category.isEmpty() || supplierId.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a product from the table to update, and make sure all fields are filled.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int quantity = Integer.parseInt(qtyStr);
                double price = Double.parseDouble(priceStr);

                if (quantity < 0 || price <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity cannot be negative and Price must be greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Product p = new Product(id, name, category, quantity, supplierId, price);
                boolean updated = inventoryService.updateProduct(p);
                refreshTable();
                clearForm();
                if (updated) {
                    JOptionPane.showMessageDialog(this, "Product updated successfully.");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Product ID '" + id + "' no longer exists. Nothing was updated.",
                            "Not Found",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Quantity must be an integer and Price must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1452) {
                    JOptionPane.showMessageDialog(this,
                            "Supplier ID '" + supplierId + "' does not exist.\nPlease register this supplier in the Suppliers Directory tab first.",
                            "Invalid Supplier ID",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error updating product: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (e.getSource() == deleteButton) {
            String id = idField.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a product to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete Product '" + id + "'?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                boolean deleted = inventoryService.deleteProduct(id);
                refreshTable();
                clearForm();
                if (deleted) {
                    JOptionPane.showMessageDialog(this, "Product deleted successfully.");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Product ID '" + id + "' no longer exists. Nothing was deleted.",
                            "Not Found",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Cannot delete Product '" + id + "' because it has stock order history.",
                            "Product In Use",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error deleting product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (e.getSource() == sortBstButton) {
            try {
                List<Product> products = inventoryService.getAllProducts();
                ProductBST bst = new ProductBST();
                for (Product p : products) {
                    bst.insert(p);
                }
                List<Product> sorted = bst.inOrderTraversal();
                tableModel.setRowCount(0);
                for (Product p : sorted) {
                    tableModel.addRow(new Object[]{
                            p.getId(), p.getName(), p.getCategory(), p.getQuantity(), p.getSupplierId(), p.getPrice()
                    });
                }
                JOptionPane.showMessageDialog(this, "Products sorted by price using Binary Search Tree (BST).");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error sorting: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
        categoryField.setText("");
        qtyField.setText("");
        supplierField.setText("");
        priceField.setText("");
        table.clearSelection();
    }
}