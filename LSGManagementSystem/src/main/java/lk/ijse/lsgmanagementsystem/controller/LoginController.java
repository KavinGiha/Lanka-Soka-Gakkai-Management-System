 package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import lk.ijse.lsgmanagementsystem.LSGManagementSystem;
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
    
    public static User loginuser;
    @FXML
    void clickSignButton(ActionEvent event) throws IOException {
        String inputUserName = getUserName.getText().trim();
        String inputPassword = getPassword.getText().trim();
        if(inputUserName.equals("Admin")&&inputPassword.equals("987")){
            Parent layoutfxml = LSGManagementSystem.LoadFxml("Layout");
            mainBorder.getChildren().setAll(layoutfxml);
            new Alert(Alert.AlertType.INFORMATION," Welcome back !").show();
        }else{
            new Alert(Alert.AlertType.WARNING, "INVALID Username or password").show();
        }
        

    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }
    
}
