package lk.ijse.lsgmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.table.EventPaTable;
import org.controlsfx.control.textfield.TextFields;

public class EventParticipationController implements Initializable{
    
    //------------------------------BUTTONS-------------------------------------
    
    @FXML
    private Button addbtn;

    @FXML
    private Button clearbtn;
    
    //-----------------------------COMBO BOX------------------------------------
    
    @FXML
    private ComboBox<String> statusbox;

    @FXML
    private ComboBox<EventPaTable> eventbox;

    @FXML
    private ComboBox<EventPaTable> eventselectbox;

    //----------------------------TABLE DATA------------------------------------
    
    @FXML
    private TableView<EventPaTable> participantTable;

    @FXML
    private TableColumn<?, ?> attendedT;

    @FXML
    private TableColumn<?, ?> idT;

    @FXML
    private TableColumn<?, ?> memberT;
    
    @FXML
    private TableColumn<?, ?> addressT;

    //-----------------------------TEXT FIELDS----------------------------------
    
    @FXML
    private TextField membertext;
   
    @FXML
    private TextField searchbar;
     
    //------------------------------LABELS--------------------------------------
    
    @FXML
    private Label attendcount;

    @FXML
    private Label info;
    
    @FXML
    private Label venue;

   
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        idT.setCellValueFactory(new PropertyValueFactory<>("stringId"));
        memberT.setCellValueFactory(new PropertyValueFactory<>("member"));
        attendedT.setCellValueFactory(new PropertyValueFactory<>("attended"));
        addressT.setCellValueFactory(new PropertyValueFactory<>("address"));
        
        setEvents();
        setmemberbox();
        statusbox.getItems().addAll("Yes","No");
        statusbox.setValue("Yes");
    }
    
    
    private void setmemberbox(){
        ObservableList<String> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT member_id,full_name FROM member";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int eventid = result.getInt("member_id");
                String name = result.getString("full_name");
                String id   = String.format("M%03d", eventid);
                oblist.add(id +" - "+name);
                
            }
            TextFields.bindAutoCompletion(membertext, oblist);
            
            
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    //------------------------SET EVENTS INTO COMBO BOX-------------------------
    
    private void setEvents() {
        ObservableList<EventPaTable> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM events";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int eventid = result.getInt("event_id");
                String event = result.getString("title");
                Date date = result.getDate("event_date");
                EventPaTable et = new EventPaTable(event, date, eventid);
                oblist.add(et);
            }

            eventbox.setItems(oblist);
            eventselectbox.setItems(oblist);
     
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    //--------------------SHOW EVENT PARTICIPATE TABLE--------------------------
    
    private void loadeventsTable(List<EventPaTable> eventlist) {
        
        ObservableList<EventPaTable> oblist = FXCollections.
                observableArrayList(eventlist);
        
        FilteredList<EventPaTable> filterdData = 
                new FilteredList<>(oblist, b -> true);

        searchbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(userss -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (userss.getAttended().toLowerCase().
                        indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (userss.getMember().toLowerCase().
                        indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });

        SortedList<EventPaTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(participantTable.comparatorProperty());
        participantTable.setItems(sortdata);

    }
    
    //--------------------------------------------------------------------------
    
    private void loadEvents(){
       
        int selection = eventbox.getValue().getId();
        List<EventPaTable> tblList= new ArrayList<>();
        EventPaTable eve=null;
        System.out.println(selection);
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query ="SELECT p.participation_id,p.attended,"
                    + "m.full_name,m.address,e.venue "
                    + "FROM event_participation p "
                    + "INNER JOIN events e ON p.event_id = e.event_id "
                    + "INNER JOIN member m ON p.member_id = m.member_id "
                    + "WHERE e.event_id = ?";
                   
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, selection);
            ResultSet result = stmt.executeQuery();

            while(result.next()){
                int id = result.getInt("participation_id");
                String attend = result.getString("attended");
                String mem = result.getString("full_name");
                String address = result.getString("address");
                String venuee =result.getString("venue");
                venue.setText(venuee);
                
                eve = new EventPaTable(attend,mem,id);
                String stringid = String.format("EP%03d", id);
                
                eve.setAddress(address);
                eve.setStringId(stringid);
                tblList.add(eve);
                           
            }
     
            String query2 ="SELECT COUNT(attended) AS ATTEND "
                    + " FROM event_participation "
                    + "WHERE attended ='Yes' and event_id =? ";
            
            PreparedStatement pstmt = conn.prepareStatement(query2);
            pstmt.setInt(1, selection);
            ResultSet result2 = pstmt.executeQuery();
            
            if(result2.next()){
                 int count = result2.getInt("ATTEND");
                 attendcount.setText(Integer.toString(count));
            }
            
           stmt.close();
        }catch(SQLException e){
            e.printStackTrace();
        }
    loadeventsTable(tblList);
    }
    
    //---------------------------SELECT EVENTS(ACTION)--------------------------
    
    @FXML
    void selectEvent(ActionEvent event) {
        info.setText("");
        if (eventbox.getValue() == null) {
            return;
        }

        loadEvents();
    }
    
    //--------------------------CLICK ADD BUTTON(ACTION)------------------------
    
    @FXML
    void clickaddbtn(ActionEvent event) {
        info.setText("");
        if(eventselectbox.getValue() == null){
            info.setText("Select a event to add");
            return;
        }else if(membertext.getText().isEmpty()){
            info.setText("Required the member");
            return;
        }

        try {
            int eventid = eventselectbox.getValue().getId();
            String smem = membertext.getText();
            int memid = Integer.parseInt(smem.substring(1, 4));
            String status = statusbox.getValue();
            if(status==null){
                info.setText("Select the status");
                return;
            }
            boolean isActive = serchMember(memid,eventid);
            if(isActive==true){
                info.setText(smem+" already in this event");
                return;
            }
            
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "INSERT INTO event_participation "
                    + "(event_id,member_id,attended) VALUES(?,?,?)";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, eventid);
            stmt.setInt(2, memid);
            stmt.setString(3, status);
            
            int result = stmt.executeUpdate();

            if (result > 0) {
                System.out.println("Member registered successfully!");
                new Alert(Alert.AlertType.INFORMATION, 
                        "Member is added to list").show();
                clearForm();
            } else {
                System.out.println("Something went wrong!");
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
    
    //--------------Check the member alreday in the event or not----------------

    public boolean serchMember(int memid,int eventid) {
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM event_participation"
                    + " where event_id=? AND member_id=?";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, eventid);
            stmt.setInt(2, memid);
            ResultSet result = stmt.executeQuery();

            if (result.next()) {
                return true;

            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {

            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();

        }
        return false;

    }
    
    //-------------------------------CLEAR FORM---------------------------------
    
    private void clearForm(){
        //eventselectbox.cancelEdit();
        membertext.clear();
        info.setText("");
    }
    
    @FXML
    void clickclearbtn(ActionEvent event) {
         clearForm();
    }
   
    
}
