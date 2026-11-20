package lk.ijse.lsgmanagementsystem.model.enums;

public enum Status {
    ACTIVE(1),DEACTIVE(2);
    
    private final int index;
    
    Status(int index){
        this.index=index;
    }

    public int getIndex() {
        return index;
    }
}
