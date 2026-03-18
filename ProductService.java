import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductService {

    public void viewAllProducts() {

        String sql = "SELECT * FROM products";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- Available Products ---");

            while(rs.next()) {

                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock");

                System.out.println(id + "  " + name + "  " + price + "  " + stock);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewProducts() {
        viewAllProducts();
    }

    public boolean isInStock(int productId,int quantity){

        String sql="SELECT stock FROM products WHERE id=?";

        try(Connection conn=DBConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setInt(1,productId);

            ResultSet rs=ps.executeQuery();

            if(rs.next()){
                int stock=rs.getInt("stock");
                return stock>=quantity;
            }

        }catch(SQLException e){
            System.out.println(e.getMessage());
        }

        return false;
    }

    public void reduceStock(int productId,int quantity){

        String sql="UPDATE products SET stock=stock-? WHERE id=?";

        try(Connection conn=DBConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql)){

            ps.setInt(1,quantity);
            ps.setInt(2,productId);

            ps.executeUpdate();

        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }
}