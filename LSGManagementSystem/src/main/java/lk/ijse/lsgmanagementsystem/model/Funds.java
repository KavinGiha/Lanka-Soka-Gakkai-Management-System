package lk.ijse.lsgmanagementsystem.model;

import java.util.Date;

public class Funds {
    private int memid;
    private int userid;
    private double amount;
    private Date date;
    private String paymethod;

    public Funds() {
    }

    public Funds(int memid, int userid, double amount, Date date, String paymethod) {
        this.memid = memid;
        this.userid = userid;
        this.amount = amount;
        this.date = date;
        this.paymethod = paymethod;
    }

    public void setMemid(int memid) {
        this.memid = memid;
    }

    public void setUserid(int userid) {
        this.userid = userid;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setPaymethod(String paymethod) {
        this.paymethod = paymethod;
    }

    public int getMemid() {
        return memid;
    }

    public int getUserid() {
        return userid;
    }

    public double getAmount() {
        return amount;
    }

    public Date getDate() {
        return date;
    }

    public String getPaymethod() {
        return paymethod;
    }
    
}
