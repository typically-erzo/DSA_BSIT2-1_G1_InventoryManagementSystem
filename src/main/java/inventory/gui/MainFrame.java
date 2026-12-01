package inventory.gui;

import inventory.service.InventoryManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

public class MainFrame extends JFrame implements ActionListener {
    private JTabbedPane tabbedPane;
    private ProductPanel productPanel;
    private SupplierPanel supplierPanel;
    private OrderReportPanel orderReportPanel;
    private InventoryManager manager;

    public MainFrame() {
        manager = new InventoryManager();
        try {
            manager.loadFromDatabase();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error initializing data: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("Inventory Management System - Dashboard");
        setSize(980, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null); // Pure absolute layout
        getContentPane().setBackground(new Color(226, 232, 240));

        JPanel topBanner = new JPanel();
        topBanner.setLayout(null);
        topBanner.setBounds(0, 0, 980, 48);
        topBanner.setBackground(new Color(30, 58, 138));
        add(topBanner);

        JLabel appTitle = new JLabel("INVENTORY MANAGEMENT SYSTEM");
        appTitle.setBounds(20, 10, 450, 28);
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        appTitle.setForeground(Color.WHITE);
        topBanner.add(appTitle);

        JLabel adminBadge = new JLabel("Admin Session");
        adminBadge.setBounds(860, 12, 100, 24);
        adminBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminBadge.setForeground(new Color(191, 219, 254));
        topBanner.add(adminBadge);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(10, 56, 950, 650);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(new Color(30, 41, 55));

        productPanel = new ProductPanel(manager);
        supplierPanel = new SupplierPanel(this, manager);
        orderReportPanel = new OrderReportPanel(this, manager);

        tabbedPane.addTab("  Products & Inventory  ", productPanel);
        tabbedPane.addTab("  Suppliers Directory  ", supplierPanel);
        tabbedPane.addTab("  Stock Orders & Reports  ", orderReportPanel);

        add(tabbedPane);
    }

    public void refreshAllPanels() {
        productPanel.refreshTable();
        supplierPanel.refreshTable();
        orderReportPanel.refreshTable();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
    }
}