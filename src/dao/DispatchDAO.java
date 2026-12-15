package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DispatchDAO {

    public static boolean dispatchProduction(int productionId, String vehicleNumber) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String checkSql = "SELECT COUNT(*) FROM dispatch_history WHERE production_id = ?";
            PreparedStatement check = conn.prepareStatement(checkSql);
            check.setInt(1, productionId);
            ResultSet checkRs = check.executeQuery();
            checkRs.next();
            if (checkRs.getInt(1) > 0) {
                conn.rollback();
                return false;
            }

            String fetchSql = "SELECT * FROM production_history WHERE id = ?";

            String insertSql = "INSERT INTO dispatch_history (production_id, party_name, brand, thickness, colour, running_feet, weight, vehicle_number, rate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement fetch = conn.prepareStatement(fetchSql);
            fetch.setInt(1, productionId);
            ResultSet rs = fetch.executeQuery();

            if (!rs.next()) {
                return false;
            }

            PreparedStatement insert = conn.prepareStatement(insertSql);
            insert.setInt(1, productionId);
            insert.setString(2, rs.getString("party_name"));
            insert.setString(3, rs.getString("brand"));
            insert.setString(4, rs.getString("thickness"));
            insert.setString(5, rs.getString("colour"));
            insert.setDouble(6, rs.getDouble("running_feet"));
            insert.setDouble(7, rs.getDouble("weight"));
            insert.setString(8, vehicleNumber);
            insert.setDouble(9, rs.getDouble("rate"));

            int rows = insert.executeUpdate();
            conn.commit();
            return rows > 0;

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
