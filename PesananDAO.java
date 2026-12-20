package src;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PesananDAO {
    public int tambahPesanan(Pesanan p) throws SQLException {
        String sql = "INSERT INTO pesanan (pemesan, menu, jumlah, subtotal, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.configDB()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, p.getPemesan());
                ps.setString(2, p.getMenu());
                ps.setInt(3, p.getJumlah());
                ps.setInt(4, p.getSubtotal());
                ps.setString(5, "Menunggu");
                ps.executeUpdate();

                int generatedId = -1;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                    }
                }
                conn.commit();
                return generatedId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    //pesanan dengan ResultSet
    public List<Pesanan> getAllPesanan() throws SQLException {
        String sql = "SELECT id, pemesan, menu, jumlah, subtotal, status FROM pesanan ORDER BY id DESC";
        List<Pesanan> list = new ArrayList<>();

        try (Connection conn = Koneksi.configDB();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Pesanan(
                        rs.getInt("id"),
                        rs.getString("pemesan"),
                        rs.getString("menu"),
                        rs.getInt("jumlah"),
                        rs.getInt("subtotal"),
                        rs.getString("status")
                ));
            }
        }
        return list;
    }

    // UPDATE pesanan berdasarkan id + transaction
    public int updatePesanan(Pesanan p) throws SQLException {
        String sql = "UPDATE pesanan SET pemesan = ?, menu = ?, jumlah = ?, subtotal = ? WHERE id = ?";
        try (Connection conn = Koneksi.configDB()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getPemesan());
                ps.setString(2, p.getMenu());
                ps.setInt(3, p.getJumlah());
                ps.setInt(4, p.getSubtotal());
                ps.setInt(5, p.getId());
                int affected = ps.executeUpdate();
                conn.commit();
                return affected;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // DELETE pesanan berdasarkan id + transaction
    public int hapusPesanan(int id) throws SQLException {
        String sql = "DELETE FROM pesanan WHERE id = ?";
        try (Connection conn = Koneksi.configDB()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int affected = ps.executeUpdate();
                conn.commit();
                return affected;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // KONFIRMASI semua pesanan status Menunggu ke Selesai dalam 1 transaksi
    public int konfirmasiSemuaPesanan() throws SQLException {
        String sql = "UPDATE pesanan SET status = 'Selesai' WHERE status = 'Menunggu'";
        try (Connection conn = Koneksi.configDB()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int affected = ps.executeUpdate();
                conn.commit();
                return affected;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}