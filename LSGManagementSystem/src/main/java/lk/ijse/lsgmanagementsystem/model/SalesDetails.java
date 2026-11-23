package lk.ijse.lsgmanagementsystem.model;

public class SalesDetails {
    private int saledetailid;
    private int saleid;
    private int itemid;
    private int qty;
    private double unitprice;

    public SalesDetails() {
    }
    

    public SalesDetails(int saleid, int itemid, int qty, double unitprice) {
        this.saleid = saleid;
        this.itemid = itemid;
        this.qty = qty;
        this.unitprice = unitprice;
    }

    public int getSaledetailid() {
        return saledetailid;
    }

    public int getSaleid() {
        return saleid;
    }

    public int getItemid() {
        return itemid;
    }

    public int getQty() {
        return qty;
    }

    public double getUnitprice() {
        return unitprice;
    }

    public void setSaledetailid(int saledetailid) {
        this.saledetailid = saledetailid;
    }

    public void setSaleid(int saleid) {
        this.saleid = saleid;
    }

    public void setItemid(int itemid) {
        this.itemid = itemid;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public void setUnitprice(double unitprice) {
        this.unitprice = unitprice;
    }
    
}
