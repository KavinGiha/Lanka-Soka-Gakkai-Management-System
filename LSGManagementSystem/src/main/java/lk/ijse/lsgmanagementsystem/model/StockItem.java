package lk.ijse.lsgmanagementsystem.model;

public class StockItem {
    private int id;
    private String supplier;
    private String item;
    private String category;
    private double unitPrice;
    private double rate;
    private String rates;
    private int qty;

    public StockItem(int id, String supplier, String item, String category, double unitPrice, int qty,double rate) {
        this.id = id;
        this.supplier = supplier;
        this.item = item;
        this.category = category;
        this.unitPrice = unitPrice;
        this.qty = qty;
        this.rate = rate; 
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public void setRates(String rates) {
        this.rates = rates;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public String getRates() {
        return rates;
    }

    public double getRate() {
        return rate;
    }
    
    public int getId() {
        return id;
    }

    public String getSupplier() {
        return supplier;
    }

    public String getItem() {
        return item;
    }

    public String getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQty() {
        return qty;
    }
}
