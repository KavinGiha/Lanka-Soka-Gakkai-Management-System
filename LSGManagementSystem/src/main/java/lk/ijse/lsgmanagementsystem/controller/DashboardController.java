package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

public class DashboardController implements Initializable{
    
    @FXML
    private Label date;
    
    void setLocalDate(ActionEvent action){
         LocalDate dates = LocalDate.now();
         date.setText(dates.toString());
         
    }
   
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        LocalDate dates = LocalDate.now();
        date.setText(dates.toString());
       //setLocalDate();
    }
    
    
}
