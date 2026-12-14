package lk.ijse.lsgmanagementsystem.model.enums;

public enum Districts {
    ALL(0),COLOMBO(1),KALUTHARA(2),GAMPAHA(3),GALLE(4),HAMBANTHOTA(5),
    KANDY(6),MATALE(7),NUWARAELIYA(8),MATARA(9),JAFFNA(10),MANNAR(11),
    VAVUNIYA(12),MULLAITIVU(13),KILINOCHCHI(14),BATTICALOA(15),
    AMPARA(16),TRINCOMALEE(17),KURUNEGALA(18),PUTTALAM(19),
    ANURADHAPURA(20),POLONNARUWA(21),BADULLA(22),MONARAGALA(23),
    RATNAPURA(24),KEGALLE(25);
    
    private final int index;
    
    Districts(int index){
        this.index=index;
    }

    public int getIndex() {
        return index;
    }
    
}
