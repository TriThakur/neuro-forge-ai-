package dao;

import config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductionQueueDAO {

    public static ResultSet getQueueById(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM production_queue WHERE id=?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, id);
        return pstmt.executeQuery();
    }

    public static ResultSet getQueue(Connection conn, String status) throws SQLException {
        if (status == null || status.isEmpty() || "All".equals(status)) {
            String sql = "SELECT * FROM production_queue ORDER BY created_at DESC";
            Statement stmt = conn.createStatement();
            return stmt.executeQuery(sql);
        } else {
            String sql = "SELECT * FROM production_queue WHERE status=? ORDER BY created_at DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            return pstmt.executeQuery();
        }
    }

    public static ResultSet getQueueSizes(Connection conn, int queueId) throws SQLException {
        String sql = "SELECT size, pieces, running_feet AS feet, approx_weight AS weight FROM production_queue_items WHERE queue_id=? ORDER BY id";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, queueId);
        return pstmt.executeQuery();
    }

    public static boolean updateStatus(int id, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            String sql = "UPDATE production_queue " +
                         "SET status=?, " +
                         "completed_at = CASE WHEN ?='COMPLETED' THEN CURRENT_TIMESTAMP ELSE completed_at END " +
                         "WHERE id=? AND status<>?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setString(2, status);
            pstmt.setInt(3, id);
            pstmt.setString(4, status);
            int rows = pstmt.executeUpdate();

            if (rows > 0 && "COMPLETED".equals(status)) {
                // Production completed.
                // Do not insert into production_history.
                // Do not delete from production_queue.
                // This record will now be available for Dispatch using status='COMPLETED'.
            }

            System.out.println("Production Queue Updated -> ID=" + id + ", Status=" + status);

            conn.commit();
            return rows > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (pstmt != null) {
                try { pstmt.close(); } catch (SQLException ignore) {}
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignore) {}
                try { conn.close(); } catch (SQLException ignore) {}
            }
        }
    }

    public static List<Integer> getCompletedQueueIds() {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM production_queue WHERE status='COMPLETED' ORDER BY completed_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ids;
    }
}
