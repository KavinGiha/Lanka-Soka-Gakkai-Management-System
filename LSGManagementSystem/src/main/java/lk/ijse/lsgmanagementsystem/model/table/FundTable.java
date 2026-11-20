package lk.ijse.lsgmanagementsystem.model.table;

public class FundTable {
    private String id;
    private String mem;
    private String user;
    private double amount;
    private String date;
    private String paymethod;

    public FundTable(String id, String mem, String user, double amount, String date, String paymethod) {
        this.id = id;
        this.mem = mem;
        this.user = user;
        this.amount = amount;
        this.date = date;
        this.paymethod = paymethod;
    }

    public String getId() {
        return id;
    }

    public String getMem() {
        return mem;
    }

    public String getUser() {
        return user;
    }

    public double getAmount() {
        return amount;
    }

    public String getDate() {
        return date;
    }

    public String getPaymethod() {
        return paymethod;
    }
    
}
