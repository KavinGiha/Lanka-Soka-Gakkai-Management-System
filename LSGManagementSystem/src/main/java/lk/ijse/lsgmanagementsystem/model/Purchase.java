package lk.ijse.lsgmanagementsystem.model;

import java.util.Date;
import java.util.List;

public class Purchase {
    private int pid;
    private int sid;
    private int uid;
    private int itemId;
    private Date date;
    private String item;
    private int qty;
    private double total;
    private double price;
    private List<PurchaseDetail> orderlist ; 

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getItemId() {
        return itemId;
    }

    public Date getDate() {
        return date;
    }

    public List<PurchaseDetail> getOrderlist() {
        return orderlist;
    }

    public void setOrderlist(List<PurchaseDetail> orderlist) {
        this.orderlist = orderlist;
    }

    public Purchase() {
    }
    

    public Purchase(String item, int qty, double total, double price) {
        this.item = item;
        this.qty = qty;
        this.total = total;
        this.price = price;
    }

    public Purchase(int sid, int uid, double total) {
        this.sid = sid;
        this.uid = uid;
        this.total = total;
    }

    public void setPid(int pid) {
        this.pid = pid;
    }

    public void setSid(int sid) {
        this.sid = sid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getPid() {
        return pid;
    }

    public int getSid() {
        return sid;
    }

    public int getUid() {
        return uid;
    }
    

    public String getItem() {
        return item;
    }

    public int getQty() {
        return qty;
    }

    public double getTotal() {
        return total;
    }

    public double getPrice() {
        return price;
    }
    
    
}
