package dao;

import config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public List<Object[]> getAllCustomers() {
        List<Object[]> customers = new ArrayList<>();

        String sql = "SELECT customer_name, gst_no, phone, customer_type, created_at FROM customers ORDER BY customer_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                customers.add(new Object[]{
                        rs.getString("customer_name"),
                        rs.getString("gst_no"),
                        rs.getString("phone"),
                        rs.getString("customer_type"),
                        rs.getTimestamp("created_at")
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return customers;
    }

    public double getTotalRevenue() {
        return 0;
    }

    public int getCustomerCount() {
        String sql = "SELECT COUNT(*) FROM customers";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return 0;
    }

    public boolean insertCustomer(String name, String gst, String phone, String email,
                                  String address, String city, String state,
                                  String pincode, String type) {

        String sql = "INSERT INTO customers(customer_name,gst_no,phone,email,address,city,state,pincode,customer_type) VALUES(?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, gst);
            ps.setString(3, phone);
            ps.setString(4, email);
            ps.setString(5, address);
            ps.setString(6, city);
            ps.setString(7, state);
            ps.setString(8, pincode);
            ps.setString(9, type);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
