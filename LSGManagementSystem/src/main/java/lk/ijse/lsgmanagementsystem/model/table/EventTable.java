package lk.ijse.lsgmanagementsystem.model.table;

import java.time.LocalTime;
import java.util.Date;

public class EventTable {
    private String event_id;
    private int eveId;
    private int user_id; 
    private String title;
    private Date event_date;
    private String venue; 
    private String time;
    private String stime;
    private String ltime;
    private String status; 

    public EventTable(int user_id, String title, Date event_date, String venue, String time, String status) {
        this.user_id = user_id;
        this.title = title;
        this.event_date = event_date;
        this.venue = venue;
        this.time =time;
        this.status = status;
    }

    public EventTable(String title, Date event_date, String venue, String time) {
        this.title = title;
        this.event_date = event_date;
        this.venue = venue;
        this.time = time;
    }

    public int getEveId() {
        return eveId;
    }

    public String getStime() {
        return stime;
    }

    public String getLtime() {
        return ltime;
    }
    
    public void setEvent_id(String event_id) {
        this.event_id = event_id;
    }

    public String getEvent_id() {
        return event_id;
    }

    public int getUser_id() {
        return user_id;
    }

    public String getTitle() {
        return title;
    }

    public Date getEvent_date() {
        return event_date;
    }

    public String getVenue() {
        return venue;
    }

    public String getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    public void setEveId(int eveId) {
        this.eveId = eveId;
    }
    
    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setEvent_date(Date event_date) {
        this.event_date = event_date;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setStime(String stime) {
        this.stime = stime;
    }

    public void setLtime(String ltime) {
        this.ltime = ltime;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
    
}
