package lk.ijse.lsgmanagementsystem.model.table;

public class SaleItemTable {
    private int itemid;
    private String item;
    private double price;
    private int qty;
    private String category;

    public SaleItemTable(String item, double price, int qty , String category,int itemid) {
        this.item = item;
        this.price = price;
        this.qty = qty;
        this.category=category;
        this.itemid=itemid;
    }

    public String getCategory() {
        return category;
    }

    public int getItemid() {
        return itemid;
    }
    

    public String getItem() {
        return item;
    }

    public double getPrice() {
        return price;
    }

    public int getQty() {
        return qty;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }
    
    
}
