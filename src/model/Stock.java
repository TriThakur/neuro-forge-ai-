package model;

public class Stock {

    private String partyName;
    private String brand;
    private String thickness;
    private String colour;
    private double weight;
    private String date;
    private String coilNo;
    private int id;
    private double meter;
    private double coilAverage;
    private double rate;
    private double totalAmount;
    public Stock(String partyName, String brand, String thickness,
                 String colour, double weight,
                 String date, String coilNo, double meter, double coilAverage,
                 String vehicleNumber, double rate, double totalAmount) {

        this.partyName = partyName;
        this.brand = brand;
        this.thickness = thickness;
        this.colour = colour;
        this.weight = weight;
        this.date = date;
        this.coilNo = coilNo;
        this.meter = meter;
        this.coilAverage = coilAverage;
        this.vehicleNumber = vehicleNumber;
        this.rate = rate;
        this.totalAmount = totalAmount;
        this.originalWeight = weight;
        this.balanceWeight = weight;
        this.coilStatus = "SEALED COIL";
    }
    private String billNumber;
    private String vehicleNumber;
    private double originalWeight;
    private double balanceWeight;
    private String coilStatus;

    public Stock() {
    }

    public Stock(String partyName, String brand, String thickness,
                 String colour, double weight, String coilNo) {

        this.partyName = partyName;
        this.brand = brand;
        this.thickness = thickness;
        this.colour = colour;
        this.weight = weight;
        this.coilNo = coilNo;
        this.originalWeight = weight;
        this.balanceWeight = weight;
        this.coilStatus = "SEALED COIL";
    }

    public String getPartyName() {
        return partyName;
    }

    public int getId() {
        return id;
    }

    public void setPartyName(String partyName) {
        this.partyName = partyName;
    }

    public void setId(int id) {
        this.id = id;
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

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getDate() { return date; }
    public String getCoilNo() { return coilNo; }
    public double getMeter() { return meter; }
    public double getCoilAverage() { return coilAverage; }
    public double getRate() { return rate; }
    public double getTotalAmount() { return totalAmount; }
    public String getBillNumber() { return billNumber; }
    public String getVehicleNumber() { return vehicleNumber; }
    public double getOriginalWeight() { return originalWeight; }
    public double getBalanceWeight() { return balanceWeight; }
    public String getCoilStatus() { return coilStatus; }

    public void setDate(String date) { this.date = date; }
    public void setCoilNo(String coilNo) { this.coilNo = coilNo; }
    public void setMeter(double meter) { this.meter = meter; }
    public void setCoilAverage(double coilAverage) { this.coilAverage = coilAverage; }
    public void setRate(double rate) { this.rate = rate; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setBillNumber(String billNumber) { this.billNumber = billNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public void setOriginalWeight(double originalWeight) { this.originalWeight = originalWeight; }
    public void setBalanceWeight(double balanceWeight) { this.balanceWeight = balanceWeight; }
    public void setCoilStatus(String coilStatus) { this.coilStatus = coilStatus; }

    public void addWeight(double weight) {
        this.weight += weight;
    }

    public void deductWeight(double weight) {
        this.weight -= weight;
    }

    @Override
    public String toString() {
        return (coilNo == null || coilNo.trim().isEmpty() ? ("ID-" + id) : coilNo) + " | " +
               partyName + " | " +
               brand + " | " +
               thickness + " | " +
               colour + " | " +
               weight + " kg";
    }
}