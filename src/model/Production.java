package model;

import java.sql.Timestamp;

public class Production {

    private int id;
    private String partyName;
    private String brand;
    private String thickness;
    private String colour;
    private double runningFeet;
    private double weight;
    private Timestamp productionDate;
    private String remarks;

    public Production() {
    }

    public Production(String partyName, String brand, String thickness,
                      String colour, double runningFeet, double weight,
                      String remarks) {
        this.partyName = partyName;
        this.brand = brand;
        this.thickness = thickness;
        this.colour = colour;
        this.runningFeet = runningFeet;
        this.weight = weight;
        this.remarks = remarks;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPartyName() {
        return partyName;
    }

    public void setPartyName(String partyName) {
        this.partyName = partyName;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getThickness() {
        return thickness;
    }

    public void setThickness(String thickness) {
        this.thickness = thickness;
    }

    public String getColour() {
        return colour;
    }

    public void setColour(String colour) {
        this.colour = colour;
    }

    public double getRunningFeet() {
        return runningFeet;
    }

    public void setRunningFeet(double runningFeet) {
        this.runningFeet = runningFeet;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public Timestamp getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(Timestamp productionDate) {
        this.productionDate = productionDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
