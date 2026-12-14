 package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import lk.ijse.lsgmanagementsystem.LSGManagementSystem;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.User;


public class LoginController implements Initializable{
  
    
    @FXML
    private PasswordField getPassword;

    @FXML
    private TextField getUserName;

    @FXML
    private BorderPane mainBorder;

    @FXML
    private Button signbtn;
    
    @FXML
    private Label info;
    
    //-----------------------------SET LOGIN USER-------------------------------
  
    public static User loginuser;

    public  static User getLoginuser() {
        return loginuser;
    }
     
    //--------------------------CLICK SIGN IN BUTTON----------------------------
    
    @FXML
    void clickSignButton(ActionEvent event) throws IOException {
       
        String inputUserName = getUserName.getText().trim();
        String inputPassword = getPassword.getText().trim();
        
        if (getUserName.getText().isEmpty()||getPassword.getText().isEmpty()) {
            info.setText("Username & password required");
            return;
        }
        boolean result = checkUser(inputUserName,inputPassword);
        if(result == true){
            
            Parent layoutfxml = LSGManagementSystem.LoadFxml("Layout");
            mainBorder.getChildren().setAll(layoutfxml);
            
        }else{
           info.setText("INVALID Username or password");
        }
        

    }
    
    //---------------------------VALIDATE THE LOGIN USER------------------------
    
    public boolean checkUser(String uname,String pass){
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM users ";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            while(result.next()){
                int id = result.getInt("user_id");
                String username = result.getString("user_name");
                String password = result.getString("password");
                String name = result.getString("full_name");
                int roleId = result.getInt("role_id");
                
                if(username.equals(uname) && password.equals(pass)){
                    loginuser = new User();
                    loginuser.setUser_id(id);
                    loginuser.setUser_name(username);
                    loginuser.setPassword(password);
                    loginuser.setFull_name(name);
                    loginuser.setRole_id(roleId);
                    return true;
                }
            }
            stmt.close();
        }catch(SQLException e){
            e.printStackTrace();
        }
        return false;
            
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }
    
}
