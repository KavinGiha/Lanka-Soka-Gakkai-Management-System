package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import lk.ijse.lsgmanagementsystem.LSGManagementSystem;
import lk.ijse.lsgmanagementsystem.model.User;

public class LayoutController implements Initializable{
    
    //-----------------------------BORDER AND ANCHOR PANE-----------------------
    
    @FXML
    private BorderPane layoutBorder;

    @FXML
    private AnchorPane dashboardPane;

    //---------------------------NAVIGATION BAR BUTTONS-------------------------
    
    @FXML
    private Button dashboardbtn;

    @FXML
    private Button memberbtn;
    
    @FXML
    private Button logOutbtn;
    
    @FXML
    private Button staffbtn;
   
    @FXML
    private Button eventbtn;
    
    @FXML
    private Button salebtn;
    
    @FXML
    private Button fundbtn;
    
    @FXML
    private Button backupbtn;
    
    @FXML
    private Button reportsBtn;
    
    private User user = null;
    
    private void customizeMenu(){
        
        user = LoginController.getLoginuser();
        if(user.getRole_id() == 2){
            reportsBtn.setVisible(false);
            staffbtn.setVisible(false);
            backupbtn.setVisible(false);
        }
    }
    @FXML
    void clickLogOutbtn(ActionEvent event) throws IOException {
         Parent salesfxml = LSGManagementSystem.LoadFxml("Login");
         layoutBorder.getChildren().setAll(salesfxml);
    }

    @FXML
    void clickMemberbtn(ActionEvent event) throws IOException {
        selectFxmlfile("Member");

    }

    @FXML
    void clickDashboardbtn(ActionEvent event) throws IOException {
         selectFxmlfile("DashBoard");
    }
    
    @FXML
    void clickStaffbtn(ActionEvent event) throws IOException{
         selectFxmlfile("Staff");
    }
    
    @FXML
    void clickEventbtn(ActionEvent event) throws IOException {
         selectFxmlfile("Event");
    }
    @FXML
    void clickparticipationbtn(ActionEvent event) throws IOException {
        selectFxmlfile("EventParticipation");
    }
    @FXML
    void clickStockitembtn(ActionEvent event) throws IOException {
         selectFxmlfile("StockItems");
    }
    
    @FXML
    void clickfundbtn(ActionEvent event) throws IOException {
        selectFxmlfile("Fund");
    }
    
    @FXML
    void clickPurchasebtn(ActionEvent event) throws IOException {
         selectFxmlfile("Purchases");
    }
    
    @FXML
    void clickSalebtn(ActionEvent event) throws IOException{
         selectFxmlfile("Sale");
    }
    @FXML
    void clickDistrictbtn(ActionEvent event) throws IOException {
        selectFxmlfile("District");
    }
    @FXML
    void clicksupplierbtn(ActionEvent event) throws IOException {
        selectFxmlfile("Supplier");
    }
    
    @FXML
    void clickReportBtn(ActionEvent event) throws IOException {
        selectFxmlfile("Reports");
    }
    
    @FXML
    void clickBackupbtn(ActionEvent event) throws IOException {
        selectFxmlfile("Backup");
    }

    
    void selectFxmlfile(String file) throws IOException{
        
        Parent salesfxml = LSGManagementSystem.LoadFxml(file);
        dashboardPane.getChildren().setAll(salesfxml);
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb){
        customizeMenu();
        try{
          selectFxmlfile("DashBoard");  
        }catch(IOException e){
            e.getMessage();
        }
       
    }
    
}
