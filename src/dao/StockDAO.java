package dao;

import config.DatabaseConnection;
import model.Stock;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class StockDAO {

    public static void insertStock(Stock stock) {
        String sql = "INSERT INTO stock(date, party_name, brand, thickness, colour, weight, original_weight, balance_weight, coil_status, meter, coil_average, rate, total_amount, bill_number, vehicle_number, coil_no) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, stock.getDate());
            ps.setString(2, stock.getPartyName());
            ps.setString(3, stock.getBrand());
            ps.setString(4, stock.getThickness());
            ps.setString(5, stock.getColour());
            ps.setDouble(6, stock.getWeight());
            ps.setDouble(7, stock.getOriginalWeight());
            ps.setDouble(8, stock.getBalanceWeight());
            ps.setString(9, stock.getCoilStatus());
            ps.setDouble(10, stock.getMeter());
            ps.setDouble(11, stock.getCoilAverage());
            ps.setDouble(12, stock.getRate());
            ps.setDouble(13, stock.getTotalAmount());
            ps.setString(14, stock.getBillNumber());
            ps.setString(15, stock.getVehicleNumber());
            ps.setString(16, stock.getCoilNo());
            System.out.println("Saving Stock -> Weight=" + stock.getWeight()
                    + ", Rate=" + stock.getRate()
                    + ", Total=" + stock.getTotalAmount());
            ps.executeUpdate();
            PreparedStatement verify = con.prepareStatement("SELECT weight, rate, total_amount FROM stock ORDER BY id DESC LIMIT 1");
            ResultSet verifyRs = verify.executeQuery();
            if (verifyRs.next()) {
                System.out.println("DB Saved -> Weight=" + verifyRs.getDouble("weight")
                        + ", Rate=" + verifyRs.getDouble("rate")
                        + ", Total=" + verifyRs.getDouble("total_amount"));
            }
            verifyRs.close();
            verify.close();
            System.out.println("Stock Saved Successfully!");
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void viewStock() {
        String sql = "SELECT * FROM stock";
        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n================ CURRENT STOCK ================");
            while (rs.next()) {
                System.out.println(
                    rs.getInt("id") + " | " +
                    rs.getString("party_name") + " | " +
                    rs.getString("brand") + " | " +
                    rs.getString("thickness") + " | " +
                    rs.getString("colour") + " | " +
                    rs.getString("date") + " | " +
                    rs.getString("bill_number") + " | " +
                    rs.getString("vehicle_number") + " | " +
                    rs.getString("coil_no") + " | " +
                    rs.getDouble("meter") + " | " +
                    rs.getDouble("coil_average") + " | " +
                    rs.getDouble("rate") + " | " +
                    rs.getDouble("total_amount") + " | " +
                    rs.getDouble("weight") + " Kg"
                );
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean dispatchStock(String partyName,
                                        String brand,
                                        String thickness,
                                        String colour,
                                        double dispatchWeight) {

        try {

            Connection con = DatabaseConnection.getConnection();

            String checkSql = "SELECT weight FROM stock WHERE party_name=? AND brand=? AND thickness=? AND colour=?";
            PreparedStatement check = con.prepareStatement(checkSql);

            check.setString(1, partyName);
            check.setString(2, brand);
            check.setString(3, thickness);
            check.setString(4, colour);

            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                System.out.println("Stock not found!");
                rs.close();
                check.close();
                con.close();
                return false;
            }

            double currentWeight = rs.getDouble("weight");

            if (currentWeight < dispatchWeight) {
                System.out.println("Not enough stock!");
                rs.close();
                check.close();
                con.close();
                return false;
            }

            String updateSql = "UPDATE stock SET weight=? WHERE party_name=? AND brand=? AND thickness=? AND colour=?";
            PreparedStatement update = con.prepareStatement(updateSql);

            update.setDouble(1, currentWeight - dispatchWeight);
            update.setString(2, partyName);
            update.setString(3, brand);
            update.setString(4, thickness);
            update.setString(5, colour);

            update.executeUpdate();

            String historySql = "INSERT INTO dispatch_history(party_name, brand, thickness, colour, dispatch_weight) VALUES(?,?,?,?,?)";
            PreparedStatement history = con.prepareStatement(historySql);

            history.setString(1, partyName);
            history.setString(2, brand);
            history.setString(3, thickness);
            history.setString(4, colour);
            history.setDouble(5, dispatchWeight);

            history.executeUpdate();

            rs.close();
            check.close();
            update.close();
            history.close();
            con.close();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Stock findCoilByWeight(double weight) {
        try {
            Connection con = DatabaseConnection.getConnection();
            System.out.println("Searching DB for balance weight: " + weight);
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM stock\n" +
                    "WHERE ABS(balance_weight - ?) < 0.01\n" +
                    "AND balance_weight > 0\n" +
                    "ORDER BY balance_weight ASC\n" +
                    "LIMIT 1");
            ps.setDouble(1, weight);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Stock stock = new Stock(
                        rs.getString("party_name"),
                        rs.getString("brand"),
                        rs.getString("thickness"),
                        rs.getString("colour"),
                        rs.getDouble("weight"),
                        rs.getString("coil_no"));

                stock.setCoilNo(rs.getString("coil_no"));
                String coilId = rs.getString("coil_id");
                if (stock.getCoilNo() == null || stock.getCoilNo().trim().isEmpty()) {
                    stock.setCoilNo(coilId);
                }
                stock.setOriginalWeight(rs.getDouble("original_weight"));
                stock.setBalanceWeight(rs.getDouble("balance_weight"));
                stock.setCoilStatus(rs.getString("coil_status"));
                stock.setDate(rs.getString("date"));
                stock.setMeter(rs.getDouble("meter"));
                stock.setCoilAverage(rs.getDouble("coil_average"));
                stock.setRate(rs.getDouble("rate"));
                stock.setTotalAmount(rs.getDouble("total_amount"));
                stock.setBillNumber(rs.getString("bill_number"));
                stock.setVehicleNumber(rs.getString("vehicle_number"));

                rs.close();
                ps.close();
                con.close();
                return stock;
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static List<Stock> findCoilsByWeight(double weight) {
        List<Stock> coils = new ArrayList<>();

        try {
            Connection con = DatabaseConnection.getConnection();
            System.out.println("Searching DB for balance weight: " + weight);
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM stock\n" +
                    "WHERE ABS(balance_weight - ?) < 0.01\n" +
                    "AND balance_weight > 0\n" +
                    "ORDER BY brand, thickness, colour");

            ps.setDouble(1, weight);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Stock stock = new Stock(
                        rs.getString("party_name"),
                        rs.getString("brand"),
                        rs.getString("thickness"),
                        rs.getString("colour"),
                        rs.getDouble("weight"),
                        rs.getString("coil_no"));

                stock.setCoilNo(rs.getString("coil_no"));
                String coilId = rs.getString("coil_id");
                if (stock.getCoilNo() == null || stock.getCoilNo().trim().isEmpty()) {
                    stock.setCoilNo(coilId);
                }
                stock.setOriginalWeight(rs.getDouble("original_weight"));
                stock.setBalanceWeight(rs.getDouble("balance_weight"));
                stock.setCoilStatus(rs.getString("coil_status"));
                stock.setDate(rs.getString("date"));
                stock.setMeter(rs.getDouble("meter"));
                stock.setCoilAverage(rs.getDouble("coil_average"));
                stock.setRate(rs.getDouble("rate"));
                stock.setTotalAmount(rs.getDouble("total_amount"));
                stock.setBillNumber(rs.getString("bill_number"));
                stock.setVehicleNumber(rs.getString("vehicle_number"));

                coils.add(stock);
            }

            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return coils;
    }

    public static List<Stock> searchCoils(String value) {
        List<Stock> coils = new ArrayList<>();
        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps;
            try {
                double weight = Double.parseDouble(value);
                ps = con.prepareStatement(
                    "SELECT * FROM stock WHERE balance_weight > 0 AND ABS(balance_weight - ?) < 0.01 ORDER BY brand, thickness, colour");
                ps.setDouble(1, weight);
            } catch (NumberFormatException ex) {
                ps = con.prepareStatement(
                    "SELECT * FROM stock WHERE balance_weight > 0 AND (UPPER(coil_no)=UPPER(?) OR UPPER(coil_id)=UPPER(?)) ORDER BY brand, thickness, colour");
                ps.setString(1, value);
                ps.setString(2, value);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Stock stock = new Stock(
                    rs.getString("party_name"),
                    rs.getString("brand"),
                    rs.getString("thickness"),
                    rs.getString("colour"),
                    rs.getDouble("weight"),
                    rs.getString("coil_no"));
                stock.setCoilNo(rs.getString("coil_no"));
                stock.setId(rs.getInt("id"));
                String coilId = rs.getString("coil_id");
                if (stock.getCoilNo() == null || stock.getCoilNo().trim().isEmpty()) {
                    if (coilId != null && !coilId.trim().isEmpty()) {
                        stock.setCoilNo(coilId);
                    }
                }
                stock.setOriginalWeight(rs.getDouble("original_weight"));
                stock.setBalanceWeight(rs.getDouble("balance_weight"));
                stock.setCoilStatus(rs.getString("coil_status"));
                stock.setDate(rs.getString("date"));
                stock.setMeter(rs.getDouble("meter"));
                stock.setCoilAverage(rs.getDouble("coil_average"));
                stock.setRate(rs.getDouble("rate"));
                stock.setTotalAmount(rs.getDouble("total_amount"));
                stock.setBillNumber(rs.getString("bill_number"));
                stock.setVehicleNumber(rs.getString("vehicle_number"));
                coils.add(stock);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return coils;
    }

    public static boolean updateCoilBalance(String coilNo, double balanceWeight, String status) {
        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "UPDATE stock SET balance_weight=?, coil_status=? WHERE coil_no=? OR coil_id=?");
            ps.setDouble(1, balanceWeight);
            ps.setString(2, status);
            ps.setString(3, coilNo);
            ps.setString(4, coilNo);
            System.out.println("Updating coil: " + coilNo + " -> Balance=" + balanceWeight + ", Status=" + status);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                PreparedStatement fallback = con.prepareStatement(
                    "UPDATE stock SET balance_weight=?, coil_status=? WHERE id=?");
                fallback.setDouble(1, balanceWeight);
                fallback.setString(2, status);
                try {
                    fallback.setInt(3, Integer.parseInt(coilNo));
                    rows = fallback.executeUpdate();
                } catch (NumberFormatException ignored) {
                }
                fallback.close();
            }
            System.out.println("Rows Updated = " + rows);
            ps.close();
            con.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static double getAvailableCoilWeight(String brand,
                                                String thickness,
                                                String colour) {
        double totalBalance = 0;

        try {
            Connection con = DatabaseConnection.getConnection();

            String normalizedThickness = thickness.replace("MM", "")
                                                  .replace("mm", "")
                                                  .trim();

            String sql = "SELECT COALESCE(SUM(balance_weight),0) AS total_balance " +
                         "FROM stock " +
                         "WHERE UPPER(TRIM(brand)) = UPPER(TRIM(?)) " +
                         "AND REPLACE(UPPER(TRIM(thickness)), 'MM', '') = REPLACE(UPPER(TRIM(?)), 'MM', '') " +
                         "AND UPPER(TRIM(colour)) = UPPER(TRIM(?)) " +
                         "AND balance_weight > 0";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, brand);
            ps.setString(2, normalizedThickness);
            ps.setString(3, colour);

            System.out.println("Checking Stock -> Brand=" + brand + ", Thickness=" + normalizedThickness + ", Colour=" + colour);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                totalBalance = rs.getDouble("total_balance");
            }

            System.out.println("Available Balance = " + totalBalance);

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return totalBalance;
    }

    public static boolean insertSaleHistory(Stock stock,
                                            double dispatchWeight,
                                            double balanceAfterSale,
                                            String status,
                                            double sellingRate,
                                            double weighBridgeWeight,
                                            double totalAmount) {
        String sql = "INSERT INTO sales_history (sale_date, party_name, brand, thickness, colour, dispatch_weight, balance_weight, coil_status, selling_rate, weigh_bridge_weight, total_amount) VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, stock.getPartyName());
            ps.setString(2, stock.getBrand());
            ps.setString(3, stock.getThickness());
            ps.setString(4, stock.getColour());
            ps.setDouble(5, dispatchWeight);
            ps.setDouble(6, balanceAfterSale);
            ps.setString(7, status);
            ps.setDouble(8, sellingRate);
            ps.setDouble(9, weighBridgeWeight);
            ps.setDouble(10, totalAmount);

            int rows = ps.executeUpdate();

            ps.close();
            con.close();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}