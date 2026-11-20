package lk.ijse.lsgmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
//import java.util.Date;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.Event;
import lk.ijse.lsgmanagementsystem.model.enums.EventTypes;
import lk.ijse.lsgmanagementsystem.model.table.EventTable;

public class EventController implements Initializable {
    @FXML
    private ChoiceBox<?> dateSelectBox;

    @FXML
    private TableColumn<?, ?> dateT;

    @FXML
    private DatePicker datepicker;

    @FXML
    private TableView<EventTable> eventTable;

    @FXML
    private Label info;

    @FXML
    private TableColumn<?, ?> statusT;

    @FXML
    private ChoiceBox<String> statusbox;

    @FXML
    private TableColumn<?, ?> timeT;

    @FXML
    private TableColumn<?, ?> titleT;

    @FXML
    private TextField titletext;
    
    @FXML
    private TextField endTimetext;
    
    @FXML
    private TextField starttimetext;
    
    @FXML
    private ChoiceBox<EventTypes> typebox;

    @FXML
    private TableColumn<?, ?> venueT;

    @FXML
    private TextField venuetext;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dateT.setCellValueFactory(new PropertyValueFactory<>("event_date"));
        timeT.setCellValueFactory(new PropertyValueFactory<>("time"));
        titleT.setCellValueFactory(new PropertyValueFactory<>("title"));
        venueT.setCellValueFactory(new PropertyValueFactory<>("venue"));
        statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
        setChoiceboxes();
        loadeventTable();
    }

    @FXML
    void clickCancelbtn(ActionEvent event) {

    }

    @FXML
    void clickClearbtn(ActionEvent event) {

    }

    @FXML
    void clickSavebtn(ActionEvent event) {
        
        DateTimeFormatter formatter=DateTimeFormatter.ofPattern("HH:MM");
        
        String title=titletext.getText().trim();
        typebox.getSelectionModel().getSelectedItem();
        LocalDate date=datepicker.getValue();
        String venue=venuetext.getText().trim();
        String stime=starttimetext.getText().trim();
        String ltime=endTimetext.getText().trim();
        EventTypes type=typebox.getValue();
        String status = statusbox.getSelectionModel().getSelectedItem();
        if(titletext.getText().isEmpty()){
            new Alert(Alert.AlertType.INFORMATION, "Please enter the title").show();
        }else if(venuetext.getText().isEmpty()){
            new Alert(Alert.AlertType.INFORMATION, "Please enter the venue").show();
        }
        else{
            
            try {
                LocalTime fstime = LocalTime.parse(stime, formatter);
                LocalTime fltime = LocalTime.parse(ltime, formatter);
                Date sqldate = Date.valueOf(date);
                info.setText(venue+" is booked"+ stime +"-"+ltime+"on "+date);
                Event newevent = new Event(2, title, sqldate, venue, Time.valueOf(fstime), Time.valueOf(fltime), status);
                newevent.setType(type);
                addEvent(newevent);
                loadeventTable();
            } catch (DateTimeParseException e) {
                new Alert(Alert.AlertType.ERROR, "Invalid time format\nuse HH:MM").show();
            }
        }
        
        
    }
    private void setChoiceboxes(){

        typebox.getItems().addAll(EventTypes.values());
        statusbox.getItems().add("Sheduled");
        statusbox.setValue("Sheduled");
        
    }
    public void addEvent(Event event) {

        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "INSERT INTO events (user_id,title,event_date,venue,"
                    + "start_time,end_time,status) VALUES(?,?,?,?,?,?,?)";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, event.getUser_id());
            stmt.setString(2, event.getTitle());
            stmt.setDate(3, new java.sql.Date(event.getEvent_date().getTime()));
            stmt.setString(4, event.getVenue());
            stmt.setTime(5,event.getStart_time());
            stmt.setTime(6, event.getEnd_time());
            stmt.setString(7, event.getStatus());
            int result = stmt.executeUpdate();

            if (result > 0) {
               
                new Alert(Alert.AlertType.INFORMATION, "Event saved successfully!").show();
            } else {
             
                new Alert(Alert.AlertType.INFORMATION, "Something went wrong!").show();
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            System.out.println("Something went wrong!");

        }

    }
    
    private void loadeventTable() {
        List<Event> memlist = getAllEvents();
        List<EventTable> eventoblis = new ArrayList<EventTable>();
        
        for (Event mem : memlist) {
            String time = mem.getStart_time().toString()+"-"+mem.getEnd_time().toString();
            EventTable custbl = new EventTable( mem.getUser_id(), mem.getTitle(), mem.getEvent_date(),mem.getVenue(),time, mem.getStatus());
            eventoblis.add(custbl);
        }
        
        ObservableList<EventTable> oblist = FXCollections.observableArrayList(eventoblis);
        FilteredList<EventTable> filterdData = new FilteredList<>(oblist, b -> true);

        eventTable.setItems(oblist);


    }

    public List<Event> getAllEvents() {

        List<Event> cusList = new ArrayList<Event>();

        try {

            Connection conn = DBConnection.getInstance().getconnection();

            // SELECT * FROM customer
            String query = "SELECT * FROM events";

            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int eid = result.getInt("event_id");
                int uid = result.getInt("user_id");
                String title = result.getString("title");
                Date date = result.getDate("event_date");
                String venue = result.getString("venue");
                Time stime = result.getTime("start_time");
                Time etime = result.getTime("end_time");
                String status = result.getString("status");

                Event event = new Event(uid,title,date,venue,stime,etime,status);
                event.setEvent_id(eid);
                cusList.add(event);
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

        return cusList;

    }
   
    
}
