package lk.ijse.lsgmanagementsystem.model.enums;

public enum Districts {
    ALL(0),COLOMBO(1),KALUTHARA(2),GAMPAHA(3),GALLE(4),HAMBANTHOTA(5);
    
    private final int index;
    
    Districts(int index){
        this.index=index;
    }

    public int getIndex() {
        return index;
    }
    
}
