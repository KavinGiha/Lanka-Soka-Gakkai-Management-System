package lk.ijse.lsgmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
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
import lk.ijse.lsgmanagementsystem.model.enums.Districts;
import lk.ijse.lsgmanagementsystem.model.enums.MemberCategory;
import lk.ijse.lsgmanagementsystem.model.enums.Status;
import lk.ijse.lsgmanagementsystem.model.table.DistrictTable;
import org.controlsfx.control.textfield.TextFields;

public class DistrictController implements Initializable {
    @FXML
    private Button assignedbtn;

    @FXML
    private Button clearbtn;

    @FXML
    private Label disLabel;

    @FXML
    private TableColumn<?, ?> districT;

    @FXML
    private TableView<DistrictTable> districtTabel;

    @FXML
    private TextField districtText;

    @FXML
    private TableColumn<?, ?> idT;

    @FXML
    private Label leaderLabel;

    @FXML
    private TableColumn<?, ?> leaderT;

    @FXML
    private TableColumn<?, ?> memberT;

    @FXML
    private ComboBox<String> memberbox;

    @FXML
    private TextField serachbar;

    @FXML
    private TableColumn<?, ?> statusT;

    @FXML
    private Button updatebtn;
    
    private int leadercount=0;
    private int membercount=0;
    
    ArrayList<MemberCategory> mlist = new ArrayList<>(Arrays.asList(MemberCategory.values()));
    ArrayList<Districts> dlist = new ArrayList<>(Arrays.asList(Districts.values()));
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        idT.setCellValueFactory(new PropertyValueFactory<>("id"));
        districT.setCellValueFactory(new PropertyValueFactory<>("distric"));
        leaderT.setCellValueFactory(new PropertyValueFactory<>("leader"));
        memberT.setCellValueFactory(new PropertyValueFactory<>("members"));
        statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
        loadDistrictTable();
        {
            statusT.setStyle("-fx-text-fill:#66CD00;");
        }
        ArrayList<Districts> dlist = new ArrayList<>(Arrays.asList(Districts.values()));
        TextFields.bindAutoCompletion(districtText, dlist);
        loadMemberComboBox();
        leaderLabel.setText(Integer.toString(leadercount));

    }
    private void loadDistrictTable() {
        List<DistrictTable> leaderlist = getAllLeaders();

        ObservableList<DistrictTable> oblist = FXCollections.observableArrayList(leaderlist);
        FilteredList<DistrictTable> filterdData = new FilteredList<>(oblist, b -> true);

        serachbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(leder -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (leder.getLeader().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (leder.getDistric().name().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (leder.getStatus().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });

        SortedList<DistrictTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(districtTabel.comparatorProperty());
        districtTabel.setItems(sortdata);

    }
    
    public void getavdistric(){
        String distric=districtText.getText().trim().toUpperCase();
        List<DistrictTable> memberList = getAllLeaders();
        
        String result ="NO";
        
        if(districtText.getText().isEmpty()||memberbox.getSelectionModel().isEmpty()){
                 new Alert(Alert.AlertType.INFORMATION, "Somethimg went wrong\n"
                 + "Please check!!").show();
                return;
        }
        String memid = memberbox.getSelectionModel().getSelectedItem();
        int id       = Integer.parseInt(memid.substring(0,1));
        String name  = memid.substring(4);
        
        for (DistrictTable le : memberList) {
            if (name.equals(le.getLeader())) {
                 result = "LEADER";
            }
            for (Districts dist : dlist) {
                if (dist.name().equals(distric) && distric.equals(le.getDistric().name())) {
                    result = "DIS";
                }
            }
        }
        if (result.equals("DIS")) {
            new Alert(Alert.AlertType.INFORMATION, "This Distric already has a Leader\n"
                    + "Select a right District").show();

        } else if (result.equals("LEADER")) {
            new Alert(Alert.AlertType.INFORMATION, "This Member already is a Leader\n"
                    + "Select a right District").show();

        } else if (result.equals("NO")) {
            insert(id);
        }

        
        
    }
    public List<DistrictTable> getAllLeaders() {
        List<DistrictTable> memberList = new ArrayList<DistrictTable>();

        try {

            Connection conn = DBConnection.getInstance().getconnection();

            String query = "SELECT * FROM member";

            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int cid = result.getInt("category_id");
                int did = result.getInt("district_id");
                String fullName = result.getString("full_name");
                String status = result.getString("status");

                if (status.equals(Status.ACTIVE.name())) {
                    for (Districts distric : dlist) {
                        if (distric.getIndex() == did) {
                            for (MemberCategory member1 : mlist) {
                                if (member1.getIndex() == cid && cid==1) {
                                    DistrictTable disleader= new DistrictTable(
                                            (String.format("D%03d", did)),
                                            fullName,
                                            distric,
                                            "Assigned");
                                    memberList.add(disleader);
                                    
                                    leadercount++;
                                    
                                }
                            }
                        }
                    }
                }
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

        return memberList;

    }
    private void loadMemberComboBox() {
        List<String> itemlist = new ArrayList<String>();
        ObservableList<String> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();

            String query = "SELECT * FROM member ORDER BY member_id DESC";

            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                String status = result.getString("status");
                int id = result.getInt("member_id");
                String name = result.getString("full_name");
                if (status.equals("ACTIVE")) {
                    itemlist.add(id+" - "+name);
                }

            }
            oblist.addAll(itemlist);
            memberbox.setItems(oblist);

            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

    }

    @FXML
    void clickAssignedbtn(ActionEvent event) {
       getavdistric();
        
      
       
    }
    public void insert(int id){
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "Update member set category_id= ? where member_id= ?";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, 1);
            stmt.setInt(2, id);
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                 new Alert(Alert.AlertType.INFORMATION, "Confirmed the leader ").show();
                 loadDistrictTable();
                 claerForm();
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went ").show();
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    void claerForm(){
        districtText.clear();
        memberbox.setValue(null);
    }
    @FXML
    void clickClearbtn(ActionEvent event) {
        claerForm();
    }

    @FXML
    void clickUpdatebtn(ActionEvent event) {

    }
    
    
}
