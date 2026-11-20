package lk.ijse.lsgmanagementsystem.model;

public class StockItem {
    private int id;
    private String supplier;
    private String item;
    private String category;
    private double unitPrice;
    private int qty;

    public StockItem(int id, String supplier, String item, String category, double unitPrice, int qty) {
        this.id = id;
        this.supplier = supplier;
        this.item = item;
        this.category = category;
        this.unitPrice = unitPrice;
        this.qty = qty;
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
