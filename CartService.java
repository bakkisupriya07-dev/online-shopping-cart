import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CartService {

    // Adds a product to the user's cart. If product already exists, it updates quantity.
    public void addToCart(int userId, int productId, int quantity) {
        String checkSql = "SELECT id, quantity FROM cart WHERE user_id = ? AND product_id = ?";
        String insertSql = "INSERT INTO cart(user_id, product_id, quantity) VALUES (?, ?, ?)";
        String updateSql = "UPDATE cart SET quantity = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, userId);
            checkPs.setInt(2, productId);

            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    int cartId = rs.getInt("id");
                    int oldQty = rs.getInt("quantity");
                    int newQty = oldQty + quantity;

                    try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                        updatePs.setInt(1, newQty);
                        updatePs.setInt(2, cartId);
                        updatePs.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                        insertPs.setInt(1, userId);
                        insertPs.setInt(2, productId);
                        insertPs.setInt(3, quantity);
                        insertPs.executeUpdate();
                    }
                }
            }

            System.out.println("Product added to cart.");
        } catch (SQLException e) {
            System.out.println("Could not add to cart: " + e.getMessage());
        }
    }

    // Displays all cart items for a user.
    public void viewCart(int userId) {
        String sql = "SELECT p.name, p.price, c.quantity, (p.price * c.quantity) AS total " +
                     "FROM cart c JOIN products p ON c.product_id = p.id WHERE c.user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- Your Cart ---");
                System.out.println("Product\tPrice\tQty\tTotal");

                boolean empty = true;
                while (rs.next()) {
                    empty = false;
                    System.out.println(
                        rs.getString("name") + "\t" +
                        rs.getDouble("price") + "\t" +
                        rs.getInt("quantity") + "\t" +
                        rs.getDouble("total")
                    );
                }

                if (empty) {
                    System.out.println("Cart is empty.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Could not fetch cart: " + e.getMessage());
        }
    }

    // Calculates and returns total bill for a user.
    public double calculateBill(int userId) {
        String sql = "SELECT SUM(p.price * c.quantity) AS grand_total " +
                     "FROM cart c JOIN products p ON c.product_id = p.id WHERE c.user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("grand_total");
                }
            }
        } catch (SQLException e) {
            System.out.println("Bill calculation failed: " + e.getMessage());
        }

        return 0.0;
    }
}
