package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import lk.ijse.lsgmanagementsystem.LSGManagementSystem;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.Event;
import lk.ijse.lsgmanagementsystem.model.table.EventTable;

public class EventDetailsController implements Initializable{
    @FXML
    private Label completeEV;
    
    @FXML
    private TextField searchbar;

    @FXML
    private TableColumn<?, ?> dateT;

    @FXML
    private TableColumn<?, ?> endT;

    @FXML
    private TableView<EventTable> eventTable;

    @FXML
    private TableColumn<?, ?> idT;

    @FXML
    private TableColumn<?, ?> startT;

    @FXML
    private TableColumn<?, ?> statusT;

    @FXML
    private TableColumn<?, ?> titleT;

    @FXML
    private TableColumn<?, ?> venueT;
    
    @FXML
    private AnchorPane eveDetailsAnchor;
    
    @FXML
    private Button backbtn;
    
    private Integer completecount = 0;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        idT.setCellValueFactory(new PropertyValueFactory<>("event_id"));
        dateT.setCellValueFactory(new PropertyValueFactory<>("event_date"));
        startT.setCellValueFactory(new PropertyValueFactory<>("stime"));
        endT.setCellValueFactory(new PropertyValueFactory<>("ltime"));
        titleT.setCellValueFactory(new PropertyValueFactory<>("title"));
        venueT.setCellValueFactory(new PropertyValueFactory<>("venue"));
        statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
        {
            statusT.setStyle("-fx-text-fill:#2B49B3;");
        }
        loadSupplierTable();
        //loadeventTable();
    }
    
    public List<Event> getAllEvents() {

        List<Event> eveList = new ArrayList<Event>();

        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM events WHERE status ='Done'";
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
                
            completecount++;  

            }
            completeEV.setText(completecount.toString());
            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

        return eveList;

    }
    private void loadSupplierTable() {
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
                } else if (eve.getTitle().toLowerCase().indexOf(lowerCasefilter)!= -1){
                    return true;
                }else {
                    return false;
                }

            });
        });

        SortedList<EventTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(eventTable.comparatorProperty());
        eventTable.setItems(sortdata);

    }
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
        FilteredList<EventTable> filterdData
                = new FilteredList<>(oblist, b -> true);
        
        eventTable.setItems(oblist);

    }
    @FXML
    void clickBackbtn(ActionEvent event) throws IOException {
        
        Parent fxml = LSGManagementSystem.LoadFxml("Event");
        eveDetailsAnchor.getChildren().setAll(fxml);
    }

    
}
