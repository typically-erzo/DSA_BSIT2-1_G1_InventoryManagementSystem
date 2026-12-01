package inventory.gui;

import inventory.model.Product;
import inventory.model.StockOrder;
import inventory.service.InventoryManager;
import inventory.service.StockReportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrderReportPanel extends JPanel implements ActionListener {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField prodIdField, qtyField, costField;
    private JButton orderButton, refreshButton, lowStockButton, cancelButton;
    private InventoryManager manager;
    private MainFrame mainFrame;
    private boolean showingOrders = true;

    public OrderReportPanel(MainFrame mainFrame, InventoryManager manager) {
        this.mainFrame = mainFrame;
        this.manager = manager;

        setLayout(null); // Pure absolute layout
        setBounds(0, 0, 950, 620);
        setBackground(UIStyle.PANEL_BG);

        initTable();
        initFormFields();
        initActionButtons();
        refreshTable();
    }

    private void initTable() {
        tableModel = new DefaultTableModel(new String[]{"Order ID", "Product ID", "Quantity", "Total Cost ($)", "Order Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(25, 20, 895, 290);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane);
    }

    private void initFormFields() {
        prodIdField = addLabeledField("Product ID:", 25, 340, 135, 285);
        qtyField = addLabeledField("Quantity:", 485, 340, 595, 285);
        costField = addLabeledField("Total Cost ($):", 25, 385, 135, 285);
    }

    private void initActionButtons() {
        orderButton = createButton("Place Stock Order", 25, 445, 180, 36, new Color(16, 185, 129));
        refreshButton = createButton("Restock Orders", 220, 445, 165, 36, new Color(37, 99, 235));
        lowStockButton = createButton("Low-Stock Report", 400, 445, 175, 36, new Color(217, 119, 6));
        cancelButton = createButton("Cancel Order", 590, 445, 165, 36, new Color(220, 38, 38));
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
        showingOrders = true;
        tableModel.setColumnIdentifiers(new String[]{"Order ID", "Product ID", "Quantity", "Total Cost ($)", "Order Date"});
        tableModel.setRowCount(0);
        try {
            for (StockOrder o : manager.getAllOrders()) {
                tableModel.addRow(new Object[]{o.getOrderId(), o.getProductId(), o.getQuantity(), o.getTotalCost(), o.getOrderDate()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == orderButton) {
            handlePlaceOrder();
        } else if (src == refreshButton) {
            refreshTable();
        } else if (src == lowStockButton) {
            showLowStockReport();
        } else if (src == cancelButton) {
            handleCancelOrder();
        }
    }

    private void showLowStockReport() {
        showingOrders = false;
        tableModel.setColumnIdentifiers(new String[]{"Product ID", "Product Name", "Category", "Current Stock", "Supplier ID", "Status"});
        tableModel.setRowCount(0);

        List<Product> lowStock = manager.getLowStockProducts(InventoryManager.LOW_STOCK_THRESHOLD);
        for (Product p : lowStock) {
            String status = (p.getQuantity() == 0) ? "OUT OF STOCK" : "LOW STOCK (<= " + InventoryManager.LOW_STOCK_THRESHOLD + ")";
            tableModel.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getQuantity(), p.getSupplierId(), status});
        }

        if (lowStock.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All products are adequately stocked (> " + InventoryManager.LOW_STOCK_THRESHOLD + " units).", "Low-Stock Report", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, lowStock.size() + " product(s) require restocking.", "Low-Stock Alert", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handlePlaceOrder() {
        String prodId = prodIdField.getText().trim();
        String qtyStr = qtyField.getText().trim();
        String costStr = costField.getText().trim();

        if (prodId.isEmpty() || qtyStr.isEmpty() || costStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all missing fields (Product ID, Quantity, Total Cost).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int quantity = Integer.parseInt(qtyStr);
            double totalCost = Double.parseDouble(costStr);
            if (quantity <= 0 || totalCost < 0) {
                JOptionPane.showMessageDialog(this, "Order quantity must be greater than 0 and Total Cost cannot be negative.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            StockOrder order = new StockOrder(0, prodId, quantity, totalCost, LocalDate.now().toString());
            manager.placeOrder(order);
            prodIdField.setText("");
            qtyField.setText("");
            costField.setText("");

            syncPanels();
            JOptionPane.showMessageDialog(this, "Stock order placed & inventory updated successfully.");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Quantity must be an integer and Total Cost must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == InventoryManager.ERR_PARENT_MISSING) {
                JOptionPane.showMessageDialog(this, "Product ID '" + prodId + "' does not exist.\nPlease add this product in the Products & Inventory tab first.", "Invalid Product ID", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error placing order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleCancelOrder() {
        if (!showingOrders) {
            JOptionPane.showMessageDialog(this, "Click 'Restock Orders' to show the order list first, then select an order to cancel.", "Cancel Order", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order from the table to cancel.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        String productId = String.valueOf(tableModel.getValueAt(row, 1));
        String qty = String.valueOf(tableModel.getValueAt(row, 2));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel Order #" + orderId + " (" + qty + " unit(s) of " + productId + ")?\nThe stock added by this order will be removed from the product.",
                "Confirm Cancel Order", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean cancelled = manager.cancelOrder(orderId);
            syncPanels();
            if (cancelled) {
                JOptionPane.showMessageDialog(this, "Order cancelled and stock adjusted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Order #" + orderId + " no longer exists. Nothing was cancelled.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == StockReportService.ERR_INSUFFICIENT_STOCK) {
                JOptionPane.showMessageDialog(this, "Cannot cancel Order #" + orderId + " because " + productId + " no longer has enough stock to reverse it.", "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error cancelling order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void syncPanels() {
        if (mainFrame != null) {
            mainFrame.refreshAllPanels();
        } else {
            refreshTable();
        }
    }
}