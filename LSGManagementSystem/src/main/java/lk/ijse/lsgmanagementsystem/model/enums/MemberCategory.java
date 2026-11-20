package lk.ijse.lsgmanagementsystem.model.enums;

public enum MemberCategory {
    ALL(0),LEADER(1),CHILD(2),PERMENENT(3),TEMPORY(4);
    
    private final int index;
    
    MemberCategory(int index){
        this.index=index;
    }

    public int getIndex() {
        return index;
    }
    
}
