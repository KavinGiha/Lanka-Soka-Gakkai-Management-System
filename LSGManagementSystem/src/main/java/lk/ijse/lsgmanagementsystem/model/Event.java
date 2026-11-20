package lk.ijse.lsgmanagementsystem.model;

import java.sql.Time;
import java.util.Date;
import lk.ijse.lsgmanagementsystem.model.enums.EventTypes;

public class Event {
    private int event_id; 
    private int user_id; 
    private String title;
    private Date event_date;
    private String venue; 
    private Time start_time; 
    private Time end_time;   
    private String status; 
    private EventTypes type;

    public void setType(EventTypes type) {
        this.type = type;
    }

    public EventTypes getType() {
        return type;
    }

    public Event(int user_id, String title, Date event_date, String venue, Time start_time, Time end_time, String status) {
        this.user_id = user_id;
        this.title = title;
        this.event_date = event_date;
        this.venue = venue;
        this.start_time = start_time;
        this.end_time = end_time;
        this.status = status;
    }

    public void setEvent_id(int event_id) {
        this.event_id = event_id;
    }

    public int getEvent_id() {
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

    public Time getStart_time() {
        return start_time;
    }

    public Time getEnd_time() {
        return end_time;
    }

    public String getStatus() {
        return status;
    }
    

}
