package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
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
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import lk.ijse.lsgmanagementsystem.LSGManagementSystem;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.Event;
import lk.ijse.lsgmanagementsystem.model.User;
import lk.ijse.lsgmanagementsystem.model.table.EventTable;

public class EventController implements Initializable {

    //----------------------------COMBOBOX--------------------------------------
    
    @FXML
    private ChoiceBox<String> statusbox;

    @FXML
    private DatePicker datepicker;

    //-----------------------------LABELS---------------------------------------
    
    @FXML
    private Label info;
    
    @FXML
    private Label information;
    
    //------------------------------TABLE---------------------------------------
    
    @FXML
    private TableView<EventTable> eventTable;
    
    @FXML
    private TableColumn<?, ?> dateT;
    
    @FXML
    private TableColumn<?, ?> statusT;

    @FXML
    private TableColumn<?, ?> timeT;

    @FXML
    private TableColumn<?, ?> titleT;
    
    @FXML
    private TableColumn<?, ?> venueT;

    @FXML
    private TableColumn<?, ?> idT;

    //-----------------------------TEXTFIELDS-----------------------------------
    
    @FXML
    private TextField titletext;
    
    @FXML
    private TextField endTimetext;
    
    @FXML
    private TextField starttimetext;
    
    @FXML
    private TextField venuetext;
    
    @FXML
    private TextField searchbar;
    
    //-----------------------------BUTTONS--------------------------------------
    
    @FXML
    private Button savebtn;
    
    public User user = null;
    
    @FXML
    private AnchorPane eventAnchor;
    
    private int selectEveId = 0;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        user = LoginController.getLoginuser();
        autoChange();
        clickOnAction();
        idT.setCellValueFactory(new PropertyValueFactory<>("event_id"));
        dateT.setCellValueFactory(new PropertyValueFactory<>("event_date"));
        timeT.setCellValueFactory(new PropertyValueFactory<>("time"));
        titleT.setCellValueFactory(new PropertyValueFactory<>("title"));
        venueT.setCellValueFactory(new PropertyValueFactory<>("venue"));
        statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
        {
            statusT.setStyle("-fx-text-fill:#66CD00;");
        } 
        statusbox.setValue("Sheduled");
        loadeventTable();        
    }

    //----------------------------CANCEL EVENT----------------------------------
    
    @FXML
    void clickCancelbtn(ActionEvent event) {
        try {
            if (selectEveId == 0) {
                information.setText("Please Select event to CANCEL");
                
                return;
            }
            
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setContentText("Do you want to Cancel \n "+titletext.getText());
            Optional<ButtonType> res = alert.showAndWait();
        
            if (res.isEmpty()) {
                
                return;
            }else if(res.get() == ButtonType.OK){
                Connection conn = DBConnection.getInstance().getconnection();
                String query = "Update events set status= ? where event_id= ?";

                PreparedStatement stmt = conn.prepareStatement(query);
                
                stmt.setString(1, "Cancel");
                stmt.setInt(2, selectEveId);
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    
                    new Alert(Alert.AlertType.INFORMATION,
                            "Event Canceled").show();
                    loadeventTable();
                    clearForm();
                }
                stmt.close(); 
            }

        } catch (Exception e) {
            e.printStackTrace();
        } 
    }
    
    //-----------------------------CLEAR OPTIONS--------------------------------
    
    public void clearForm(){
        savebtn.setDisable(false);
        titletext.clear();
        datepicker.setValue(null);
        venuetext.clear();
        starttimetext.clear();
        endTimetext.clear();
        information.setText("");
        //info.setText("");
    }
    @FXML
    void clickClearbtn(ActionEvent event) {
        clearForm();
    }
    
    //----------------------VALIDATION EVENTS-----------------------------------
    
     private boolean checkEvent(Event event){
         try {

             Connection conn = DBConnection.getInstance().getconnection();
             String query = """
                            SELECT * FROM events
                            WHERE event_date = ?
                            AND start_time < ?
                            AND end_time > ?
                            LIMIT 1;
                            """;
             PreparedStatement stmt = conn.prepareStatement(query);

             stmt.setDate(1, new java.sql.Date(event.getEvent_date().getTime()));
             stmt.setTime(2, event.getEnd_time());
             stmt.setTime(3, event.getStart_time());
                        
             ResultSet result = stmt.executeQuery();
             if(result.next()){
                 return true;
             }
             
             stmt.close();
             
         } catch (SQLException e) {
             e.printStackTrace();
             
         }
         
         return false;
     }
     
     private boolean isRightTime(LocalTime start,LocalTime end){
         if(start.isBefore(end)){
             return true;
         }
         return false;
     }

    //---------------------------------ADD EVENT--------------------------------
    
    @FXML
    void clickSavebtn(ActionEvent event) {
       
        updateOrAddEvent("ADD");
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
            stmt.setTime(5, event.getStart_time());
            stmt.setTime(6, event.getEnd_time());
            stmt.setString(7, event.getStatus());
            int result = stmt.executeUpdate();

            if (result > 0) {

                new Alert(Alert.AlertType.INFORMATION, 
                        "Event saved successfully!").show();
               
            } else {

                new Alert(Alert.AlertType.INFORMATION, 
                        "Something went wrong!").show();
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            System.out.println("Something went wrong!");

        }

    }
    
    //---------------------EVENTS UPDATE ---------------------------------------
    
    @FXML
    void clickUpdatebtn(ActionEvent event) {
        
        updateOrAddEvent("UPDATE");
    }
    
    private void updateOrAddEvent(String command){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        String title = titletext.getText().trim();
        LocalDate date = datepicker.getValue();
        String venue = venuetext.getText().trim();
        String stime = starttimetext.getText().trim();
        String ltime = endTimetext.getText().trim();
        String status = statusbox.getSelectionModel().getSelectedItem();

        if (titletext.getText().isEmpty()) {

            information.setText("Please enter the title");
        } else if (venuetext.getText().isEmpty()) {
            information.setText("Please enter the venue");
        } else if (date == null) {
            information.setText("Required date");
        } else {

            try {

                LocalTime fstime = LocalTime.parse(stime, formatter);
                LocalTime fltime = LocalTime.parse(ltime, formatter);
                Date sqldate = Date.valueOf(date);

                boolean isTime = isRightTime(fstime, fltime);

                if (!isTime) {
                    information.setText("Cannot schedule event, Check the time");
                    return;
                }

                Event newevent = new Event(
                        user.getUser_id(),
                        title,
                        sqldate,
                        venue,
                        Time.valueOf(fstime),
                        Time.valueOf(fltime),
                        status);
           
                if(command.equals("ADD")){
                    boolean isOk = checkEvent(newevent);

                    if (isOk) {
                        information.setText("Cannot schedule event !(booked)");
                        return;
                    }

                    info.setText(venue + " is booked" + stime + "-"
                            + ltime + "on " + date);
                    
                    addEvent(newevent);
                    
                }else if(command.equals("UPDATE")&&selectEveId>0){
                    updateEvent(newevent);
                }
                
                clearForm();
                loadeventTable();

            } catch (DateTimeParseException e) {
                information.setText("Invalid time format\nuse HH:MM");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    //---------------------------UPDATE EVENTS----------------------------------
    
    private void updateEvent(Event event){
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "Update events set title= ?, event_date= ?, venue= ?,"
                    + "start_time=?,end_time=?,status=? "
                    + "where event_id= ?";

            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, event.getTitle());
            stmt.setDate(2, new java.sql.Date(event.getEvent_date().getTime()));
            stmt.setString(3, event.getVenue());
            stmt.setTime(4, event.getStart_time());
            stmt.setTime(5, event.getEnd_time());
            stmt.setString(6, event.getStatus());
            stmt.setInt(7, selectEveId);
            int result = stmt.executeUpdate();

            if (result > 0) {
                new Alert(Alert.AlertType.INFORMATION,
                        "Event Updated ").show();
            } else {
                new Alert(Alert.AlertType.ERROR,
                        "Something went wrong!!").show();

            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");

        }
    }
 
    //--------------------------EVENT TABLE LOAD--------------------------------
    
    private void loadeventTable() {
        List<Event> evelist = getAllEvents();
        List<EventTable> eventoblis = new ArrayList<EventTable>();

        for (Event mem : evelist) {

            String stime = mem.getStart_time().toString();
            String ltime = mem.getEnd_time().toString();
            String starttime = stime.substring(0, 5);
            String endtime = ltime.substring(0, 5);

            EventTable custbl = new EventTable(
                    mem.getUser_id(),
                    mem.getTitle(),
                    mem.getEvent_date(),
                    mem.getVenue(),
                    starttime + "-" + endtime,
                    mem.getStatus());
            custbl.setEvent_id(String.format("E%03d", mem.getEvent_id()));
            custbl.setStime(starttime);
            custbl.setLtime(endtime);
            eventoblis.add(custbl);
        }
        ObservableList<EventTable> oblist = FXCollections.
                observableArrayList(eventoblis);
        FilteredList<EventTable> filterdData = new FilteredList<>(oblist, b -> true);

        searchbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(eve -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (eve.getVenue().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (eve.getEvent_date().toString().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (eve.getEvent_id().toLowerCase().toString().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (eve.getTitle().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });

        SortedList<EventTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(eventTable.comparatorProperty());
        eventTable.setItems(sortdata);



    }
    private void clickOnAction() {

        eventTable.setOnMouseClicked(mem -> {
            if (mem.getClickCount() == 2) {
                savebtn.setDisable(true);
                EventTable clickEvent = eventTable.getSelectionModel().getSelectedItem();
                
                String date = clickEvent.getEvent_date().toString();
                
                datepicker.setValue(LocalDate.parse(date));
                titletext.setText(clickEvent.getTitle());
                venuetext.setText(clickEvent.getVenue());
                starttimetext.setText(clickEvent.getStime());
                endTimetext.setText(clickEvent.getLtime());
                statusbox.setValue(clickEvent.getStatus());
                
                
                info.setText( clickEvent.getVenue()+ " is booked " 
                        + clickEvent.getStime() + " - " 
                        + clickEvent.getLtime() + " on " + date);
                selectEveId = clickEvent.getEveId();
                
            }

        });
    } 

    //-------------------------------VIEW EVENTS--------------------------------
    
    public List<Event> getAllEvents() {

        List<Event> eveList = new ArrayList<Event>();

        try {

            Connection conn = DBConnection.getInstance().getconnection();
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
                if(status.equals("Sheduled")){
                    Event event = new Event(
                            uid,
                            title,
                            date,
                            venue,
                            stime,
                            etime,
                            status);

                    event.setEvent_id(eid);
                    eveList.add(event);
                }
                
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

        return eveList;

    }
     private void autoChange(){
        try{
             Connection conn = DBConnection.getInstance().getconnection();
             String query = "UPDATE events SET status = ? WHERE event_date < CURDATE()";
             PreparedStatement stmt = conn.prepareStatement(query);
             
             stmt.setString(1, "Done");

            int rows = stmt.executeUpdate();
            
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
     
    @FXML
    void clickDetailsBtn(ActionEvent event) throws IOException {
        Parent evntsfxml = LSGManagementSystem.LoadFxml("EventDetails");
        eventAnchor.getChildren().setAll(evntsfxml);
    }
   
    
}
