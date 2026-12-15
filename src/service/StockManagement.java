package service;

import model.Stock;
import dao.StockDAO;
import java.util.ArrayList;
import java.util.List;

public class StockManagement {

    private static List<Stock> stockList = new ArrayList<>();

    public static void addStock(Stock stock) {
        for (Stock s : stockList) {
            if (s.getPartyName().equalsIgnoreCase(stock.getPartyName()) &&
                s.getBrand().equalsIgnoreCase(stock.getBrand()) &&
                s.getThickness().equalsIgnoreCase(stock.getThickness()) &&
                s.getColour().equalsIgnoreCase(stock.getColour())) {

                s.addWeight(stock.getWeight());
                return;
            }
        }
        stockList.add(stock);
        try {
            StockDAO.insertStock(stock);
        } catch (Exception e) {
            System.out.println("Database save skipped: " + e.getMessage());
        }
    }

    public static boolean dispatchStock(String partyName,
                                        String brand,
                                        String thickness,
                                        String colour,
                                        double weight) {

        return StockDAO.dispatchStock(
                partyName,
                brand,
                thickness,
                colour,
                weight);
    }

    public static void viewStock() {
        StockDAO.viewStock();
    }
}
