package lk.ijse.lsgmanagementsystem.model.table;

public class CategoryTable {
    private String id;
    private String name;

    public CategoryTable(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
