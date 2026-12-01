package lk.ijse.lsgmanagementsystem.model.table;

import lk.ijse.lsgmanagementsystem.model.enums.Status;


public class SupplierTable {
    private int id;
    private String  supid;
    private String name;
    private String category;
    private String phone;
    private String email;
    private Status status;

    public SupplierTable(String name, String category, String phone, String email, Status status) {
        this.name = name;
        this.category = category;
        this.phone = phone;
        this.email = email;
        this.status = status;
    }

    public String getSupid() {
        return supid;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public Status getStatus() {
        return status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSupid(String supid) {
        this.supid = supid;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
    
}
