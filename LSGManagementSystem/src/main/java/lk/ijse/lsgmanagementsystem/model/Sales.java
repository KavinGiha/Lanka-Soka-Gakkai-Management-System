package lk.ijse.lsgmanagementsystem.model;

import java.util.Date;
import java.util.List;

public class Sales {
    private int saleid;
    private int memberid;
    private int userid;
    private Date date;
    private String paymethod;
    private double total;
    
    private List<SalesDetails> orderlist;

    public Sales() {
    }
    

    public Sales(int memberid, int userid, Date date, String paymethod, double total) {
        this.memberid = memberid;
        this.userid = userid;
        this.date = date;
        this.paymethod = paymethod;
        this.total = total;
    }

    public List<SalesDetails> getOrderlist() {
        return orderlist;
    }

    public void setOrderlist(List<SalesDetails> orderlist) {
        this.orderlist = orderlist;
    }
    
    public int getSaleid() {
        return saleid;
    }

    public int getMemberid() {
        return memberid;
    }

    public int getUserid() {
        return userid;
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

    public void setSaleid(int saleid) {
        this.saleid = saleid;
    }

    public void setMemberid(int memberid) {
        this.memberid = memberid;
    }

    public void setUserid(int userid) {
        this.userid = userid;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setPaymethod(String paymethod) {
        this.paymethod = paymethod;
    }

    public void setTotal(double total) {
        this.total = total;
    }
    
}
