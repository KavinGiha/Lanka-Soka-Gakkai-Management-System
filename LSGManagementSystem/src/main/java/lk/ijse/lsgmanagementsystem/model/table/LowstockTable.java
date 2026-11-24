package lk.ijse.lsgmanagementsystem.model.table;

public class LowstockTable {
    private String item;
    private String supplier;
    private int qty;
    private String category;

    public LowstockTable(String item, String supplier, int qty, String category) {
        this.item = item;
        this.supplier = supplier;
        this.qty = qty;
        this.category = category;
    }

    public String getItem() {
        return item;
    }

    public String getSupplier() {
        return supplier;
    }

    public int getQty() {
        return qty;
    }

    public String getCategory() {
        return category;
    }
    
}
