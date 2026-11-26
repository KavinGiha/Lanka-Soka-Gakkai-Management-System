package lk.ijse.lsgmanagementsystem.model.table;

import java.util.Date;

public class ViewSalesTable {
    private String id;
    private String member;
    private String user;
    private Date date;
    private String paymethod;
    private double total;

    public ViewSalesTable(String id, String member, String user, Date date, String paymethod, double total) {
        this.id = id;
        this.member = member;
        this.user = user;
        this.date = date;
        this.paymethod = paymethod;
        this.total = total;
    }

    public String getId() {
        return id;
    }

    public String getMember() {
        return member;
    }

    public String getUser() {
        return user;
    }

    public Date getDate() {
        return date;
    }

    public String getPaymethod() {
        return paymethod;
    }

    public double getTotal() {
        return total;
    }
    
}
