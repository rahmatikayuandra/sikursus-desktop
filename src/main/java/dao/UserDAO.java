
package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.User;
import util.PasswordUtil;

public class UserDAO {

    // =========================================
    // MENGUBAH HASIL QUERY MENJADI OBJECT USER
    // =========================================

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id_user"),
            rs.getString("username"),
            rs.getString("nama_lengkap"),
            rs.getString("email"),
            rs.getString("no_hp"),
            rs.getString("foto_profil"),
            rs.getString("role"),
            rs.getBoolean("aktif")
        );
    }

    // =========================================
    // LOGIN / AUTHENTICATION
    // =========================================

    public User authenticate(String username, char[] password)
            throws SQLException {

        String sql = "SELECT * FROM users "
                   + "WHERE username=? AND aktif=1";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() &&
                    PasswordUtil.verify(
                        password,
                        rs.getString("password_hash")
                    )) {

                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    // =========================================
    // MENGAMBIL USER BERDASARKAN ID
    // =========================================

    public User findById(int id) throws SQLException {

        String sql = "SELECT * FROM users WHERE id_user=?";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    // =========================================
    // MENGUBAH PROFIL USER
    // =========================================

    public boolean updateProfile(
        int id,
        String namaLengkap,
        String email,
        String noHp,
        String fotoProfil
    ) throws SQLException {

        String sql = "UPDATE users SET "
                   + "nama_lengkap=?, "
                   + "email=?, "
                   + "no_hp=?, "
                   + "foto_profil=? "
                   + "WHERE id_user=?";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setString(1, namaLengkap);
            ps.setString(2, email);
            ps.setString(3, noHp);
            ps.setString(4, fotoProfil);
            ps.setInt(5, id);

            return ps.executeUpdate() > 0;
        }
    }

    // =========================================
    // MENGGANTI PASSWORD USER
    // =========================================

    public boolean changePassword(
        int id,
        char[] passwordLama,
        char[] passwordBaru
    ) throws SQLException {

        String sqlSelect =
            "SELECT password_hash FROM users WHERE id_user=?";

        String storedHash;

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sqlSelect)
        ) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return false;
                }

                storedHash = rs.getString("password_hash");
            }
        }

        // Periksa password lama.
        if (!PasswordUtil.verify(passwordLama, storedHash)) {
            return false;
        }

        // Tolak password baru yang sama dengan password lama.
        if (PasswordUtil.verify(passwordBaru, storedHash)) {
            return false;
        }

        // Buat hash password baru.
        String newHash = PasswordUtil.hash(passwordBaru);

        String sqlUpdate =
            "UPDATE users SET password_hash=? WHERE id_user=?";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sqlUpdate)
        ) {
            ps.setString(1, newHash);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        }
    }

    // =========================================
    // MENGAMBIL SELURUH USER
    // =========================================

    public List<User> findAll() throws SQLException {

        List<User> out = new ArrayList<>();

        String sql = "SELECT * FROM users ORDER BY username";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                out.add(mapUser(rs));
            }
        }

        return out;
    }

    // =========================================
    // MEMBUAT USER BARU
    // =========================================

    public void create(
        String username,
        char[] password,
        String role,
        boolean aktif
    ) throws SQLException {

        String sql =
            "INSERT INTO users(username,password_hash,role,aktif) "
          + "VALUES (?,?,?,?)";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setString(1, username.trim());
            ps.setString(2, PasswordUtil.hash(password));
            ps.setString(3, role);
            ps.setBoolean(4, aktif);

            ps.executeUpdate();
        }
    }

    // =========================================
    // MENGUBAH ROLE DAN STATUS USER
    // =========================================

    public boolean updateRoleStatus(
        int id,
        String role,
        boolean aktif
    ) throws SQLException {

        String sql =
            "UPDATE users SET role=?,aktif=? WHERE id_user=?";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setString(1, role);
            ps.setBoolean(2, aktif);
            ps.setInt(3, id);

            return ps.executeUpdate() > 0;
        }
    }

    // =========================================
    // RESET PASSWORD OLEH ADMIN
    // =========================================

    public boolean resetPassword(
        int id,
        char[] password
    ) throws SQLException {

        String sql =
            "UPDATE users SET password_hash=? WHERE id_user=?";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setString(1, PasswordUtil.hash(password));
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        }
    }

    // =========================================
    // MENGHAPUS USER
    // =========================================

    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM users WHERE id_user=?";

        try (
            Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)
        ) {
            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}
