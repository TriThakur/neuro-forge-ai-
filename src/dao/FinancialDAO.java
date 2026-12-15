package dao;

import config.DatabaseConnection;
import java.sql.*;

public class FinancialDAO {

   public double getTotalSales() {
    String sql = "SELECT IFNULL(SUM(weight * rate),0) FROM dispatch_history";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getDouble(1);
    } catch (SQLException ex) {
        ex.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(null,
            "getTotalSales() failed:\n" + ex.getMessage(),
            "DB Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
    return 0;
}

    public double getTotalPurchase() {
        String sql = "SELECT IFNULL(SUM(CASE WHEN total_amount > 0 THEN total_amount ELSE weight * rate END),0) FROM stock";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public double getProfit() {
        return getTotalSales() - getTotalPurchase();
    }

    public double getTodaySales() {
        String sql = "SELECT IFNULL(SUM(weight * rate),0) FROM dispatch_history WHERE DATE(dispatch_date)=CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public double getTodayPurchase() {
        String sql = "SELECT IFNULL(SUM(CASE WHEN total_amount > 0 THEN total_amount ELSE weight * rate END),0) FROM stock WHERE DATE(date)=CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public int getDispatchCountToday() {
        String sql = "SELECT COUNT(*) FROM dispatch_history WHERE DATE(dispatch_date)=CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public int getProductionCountToday() {
        String sql = "SELECT COUNT(*) FROM production_history WHERE DATE(production_date)=CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }
}
