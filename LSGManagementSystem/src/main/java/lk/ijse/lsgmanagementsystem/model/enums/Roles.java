package lk.ijse.lsgmanagementsystem.model.enums;

public enum Roles {
    ADMIN(1),STAFF(2);
    
    private final int index;
    
    Roles(int index){
        this.index=index;
    }

    public int getIndex() {
        return this.index;
    }
    
}
