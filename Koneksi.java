package src;
import java.sql.*;

public class Koneksi {
    public static Connection configDB() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/db_juicebar";
        String user = "root";
        String pass = "";
        return DriverManager.getConnection(url, user, pass);
    }
    public static void main(String[] args) {
        try (Connection conn = configDB()) {
            System.out.println("Connected to MySQL!");

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT DATABASE()");
            if (rs.next()) {
                System.out.println("Current DB: " + rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}