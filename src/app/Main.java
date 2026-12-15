package app;

import model.Stock;
import service.StockManagement;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== MSI STOCK MANAGEMENT =====");
            System.out.println("1. Add Stock");
            System.out.println("2. Dispatch Stock");
            System.out.println("3. View Stock");
            System.out.println("4. Exit");
            System.out.print("Enter Choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Party Name: ");
                    String partyName = sc.nextLine();  

                    System.out.print("Brand: ");
                    String brand = sc.nextLine();

                    System.out.print("Thickness: ");
                    String thickness = sc.nextLine();

                    System.out.print("Colour: ");
                    String colour = sc.nextLine();

                    System.out.print("Weight (Kg): ");
                    double weight = sc.nextDouble();
                    sc.nextLine();

                    StockManagement.addStock(new Stock(
                            partyName,
                            brand,
                            thickness,
                            colour,
                            weight,
                            ""
                    ));
                    System.out.println("Stock Added Successfully!");
                    break;

                case 2:
                    System.out.print("Party Name: ");
                    partyName = sc.nextLine();

                    System.out.print("Brand: ");
                    brand = sc.nextLine();

                    System.out.print("Thickness: ");
                    thickness = sc.nextLine();

                    System.out.print("Colour: ");
                    colour = sc.nextLine();

                    System.out.print("Dispatch Weight (Kg): ");
                    weight = sc.nextDouble();
                    sc.nextLine();

                    if (StockManagement.dispatchStock(
                            partyName,
                            brand,
                            thickness,
                            colour,
                            weight)) {
                        System.out.println("Dispatch Successful.");
                    } else {
                        System.out.println("Dispatch Failed! Check Stock.");
                    }
                    break;

                case 3:
                    StockManagement.viewStock();
                    break;

                case 4:
                    System.out.println("Thank you for using MSI Stock Management.");
                    sc.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }
}
