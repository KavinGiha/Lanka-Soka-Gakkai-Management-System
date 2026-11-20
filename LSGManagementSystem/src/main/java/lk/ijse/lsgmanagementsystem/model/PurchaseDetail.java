package lk.ijse.lsgmanagementsystem.model;

public class PurchaseDetail {
    private int pid;
    private int itemid;
    private int qty;
    private double cost;

    public PurchaseDetail() {
    }

    public int getPid() {
        return pid;
    }

    public int getItemid() {
        return itemid;
    }

    public int getQty() {
        return qty;
    }

    public double getCost() {
        return cost;
    }

    public void setPid(int pid) {
        this.pid = pid;
    }

    public void setItemid(int itemid) {
        this.itemid = itemid;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }
    
    
}
