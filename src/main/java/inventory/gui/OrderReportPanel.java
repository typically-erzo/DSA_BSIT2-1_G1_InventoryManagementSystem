package inventory.gui;

import inventory.ds.InventoryLinkedList;
import inventory.model.Product;
import inventory.model.StockOrder;
import inventory.service.InventoryService;
import inventory.service.StockReportService;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrderReportPanel extends JPanel implements ActionListener {
    private static final int LOW_STOCK_THRESHOLD = 10;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField prodIdField, qtyField, costField;
    private JButton orderButton, refreshButton, lowStockButton, cancelButton;
    private StockReportService reportService;
    private InventoryService inventoryService;
    private MainFrame mainFrame;
    private boolean showingOrders = true; // false while the low-stock report is displayed

    public OrderReportPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        reportService = new StockReportService();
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

        tableModel = new DefaultTableModel(new String[]{"Order ID", "Product ID", "Quantity", "Total Cost ($)", "Order Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(25, 20, 895, 290);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane);

        JLabel lblProdId = new JLabel("Product ID:");
        lblProdId.setBounds(25, 340, 100, 28);
        lblProdId.setFont(labelFont);
        lblProdId.setForeground(new Color(31, 41, 55));
        add(lblProdId);

        prodIdField = new JTextField();
        prodIdField.setBounds(135, 340, 285, 28);
        styleTextField(prodIdField, fieldFont, fieldBorder);
        add(prodIdField);

        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setBounds(485, 340, 100, 28);
        lblQty.setFont(labelFont);
        lblQty.setForeground(new Color(31, 41, 55));
        add(lblQty);

        qtyField = new JTextField();
        qtyField.setBounds(595, 340, 285, 28);
        styleTextField(qtyField, fieldFont, fieldBorder);
        add(qtyField);

        JLabel lblCost = new JLabel("Total Cost ($):");
        lblCost.setBounds(25, 385, 100, 28);
        lblCost.setFont(labelFont);
        lblCost.setForeground(new Color(31, 41, 55));
        add(lblCost);

        costField = new JTextField();
        costField.setBounds(135, 385, 285, 28);
        styleTextField(costField, fieldFont, fieldBorder);
        add(costField);

        orderButton = new JButton("Place Stock Order");
        orderButton.setBounds(25, 445, 180, 36);
        styleButton(orderButton, new Color(16, 185, 129), btnFont);
        orderButton.addActionListener(this);
        add(orderButton);

        refreshButton = new JButton("Restock Orders");
        refreshButton.setBounds(220, 445, 165, 36);
        styleButton(refreshButton, new Color(37, 99, 235), btnFont);
        refreshButton.addActionListener(this);
        add(refreshButton);

        lowStockButton = new JButton("Low-Stock Report");
        lowStockButton.setBounds(400, 445, 175, 36);
        styleButton(lowStockButton, new Color(217, 119, 6), btnFont);
        lowStockButton.addActionListener(this);
        add(lowStockButton);

        cancelButton = new JButton("Cancel Order");
        cancelButton.setBounds(590, 445, 165, 36);
        styleButton(cancelButton, new Color(220, 38, 38), btnFont);
        cancelButton.addActionListener(this);
        add(cancelButton);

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
        showingOrders = true;
        tableModel.setColumnIdentifiers(new String[]{"Order ID", "Product ID", "Quantity", "Total Cost ($)", "Order Date"});
        tableModel.setRowCount(0);
        try {
            List<StockOrder> orders = reportService.getAllOrders();
            for (StockOrder o : orders) {
                tableModel.addRow(new Object[]{o.getOrderId(), o.getProductId(), o.getQuantity(), o.getTotalCost(), o.getOrderDate()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showLowStockReport() {
        showingOrders = false;
        tableModel.setColumnIdentifiers(new String[]{"Product ID", "Product Name", "Category", "Current Stock", "Supplier ID", "Status"});
        tableModel.setRowCount(0);
        try {
            List<Product> products = inventoryService.getAllProducts();
            InventoryLinkedList list = new InventoryLinkedList();
            for (Product p : products) {
                list.add(p);
            }

            int count = 0;
            for (Product p : list.toList()) {
                if (p.getQuantity() <= LOW_STOCK_THRESHOLD) {
                    String status = (p.getQuantity() == 0) ? "OUT OF STOCK" : "LOW STOCK (<= " + LOW_STOCK_THRESHOLD + ")";
                    tableModel.addRow(new Object[]{
                            p.getId(), p.getName(), p.getCategory(), p.getQuantity(), p.getSupplierId(), status
                    });
                    count++;
                }
            }

            if (count == 0) {
                JOptionPane.showMessageDialog(this, "All products are adequately stocked (> " + LOW_STOCK_THRESHOLD + " units).", "Low-Stock Report", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, count + " product(s) require restocking.", "Low-Stock Alert", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error generating low-stock report: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == orderButton) {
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

                StockOrder order = new StockOrder(
                        0,
                        prodId,
                        quantity,
                        totalCost,
                        LocalDate.now().toString()
                );
                reportService.placeOrder(order);
                prodIdField.setText("");
                qtyField.setText("");
                costField.setText("");

                if (mainFrame != null) {
                    mainFrame.refreshDependentPanel();
                } else {
                    refreshTable();
                }

                JOptionPane.showMessageDialog(this, "Stock order placed & inventory updated successfully.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Quantity must be an integer and Total Cost must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1452) {
                    JOptionPane.showMessageDialog(this,
                            "Product ID '" + prodId + "' does not exist.\nPlease add this product in the Products & Inventory tab first.",
                            "Invalid Product ID",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error placing order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (e.getSource() == refreshButton) {
            refreshTable();
        } else if (e.getSource() == lowStockButton) {
            showLowStockReport();
        } else if (e.getSource() == cancelButton) {
            if (!showingOrders) {
                JOptionPane.showMessageDialog(this,
                        "Click 'Restock Orders' to show the order list first, then select an order to cancel.",
                        "Cancel Order",
                        JOptionPane.WARNING_MESSAGE);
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
                    "Cancel Order #" + orderId + " (" + qty + " unit(s) of " + productId + ")?\n"
                            + "The stock added by this order will be removed from the product.",
                    "Confirm Cancel Order",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            try {
                boolean cancelled = reportService.cancelOrder(orderId);
                if (mainFrame != null) {
                    mainFrame.refreshDependentPanel();
                } else {
                    refreshTable();
                }
                if (cancelled) {
                    JOptionPane.showMessageDialog(this, "Order cancelled and stock adjusted successfully.");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Order #" + orderId + " no longer exists. Nothing was cancelled.",
                            "Not Found",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                if (ex.getErrorCode() == StockReportService.ERR_INSUFFICIENT_STOCK) {
                    JOptionPane.showMessageDialog(this,
                            "Cannot cancel Order #" + orderId + " because " + productId
                                    + " no longer has enough stock to reverse it.",
                            "Insufficient Stock",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error cancelling order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}