package inventory.service;

import inventory.database.DBConnection;
import inventory.model.StockOrder;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockReportService {

    // Custom code used when cancelling an order would make stock negative
    public static final int ERR_INSUFFICIENT_STOCK = 9001;

    public List<StockOrder> getAllOrders() throws SQLException {
        List<StockOrder> orders = new ArrayList<>();
        String query = "SELECT * FROM stock_orders";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                orders.add(new StockOrder(
                        rs.getInt("order_id"),
                        rs.getString("product_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("total_cost"),
                        rs.getString("order_date")
                ));
            }
        }
        return orders;
    }

    /**
     * Inserts the order and increases the product's stock in ONE transaction.
     * If either step fails, both are rolled back.
     */
    public void placeOrder(StockOrder order) throws SQLException {
        String insertOrder = "INSERT INTO stock_orders (product_id, quantity, total_cost, order_date) VALUES (?, ?, ?, ?)";
        String updateStock = "UPDATE products SET quantity = quantity + ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement insert = conn.prepareStatement(insertOrder);
                 PreparedStatement update = conn.prepareStatement(updateStock)) {

                insert.setString(1, order.getProductId());
                insert.setInt(2, order.getQuantity());
                insert.setDouble(3, order.getTotalCost());
                insert.setString(4, order.getOrderDate());
                insert.executeUpdate();

                update.setInt(1, order.getQuantity());
                update.setString(2, order.getProductId());
                if (update.executeUpdate() == 0) {
                    // 1452 = same code the GUI already treats as "Product ID does not exist"
                    throw new SQLException("Product not found: " + order.getProductId(), "23000", 1452);
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Cancels an order: removes the quantity it added from the product's stock,
     * then deletes the order. Both steps happen in ONE transaction.
     *
     * @return true if the order was cancelled, false if no order has that ID.
     * @throws SQLException with error code ERR_INSUFFICIENT_STOCK if the product
     *         no longer has enough stock to reverse the order.
     */
    public boolean cancelOrder(int orderId) throws SQLException {
        String selectOrder = "SELECT product_id, quantity FROM stock_orders WHERE order_id = ?";
        String deductStock = "UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        String deleteOrder = "DELETE FROM stock_orders WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement select = conn.prepareStatement(selectOrder);
                 PreparedStatement deduct = conn.prepareStatement(deductStock);
                 PreparedStatement delete = conn.prepareStatement(deleteOrder)) {

                String productId;
                int quantity;
                select.setInt(1, orderId);
                try (ResultSet rs = select.executeQuery()) {
                    if (!rs.next()) {
                        return false; // order does not exist
                    }
                    productId = rs.getString("product_id");
                    quantity = rs.getInt("quantity");
                }

                deduct.setInt(1, quantity);
                deduct.setString(2, productId);
                deduct.setInt(3, quantity);
                if (deduct.executeUpdate() == 0) {
                    throw new SQLException("Not enough stock to cancel this order.", "45000", ERR_INSUFFICIENT_STOCK);
                }

                delete.setInt(1, orderId);
                delete.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}