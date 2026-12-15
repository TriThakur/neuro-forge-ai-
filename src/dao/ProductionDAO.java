package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class ProductionDAO {

    public static String generateNextProductionNumber() {
        String today = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "MSI-" + today + "-";

        String sql = "SELECT bill_number FROM production_queue WHERE bill_number LIKE ? ORDER BY bill_number DESC LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, prefix + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String last = rs.getString("bill_number");
                    int seq = Integer.parseInt(last.substring(last.lastIndexOf('-') + 1));
                    return prefix + String.format("%04d", seq + 1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return prefix + "0001";
    }

    public static boolean insertProduction(
            String partyName,
            String billNumber,
            java.sql.Date dispatchDueDate,
            String brand,
            String thickness,
            String colour,
            double runningFeet,
            double weight,
            double rate,
            java.util.List<String> sizes,
            java.util.List<Integer> piecesList,
            java.util.List<Double> feetList,
            java.util.List<Double> weightList) {

        String sqlHeader = "INSERT INTO production_queue (party_name, bill_number, production_date, dispatch_due_date, brand, thickness, colour, running_feet, weight, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'STARTED')";
        Connection conn = null;
        PreparedStatement pstHeader = null;
        boolean success = false;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            pstHeader = conn.prepareStatement(sqlHeader, PreparedStatement.RETURN_GENERATED_KEYS);
            pstHeader.setString(1, partyName);
            pstHeader.setString(2, billNumber);
            pstHeader.setDate(3, java.sql.Date.valueOf(java.time.LocalDate.now()));
            pstHeader.setDate(4, dispatchDueDate);
            pstHeader.setString(5, brand);
            pstHeader.setString(6, thickness);
            pstHeader.setString(7, colour);
            pstHeader.setDouble(8, runningFeet);
            if (weight <= 0) {
                throw new SQLException("Calculated weight is 0. Check ProductionForm weight calculation before calling ProductionDAO.");
            }
            pstHeader.setDouble(9, weight);
            System.out.println("Saving Production -> Feet: " + runningFeet + " Weight: " + weight);
            int affectedRows = pstHeader.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserting production failed, no rows affected.");
            }
            long generatedId = -1;
            try (ResultSet generatedKeys = pstHeader.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    generatedId = generatedKeys.getLong(1);
                } else {
                    throw new SQLException("Inserting production failed, no ID obtained.");
                }
            }
            String sqlItems = "INSERT INTO production_queue_items(queue_id,size,pieces,running_feet,approx_weight) VALUES(?,?,?,?,?)";
            PreparedStatement pstItems = conn.prepareStatement(sqlItems);

            for (int i = 0; i < sizes.size(); i++) {
                pstItems.setLong(1, generatedId);
                pstItems.setString(2, sizes.get(i));
                pstItems.setInt(3, piecesList.get(i));
                pstItems.setDouble(4, feetList.get(i));
                pstItems.setDouble(5, weightList.get(i));
                pstItems.addBatch();
            }

            pstItems.executeBatch();
            pstItems.close();
            // Insert into production_history so dashboard statistics update immediately
            String sqlHistory = "INSERT INTO production_history (party_name, bill_number, production_date, dispatch_due_date, brand, thickness, colour, running_feet, weight, rate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstHistory = conn.prepareStatement(sqlHistory);
            pstHistory.setString(1, partyName);
            pstHistory.setString(2, billNumber);
            pstHistory.setDate(3, java.sql.Date.valueOf(java.time.LocalDate.now()));
            pstHistory.setDate(4, dispatchDueDate);
            pstHistory.setString(5, brand);
            pstHistory.setString(6, thickness);
            pstHistory.setString(7, colour);
            pstHistory.setDouble(8, runningFeet);
            pstHistory.setDouble(9, weight);
            pstHistory.setDouble(10, rate);
            System.out.println("Saving History -> Feet: " + runningFeet + " Weight: " + weight);
            int historyRows = pstHistory.executeUpdate();
            System.out.println("Production History rows inserted: " + historyRows);
            if (historyRows == 0) {
                throw new SQLException("Failed to insert into production_history");
            }
            System.out.println("Production saved to production_history successfully.");
            pstHistory.close();
            // Queue header and queue item details saved successfully. They will be moved to production_history and production_items when production is marked COMPLETED.
            conn.commit();
            success = true;
        } catch (SQLException e) {
            System.err.println("ProductionDAO insert failed:");
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            success = false;
        } finally {
            if (pstHeader != null) {
                try {
                    pstHeader.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return success;
    }
    public static ResultSet getAllProduction(Connection conn) throws SQLException {
        String sql = "SELECT id, party_name, brand, thickness, colour, running_feet, weight, production_date FROM production_history ORDER BY production_date DESC";
        PreparedStatement pst = conn.prepareStatement(sql);
        return pst.executeQuery();
    }
}
