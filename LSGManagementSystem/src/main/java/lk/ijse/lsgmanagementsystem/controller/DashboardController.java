package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import lk.ijse.lsgmanagementsystem.LSGManagementSystem;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.table.EventTable;
import lk.ijse.lsgmanagementsystem.model.table.LowstockTable;

public class DashboardController implements Initializable{
    
    //--------------------------------Buttons-----------------------------------
       
    @FXML
    private Button contributionbtn;

    @FXML
    private Button newsalebtn;

    @FXML
    private Button registermembtn;

    @FXML
    private Button shedulebtn;
    
    //-----------------------------Labels---------------------------------------
    
    @FXML
    private Label date;

    @FXML
    private Label Fund;

    @FXML
    private Label events;

    @FXML
    private Label stockitem;

    @FXML
    private Label totalmem;
    
    //--------------------------------Table-------------------------------------
    
    @FXML
    private TableColumn<?, ?> categoryT;

    @FXML
    private TableColumn<?, ?> itemT;

    @FXML
    private TableView<LowstockTable> lowStockTable;
    
    @FXML
    private TableColumn<?, ?> qtyT;
    
    @FXML
    private TableColumn<?, ?> supNomberT;
    
    //--------------------------------------------------------------------------
    
    @FXML
    private TableView<EventTable> evntTable;
    
    @FXML
    private TableColumn<?, ?> dateT;

    @FXML
    private TableColumn<?, ?> timeT;

    @FXML
    private TableColumn<?, ?> titleT;
    
    @FXML
    private TableColumn<?, ?> venueT;
    
    @FXML
    private BarChart<String, Integer> barchart;
    
    @FXML
    private AnchorPane dashboardAnchor;
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        itemT.setCellValueFactory(new PropertyValueFactory<>("item"));
        supNomberT.setCellValueFactory(new PropertyValueFactory<>("supplier"));
        qtyT.setCellValueFactory(new PropertyValueFactory<>("qty"));
        categoryT.setCellValueFactory(new PropertyValueFactory<>("category"));
        {
            qtyT.setStyle("-fx-text-fill:#F01E2C;");
        } 
        
        getEvents();
        loadupCommingEvents();
        setbarchart();
        setTable();
        
        setMemberCount();
        setTotalsales();
        setStockitems();
        setEvents();
        
        date.setText(LocalDate.now().toString());
    }
    
    //------------------SET QUICK ACTION BUTTON---------------------------------
    
    
    void selectFxmlfile(String file) throws IOException {

        Parent salesfxml = LSGManagementSystem.LoadFxml(file);
        dashboardAnchor.getChildren().setAll(salesfxml);
    }
    
    //-----------------------------QUICK ACTIONS--------------------------------
    @FXML
    void clickContributionbtn(ActionEvent event) throws IOException {
        selectFxmlfile("Fund");
    }

    @FXML
    void clickRegisterbtn(ActionEvent event) throws IOException {
        selectFxmlfile("Member");
    }

    @FXML
    void clickshedulebtn(ActionEvent event) throws IOException {
        selectFxmlfile("Event");
    }

    @FXML
    void newSalebtn(ActionEvent event) throws IOException {
        selectFxmlfile("Sale");
    }

    //-----------------------------BAR CHART------------------------------------
    
    private void setbarchart(){
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                            SELECT mc.category_name, COUNT(m.member_id) AS member_count
                            FROM member_category mc
                            LEFT JOIN member m ON mc.category_id=m.category_id
                            GROUP BY mc.category_id;
                           """;
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);
            
            XYChart.Series<String,Integer> series = new XYChart.Series<>();
            series.setName("Members");
            
            while(result.next()){
                String cate = result.getString("category_name");
                int count   = result.getInt("member_count");
                
                series.getData().add(new XYChart.Data<>(cate,count));
            }
            barchart.getData().add(series);
            
            stmt.close();
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    //------------------------------SET LABELS----------------------------------
    
    private void setMemberCount(){
        
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query =" SELECT COUNT(status) AS MEMcount "
                    + "FROM member "
                    + "WHERE status='ACTIVE'";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            if(result.next()){
                int count = result.getInt("MEMcount");
                totalmem.setText(Integer.toString(count));
            }
            stmt.close();
            
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    
    private void setTotalsales() {

        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT SUM(amount) AS TOTAL "
                    + "FROM fund_contribution ";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            if (result.next()) {
                double count = result.getDouble("TOTAL");
                Fund.setText(Double.toString(count));
            }
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void setStockitems() {

        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT SUM(quantity) AS QTY "
                    + "FROM stock_items ";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            if (result.next()) {
                int count = result.getInt("QTY");
                stockitem.setText(Integer.toString(count));
            }
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void setEvents(){
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT COUNT(event_id) AS EVENTS "
                    + "FROM events ";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            if (result.next()) {
                int count = result.getInt("EVENTS");
                events.setText(Integer.toString(count));
            }
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    //--------------------------------TABLE-------------------------------------
    private void setTable(){
        LowstockTable lowitem= null;
        List<LowstockTable> memberList = new ArrayList<LowstockTable>();
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                           SELECT i.item_name,i.quantity,c.category_name,s.contact 
                           FROM stock_items i
                           INNER JOIN stock_categories c 
                           ON i.category_id = c.category_id
                           INNER JOIN suppliers s 
                           ON i.supplier_id = s.supplier_id
                           WHERE i.quantity<10;
                           """;
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            while (result.next()) {
                String item = result.getString("item_name");
                int qty     = result.getInt("quantity");
                String cate = result.getString("category_name");
                String contact = result.getString("contact");
                
                lowitem = new LowstockTable(item,contact,qty,cate);
                memberList.add(lowitem);
            }
            
            ObservableList<LowstockTable> oblist = FXCollections.
                    observableArrayList(memberList);
            
            lowStockTable.setItems(oblist);
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
    }
    
    //---------------------------UPCOMMING EVENT TABLE--------------------------
    
    private void loadupCommingEvents() {

        dateT.setCellValueFactory(new PropertyValueFactory<>("event_date"));
        timeT.setCellValueFactory(new PropertyValueFactory<>("time"));
        titleT.setCellValueFactory(new PropertyValueFactory<>("title"));
        venueT.setCellValueFactory(new PropertyValueFactory<>("venue"));

        List<EventTable> eventlist = getEvents();
        
        ObservableList<EventTable> oblist = 
                FXCollections.observableArrayList(eventlist);
        
        evntTable.setItems(oblist);

    }

    private List<EventTable> getEvents() {
        List<EventTable> eventlist = new ArrayList<>();
        EventTable events = null;
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                            SELECT *
                            FROM events
                            WHERE event_date>=LAST_DAY(CURDATE())+INTERVAL 1 DAY
                            AND event_date<LAST_DAY
                           (CURDATE()+INTERVAL 1 MONTH)+INTERVAL 1 DAY;
                           """;
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);
            while (result.next()) {
                String title = result.getString("title");
                String stime = result.getString("start_time");
                String ltime = result.getString("end_time");
                String venue = result.getString("venue");
                Date date = result.getDate("event_date");

                String st = stime.substring(0, 5);
                String lt = ltime.substring(0, 5);
                events = new EventTable(title, date, venue, st + "-" + lt);
                eventlist.add(events);
            }
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return eventlist;
    }

    
    
}
