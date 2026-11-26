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
import java.util.Optional;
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
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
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
    
    //------------------------------BUTTONS-------------------------------------
    
    @FXML
    private Button assignedbtn;

    @FXML
    private Button clearbtn;
    
    @FXML
    private Button updatebtn;
    
    //------------------------------LABELS--------------------------------------
    
    @FXML
    private Label info;
    
    @FXML
    private Label disLabel;
    
    @FXML
    private Label leaderLabel;

    //--------------------------------TABLE-------------------------------------
    
    @FXML
    private TableColumn<?, ?> districT;

    @FXML
    private TableView<DistrictTable> districtTabel;

    @FXML
    private TableColumn<?, ?> idT;

    @FXML
    private TableColumn<DistrictTable, String> statusT;

    @FXML
    private TableColumn<?, ?> leaderT;

    @FXML
    private TableColumn<?, ?> memberT;

    @FXML
    private ComboBox<String> memberbox;

    //------------------------------TEXTFIELDS----------------------------------
    
    @FXML
    private TextField districtText;
    
    @FXML
    private TextField serachbar;

    
    private int leadercount=0;
    private int membercount=0;
    
    ArrayList<MemberCategory> mlist = new ArrayList<>
        (Arrays.asList(MemberCategory.values()));
    ArrayList<Districts> dlist = new ArrayList<>
        (Arrays.asList(Districts.values()));
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        idT.setCellValueFactory(new PropertyValueFactory<>("id"));
        districT.setCellValueFactory(new PropertyValueFactory<>("dis"));
        leaderT.setCellValueFactory(new PropertyValueFactory<>("leader"));
        memberT.setCellValueFactory(new PropertyValueFactory<>("members"));
        statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
        loadDistrictTable();
        
        statusT.setCellFactory(column -> new TableCell<DistrictTable, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText("");
                    setStyle("");
                } else {
                    setText(status);
                    if (status.equals("Not assigned")) {
                        setStyle("-fx-text-fill:#F01E2C;");
                    } else {
                        setStyle("-fx-text-fill:#66CD00;");
                    }
                }
            }
        });
        getAllLeaders();
        ArrayList<Districts> dlist = new ArrayList<>
        (Arrays.asList(Districts.values()));
        TextFields.bindAutoCompletion(districtText, dlist);
        loadMemberComboBox();
        leaderLabel.setText(Integer.toString(leadercount));

    }
    
    //------------------------------LOAD TABLE----------------------------------
    
    private void loadDistrictTable() {
        //List<DistrictTable> leaderlist = getAllLeaders();
        List<DistrictTable> leaderlist = loaddistricts();

        ObservableList<DistrictTable> oblist = FXCollections.
                observableArrayList(leaderlist);
        FilteredList<DistrictTable> filterdData = new FilteredList<>
        (oblist, b -> true);

        serachbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(leder -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (leder.getLeader().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (leder.getDis().toLowerCase().indexOf(lowerCasefilter) != -1) {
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
    
    //---------------------------AVAILABLE DISTRICS-----------------------------
    
    public void getavdistric(){
        String distric=districtText.getText().trim().toUpperCase();
        List<DistrictTable> memberList = getAllLeaders();
        
        String result ="NO";
        
        if(districtText.getText().isEmpty()||memberbox.getSelectionModel().isEmpty()){
                info.setText("Somethimg went wrong Please check!");
                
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
                if (dist.name().equals(distric) && distric.equals
                (le.getDistric().name())) {
                    result = "DIS";
                }
            }
        }
        if (result.equals("DIS")) {
            info.setText("This Distric already has a Leader\n"
                    + "Select a right District");
            

        } else if (result.equals("LEADER")) {
            info.setText("This Member already a Leader\n");
            

        } else if (result.equals("NO")) {
            int disId = getdistrictid(distric);
            boolean isTrue = getIsValidMember(id,disId);
            if(isTrue){
                insert(id);
            }
            info.setText(name+" is not in "+distric);
        }

        
        
    }
    private boolean getIsValidMember(int memid,int disId){
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                           SELECT district_id 
                           FROM member 
                           WHERE member_id = ? AND district_id=?; 
                           """;

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, memid);
            stmt.setInt(2, disId);
            ResultSet result = stmt.executeQuery();

            if (result.next()) {
               return true;
            }
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    //---------------------------GET ALL LEADERS--------------------------------
    public List<DistrictTable> loaddistricts(){
        List<DistrictTable> leaderList = new ArrayList<DistrictTable>();
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                            SELECT d.district_name , d.district_id,
                            COALESCE(
                            	(SELECT m.full_name FROM member m INNER JOIN member_category mc
                            	ON m.category_id = mc.category_id WHERE m.district_id = d.district_id
                            	AND mc.category_name = 'LEADER'
                            	LIMIT 1),
                            	'Not assigned yet'
                            	)AS leader,
                            	(SELECT COUNT(*) FROM member m WHERE m.district_id = d.district_id
                            	)AS total_members
                            
                            	FROM districts d ORDER BY d.district_id;	
                            
                           """;

            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);
            
            while(result.next()){
                String district = result.getString("district_name");
                String leader = result.getString("leader");
                int districid = result.getInt("district_id");
                int count = result.getInt("total_members");
                
                DistrictTable dl= new DistrictTable();
                dl.setId(String.format("D%03d", districid));
                dl.setLeader(leader);
                dl.setMembers(count);
                dl.setDis(district);
                
                if(leader.equals("Not assigned yet")){
                    dl.setStatus("Not assigned");
                    leaderList.add(dl);
                }else{
                    dl.setStatus("Assigned");
                    leaderList.add(dl);
                }
                
                
            }
        }catch(SQLException e){
            e.printStackTrace();

        }
        return leaderList;
    }
    public List<DistrictTable> getAllLeaders() {
        List<DistrictTable> memberList = new ArrayList<DistrictTable>();

        try {

            Connection conn = DBConnection.getInstance().getconnection();

            String query = "SELECT * FROM member ";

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
    
    //----------------------------SET COMBO BOXES-------------------------------
    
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
    
    private int getdistrictid(String dis){
        int disId=0;
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                           SELECT district_id 
                           FROM districts 
                           WHERE district_name = ? 
                           """;
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, dis);            
            ResultSet result = stmt.executeQuery();

            if (result.next()) {
                disId = result.getInt("district_id");
            }
            stmt.close();

        }catch(SQLException e){
            e.printStackTrace();
        }
        return disId;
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
                 new Alert(Alert.AlertType.INFORMATION, 
                         "Confirmed the leader ").show();
                 loadDistrictTable();
                 claerForm();
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went ").show();
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    
    //-----------------------------CLEAR FORM-----------------------------------
    
    void claerForm(){
        districtText.clear();
        memberbox.setValue(null);
        info.setText("");
    }
    @FXML
    void clickClearbtn(ActionEvent event) {
        claerForm();
    }
    
    //----------------------------REMOVE LEADERS--------------------------------
    
    @FXML
    void clickUpdatebtn(ActionEvent event) {
        if(memberbox.getValue()==null||districtText.getText().isEmpty()){
            info.setText("Check the input Fields");
            return;
        }
        String member = memberbox.getValue();
        String district = districtText.getText();
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("You are trying to Remove  the leader\n " 
                + member + " FROM the " + district);
        Optional<ButtonType> res = alert.showAndWait();

        if (res.isEmpty()) {
            
            claerForm();
            
        }else if(res.get() == ButtonType.OK){
            
            String memid = member.substring(0, 1);
            int memberid = Integer.parseInt(memid);
            try {
                Connection conn = DBConnection.getInstance().getconnection();
                String query = "Update member set category_id= ? where member_id= ?";

                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, 3);
                stmt.setInt(2, memberid);
                int result = stmt.executeUpdate();

                if (result > 0) {
                    new Alert(Alert.AlertType.INFORMATION,
                            "Removed the leader FROM "+district).show();
                    loadDistrictTable();
                    claerForm();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Something went ").show();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
       
    }
    
    
    
}
