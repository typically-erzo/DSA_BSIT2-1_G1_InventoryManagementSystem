package inventory.service;

import inventory.ds.InventoryLinkedList;
import inventory.ds.ProductBST;
import inventory.ds.SupplierHashTable;
import inventory.model.Product;
import inventory.model.StockOrder;
import inventory.model.Supplier;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages products and suppliers. It keeps the linked list, BST, and hash table
 * in memory and updates them together with the database, so the GUI never has to
 * rebuild a data structure for each search.
 */
public class InventoryManager {
    public static final int LOW_STOCK_THRESHOLD = 10;

    // MySQL error codes the GUI reacts to
    public static final int ERR_DUPLICATE_KEY = 1062;
    public static final int ERR_PARENT_MISSING = 1452;
    public static final int ERR_STILL_REFERENCED = 1451;
    public static final int ERR_INSUFFICIENT_STOCK = StockReportService.ERR_INSUFFICIENT_STOCK;

    private InventoryLinkedList productList;
    private ProductBST productBST;
    private SupplierHashTable supplierTable;

    private InventoryService inventoryService;
    private SupplierRegistryService supplierService;
    private StockReportService reportService;

    public InventoryManager() {
        inventoryService = new InventoryService();
        supplierService = new SupplierRegistryService();
        reportService = new StockReportService();
        productList = new InventoryLinkedList();
        productBST = new ProductBST();
        supplierTable = new SupplierHashTable();
    }

    // ---------- Loading ----------

    // Called once at startup: database -> linked list, BST, and hash table
    public void loadFromDatabase() throws SQLException {
        reloadProducts();
        supplierTable = new SupplierHashTable();
        for (Supplier s : supplierService.getAllSuppliers()) {
            supplierTable.put(s);
        }
    }

    private void reloadProducts() throws SQLException {
        productList = new InventoryLinkedList();
        for (Product p : inventoryService.getAllProducts()) {
            productList.add(p);
        }
        rebuildBST();
    }

    // The BST is ordered by price, so it is rebuilt (in memory only) whenever a product changes
    private void rebuildBST() {
        productBST = new ProductBST();
        for (Product p : productList.toList()) {
            productBST.insert(p);
        }
    }

    // ---------- Products ----------

    public List<Product> getAllProducts() {
        return productList.toList();
    }

    public List<Product> getProductsSortedByPrice() {
        return productBST.inOrderTraversal();
    }

    public List<Product> searchProducts(String query) {
        List<Product> results = new ArrayList<>();

        try {
            double targetPrice = Double.parseDouble(query);
            List<Product> priceMatches = productBST.searchAllByPrice(targetPrice);
            if (!priceMatches.isEmpty()) {
                return priceMatches;
            }
        } catch (NumberFormatException ignored) {
            // not a number, so search by category/ID/name instead
        }

        List<Product> categoryMatches = productBST.searchByCategory(query);
        if (!categoryMatches.isEmpty()) {
            return categoryMatches;
        }

        String lowerQuery = query.toLowerCase();
        for (Product p : productList.toList()) {
            if (p.getId().toLowerCase().contains(lowerQuery)
                    || p.getName().toLowerCase().contains(lowerQuery)) {
                results.add(p);
            }
        }
        return results;
    }

    public List<Product> getLowStockProducts(int threshold) {
        List<Product> lowStock = new ArrayList<>();
        for (Product p : productList.toList()) {
            if (p.getQuantity() <= threshold) {
                lowStock.add(p);
            }
        }
        return lowStock;
    }

    public void addProduct(Product p) throws SQLException {
        inventoryService.addProduct(p);   // database first; if it fails, memory is untouched
        productList.add(p);
        rebuildBST();
    }

    public boolean updateProduct(Product p) throws SQLException {
        boolean updated = inventoryService.updateProduct(p);
        if (updated) {
            Product existing = productList.find(p.getId());
            if (existing != null) {
                existing.setName(p.getName());
                existing.setCategory(p.getCategory());
                existing.setQuantity(p.getQuantity());
                existing.setSupplierId(p.getSupplierId());
                existing.setPrice(p.getPrice());
            } else {
                productList.add(p);
            }
        } else {
            productList.remove(p.getId());
        }
        rebuildBST();
        return updated;
    }

    public boolean deleteProduct(String id) throws SQLException {
        boolean deleted = inventoryService.deleteProduct(id);
        productList.remove(id);
        rebuildBST();
        return deleted;
    }

    // ---------- Suppliers ----------

    public List<Supplier> getAllSuppliers() {
        return supplierTable.getAllSuppliers();
    }

    // Quick hash lookup of a supplier's details
    public Supplier getSupplier(String id) {
        return supplierTable.get(id);
    }

    public List<Supplier> searchSuppliers(String query) {
        List<Supplier> results = new ArrayList<>();

        Supplier exactMatch = supplierTable.get(query);
        if (exactMatch != null) {
            results.add(exactMatch);
            return results;
        }

        String lowerQuery = query.toLowerCase();
        for (Supplier s : supplierTable.getAllSuppliers()) {
            if (s.getId().toLowerCase().contains(lowerQuery)
                    || s.getName().toLowerCase().contains(lowerQuery)) {
                results.add(s);
            }
        }
        return results;
    }

    public void addSupplier(Supplier s) throws SQLException {
        supplierService.addSupplier(s);
        supplierTable.put(s);
    }

    public boolean updateSupplier(Supplier s) throws SQLException {
        boolean updated = supplierService.updateSupplier(s);
        if (updated) {
            supplierTable.put(s);
        } else {
            supplierTable.remove(s.getId());
        }
        return updated;
    }

    public boolean deleteSupplier(String id) throws SQLException {
        boolean deleted = supplierService.deleteSupplier(id);
        supplierTable.remove(id);
        return deleted;
    }

    // ---------- Stock orders ----------

    public List<StockOrder> getAllOrders() throws SQLException {
        return reportService.getAllOrders();
    }

    public void placeOrder(StockOrder order) throws SQLException {
        reportService.placeOrder(order);
        reloadProducts();   // stock quantities changed
    }

    public boolean cancelOrder(int orderId) throws SQLException {
        boolean cancelled = reportService.cancelOrder(orderId);
        if (cancelled) {
            reloadProducts();   // stock quantities changed
        }
        return cancelled;
    }
}