package com.mailserver.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mailserver.database.DatabaseConnection;

/** Database mutations initiated from the server administration window. */
final class AdminDataService {
    private AdminDataService() {}

    static boolean deleteEmail(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!emailExists(conn, id)) {
                    conn.rollback();
                    return false;
                }
                execute(conn, "DELETE FROM starred_emails WHERE email_id = ?", id);
                execute(conn, "DELETE FROM attachments WHERE email_id = ?", id);
                int removed = execute(conn, "DELETE FROM emails WHERE id = ?", id);
                conn.commit();
                return removed == 1;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    static boolean deleteAccount(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String username;
                String email;
                String avatarPath;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT username, email, avatar_path FROM users WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { conn.rollback(); return false; }
                        username = rs.getString(1);
                        email = rs.getString(2);
                        avatarPath = rs.getString(3);
                    }
                }
                // Keep mail delivered to other accounts, including mail this user sent.
                execute(conn, "DELETE FROM starred_emails WHERE username = ?", username);
                execute(conn, "DELETE FROM starred_emails WHERE username = ?", email);
                execute(conn, "DELETE s FROM starred_emails s JOIN emails e ON s.email_id = e.id WHERE e.receiver = ?", email);
                execute(conn, "DELETE a FROM attachments a JOIN emails e ON a.email_id = e.id WHERE e.receiver = ?", email);
                execute(conn, "DELETE FROM emails WHERE receiver = ?", email);
                int removed = execute(conn, "DELETE FROM users WHERE id = ?", id);
                conn.commit();
                if (removed == 1) AvatarStorage.delete(avatarPath);
                return removed == 1;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private static boolean emailExists(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM emails WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static int execute(Connection conn, String sql, Object value) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (value instanceof Integer number) ps.setInt(1, number);
            else ps.setString(1, (String) value);
            return ps.executeUpdate();
        }
    }
}
