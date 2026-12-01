package lk.ijse.lsgmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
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
import lk.ijse.lsgmanagementsystem.model.Funds;
import lk.ijse.lsgmanagementsystem.model.table.FundTable;
import org.controlsfx.control.textfield.TextFields;


public class FundController implements Initializable{
    
    //-----------------------------FUND TABLE-----------------------------------
    
    @FXML
    private TableView<FundTable> fundTable;
    
    @FXML
    private TableColumn<?, ?> amountT;
    
    @FXML
    private TableColumn<?, ?> byT;
    
    @FXML
    private TableColumn<?, ?> dateT;  

    @FXML
    private TableColumn<?, ?> idT;

    @FXML
    private TableColumn<?, ?> memberT;
    
    @FXML
    private TableColumn<?, ?> typeT;
    
    //-----------------------------TEXT FIELDS----------------------------------
    
    @FXML
    private TextField memberText;
    
    @FXML
    private TextField amountText;

    @FXML
    private TextField searchbar;
    
    //-----------------------------COMBO BOX------------------------------------
    
    @FXML
    private ComboBox<String> methodbox;
    
    @FXML
    private ComboBox<String> useridbox;
    
    //------------------------------BUTTONS-------------------------------------
    
    @FXML
    private Button clearbtn;

    @FXML
    private Button savebtn;

    //-------------------------------LABELS-------------------------------------
    
    @FXML
    private Label info;
    
    @FXML
    private Label lastmonthamount;
    
    @FXML
    private Label amountlabel;
    
    @FXML
    private Label thismonthAmount;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        idT.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateT.setCellValueFactory(new PropertyValueFactory<>("date"));
        memberT.setCellValueFactory(new PropertyValueFactory<>("mem"));
        typeT.setCellValueFactory(new PropertyValueFactory<>("paymethod"));
        amountT.setCellValueFactory(new PropertyValueFactory<>("amount"));
        byT.setCellValueFactory(new PropertyValueFactory<>("user"));
        
        loadFundsTable();
        getThismonthFund();
        setTexts();
        userdata();
        setDayDonation();

    }
    
    //----------------------------SET DATA FIELDS-------------------------------
    
    public void setTexts(){
        List <String> memlist = new ArrayList<>();
        methodbox.getItems().addAll("Cash","Card","Check");
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM member";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            while(result.next()){
                int id = result.getInt("member_id");
                String name=result.getString("full_name");
                memlist.add(id+" - "+name);
            }
            stmt.close();
            TextFields.bindAutoCompletion(memberText, memlist);
            
        }catch(SQLException e){
            
        }
    }
    private void setDayDonation(){
        Date date = new Date();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String q="""
                     SELECT amount FROM fund_contribution AS AMOUNT WHERE date = ?;
                     """;
            
            PreparedStatement stmt = conn.prepareStatement(q);
            stmt.setDate(1,  new java.sql.Date(date.getTime()));             
            ResultSet result = stmt.executeQuery();

            while (result.next()) {
                double amount=result.getDouble("AMOUNT");
                
                amountlabel.setStyle("-fx-text-fill:#66CD00;");
                amountlabel.setText(Double.toString(amount));
                return;
                
            }
            amountlabel.setStyle("-fx-text-fill:#F01E2C;");
            amountlabel.setText("0.0");

            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void getlastmonthFund(){
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String qu = """
                   SELECT SUM(amount) as SUBAMOUNT
                   FROM fund_contribution
                   WHERE date>=DATE_SUB(DATE_FORMAT(CURDATE(),
                   '%Y-%m-01'),INTERVAL 0 MONTH)
                   AND date<DATE_FORMAT(CURDATE(),'%Y-%M-01');
                   """;

            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(qu);

            while (result.next()) {
                double amount = result.getDouble("SUBAMOUNT");
                System.out.println(amount);
                lastmonthamount.setText(Double.toString(amount));

            }

            stmt.close();

        }catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void getThismonthFund() {
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String qu = """
                        SELECT SUM(amount) as SUBAMOUNT
                        FROM fund_contribution
                        WHERE date >= DATE_FORMAT(CURDATE(),'%Y-%m-01')
                        AND date < DATE_ADD(DATE_FORMAT(CURDATE(),
                        '%Y-%m-01'),INTERVAL 1 MONTH);
              
                        """;

            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(qu);

            if (result.next()) {
                double amount = result.getDouble("SUBAMOUNT");
                thismonthAmount.setText(Double.toString(amount));

            }

            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void userdata(){
        List<String> userList = new ArrayList<>();
        ObservableList<String> oblist = FXCollections.observableArrayList();
        try {
            
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM users";
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);
            
            while (result.next()) {
                int id = result.getInt("user_id");
                String name = result.getString("full_name");
                userList.add(id + " - " + name);
            }
            
            oblist.addAll(userList);
            useridbox.setItems(oblist);
            stmt.close();

        } catch (SQLException e) {

        }
    }
    
    //-----------------------------CLEAR FORM-----------------------------------
   
    private void clearForm(){
        memberText.clear();
        amountText.clear();
        useridbox.setValue(null);
        methodbox.setValue(null);
        info.setText("");
        
    }
    @FXML
    void clickclearbtn(ActionEvent event) {
        clearForm();
    }
    
    //--------------------------LOAD FUND TABLE---------------------------------
    
    private void loadFundsTable() {
        
        List<FundTable> leaderlist = getallFunds();
        ObservableList<FundTable> oblist = 
                FXCollections.observableArrayList(leaderlist);
        
        FilteredList<FundTable> filterdData = 
                new FilteredList<>(oblist, b -> true);

        searchbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(supp -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (supp.getMem().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (supp.getUser().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (supp.getPaymethod().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });

        SortedList<FundTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(fundTable.comparatorProperty());
        fundTable.setItems(sortdata);

    }
    private List<FundTable> getallFunds(){
        
        List<FundTable> fundlis = new ArrayList<FundTable>();
        FundTable ca = null;
        
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                           SELECT f.contribution_id,f.amount,f.date,f.payment_method,
                           m.full_name,u.full_name
                           FROM fund_contribution f
                           INNER JOIN member m ON f.member_id = m.member_id
                           INNER JOIN users u ON f.user_id = u.user_id;
                           """;
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);
            
            while(result.next()){
                
                int id = result.getInt("contribution_id");
                double amount = result.getDouble("amount");
                String date = result.getString("date");
                String method = result.getString("payment_method");
                String memname = result.getString("full_name");
                String uname = result.getString("full_name");
                ca = new FundTable(
                        "F00"+id,
                        memname,
                        uname,
                        amount,
                        date,
                        method);
                fundlis.add(ca);
            }
          
            stmt.close();
        }catch(SQLException e){
            e.printStackTrace();
        } 
        return fundlis;  
    }
    //-----------------------------SAVE BUTTON----------------------------------
    
    @FXML
    void clicksavebtn(ActionEvent event) {
        
        if(memberText.getText().isEmpty()||amountText.getText().isEmpty()){
            info.setText("Missing some details");
            return;
        }else if(methodbox.getValue()==null||useridbox.getValue()==null){
            info.setText("Fill the data input fields");
            return;
        }
        String mem   = memberText.getText();
        String method= methodbox.getValue();
        String amo   = amountText.getText().trim();
        String use   = useridbox.getValue();
        Date date    = new Date();
        try{
           
            String memid = mem.substring(0, 1);
            String useid = use.substring(0, 1);
            
            double amount = Double.parseDouble(amo);
            if(amount<=0){
                info.setText("Amount cannot be 0.0");
                return;
            }

            Funds fund = new Funds(
                    Integer.parseInt(memid),
                    Integer.parseInt(useid),
                    amount,
                    date,
                    method);
            
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "INSERT INTO fund_contribution"
                    + "(member_id,user_id,amount,date,payment_method) "
                    + "VALUES(?,?,?,?,?)";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, fund.getMemid());
            stmt.setInt(2, fund.getUserid());
            stmt.setDouble(3, fund.getAmount());
            stmt.setDate(4, new java.sql.Date(fund.getDate().getTime()));
            stmt.setString(5, fund.getPaymethod());
            
            int result = stmt.executeUpdate();
            
            if(result>0){
                new Alert(Alert.AlertType.INFORMATION, 
                        "Fund Collected to the database").show();
                clearForm();
                loadFundsTable();
            }else{
                new Alert(Alert.AlertType.WARNING, 
                        "Something went wrong").show();
            }
            stmt.close();
        }catch(SQLException e){
            e.printStackTrace();
        
        }catch(NumberFormatException e){
            info.setText("Check the donation amount");
        }
    }
   
   
    
}
