package lk.ijse.lsgmanagementsystem.model.table;

import java.util.Date;

public class EventPaTable {
    private int id;
    private String stringId;
    private String event;
    private String member;
    private String attended;
    private Date date;
    private String address;

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

   
    public EventPaTable(String event, Date date,int id) {
        this.event = event;
        this.date = date;
        this.id = id;
    }

    public EventPaTable(String attended, String member, int id ){
        this.attended = attended;
        this.member = member;
        this.id = id;
    }

    public void setStringId(String stringId) {
        this.stringId = stringId;
    }

    public String getStringId() {
        return stringId;
    }
    

    public Date getDate() {
        return date;
    }
    
    public int getId() {
        return id;
    }

    public String getEvent() {
        return event;
    }

    public String getMember() {
        return member;
    }

    public String getAttended() {
        return attended;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public void setMember(String member) {
        this.member = member;
    }

    public void setAttended(String attended) {
        this.attended = attended;
    }

    @Override
    public String toString() {
        return  "[ event=" + event + ", date=" + date + ']';
    }
    
}
