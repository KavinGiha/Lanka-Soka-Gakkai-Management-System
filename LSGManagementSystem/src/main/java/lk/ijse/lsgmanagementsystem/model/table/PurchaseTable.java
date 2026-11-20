package lk.ijse.lsgmanagementsystem.model.table;

public class PurchaseTable {
    private String id;
    private String date;
    private double total ;
    private String supname;

    public PurchaseTable(String id, String date, double total, String supname) {
        this.id = id;
        this.date = date;
        this.total = total;
        this.supname = supname;
    }

    public String getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    public double getTotal() {
        return total;
    }

    public String getSupname() {
        return supname;
    }
    
}
