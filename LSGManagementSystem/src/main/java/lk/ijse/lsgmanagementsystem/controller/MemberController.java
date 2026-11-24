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
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.Member;
import lk.ijse.lsgmanagementsystem.model.enums.Districts;
import lk.ijse.lsgmanagementsystem.model.enums.MemberCategory;
import lk.ijse.lsgmanagementsystem.model.enums.Status;
import lk.ijse.lsgmanagementsystem.model.table.MemberTable;

public class MemberController implements Initializable{

    //-----------------------------CHOICE BOX-----------------------------------
    
    @FXML
    private ComboBox<Districts> alldistrictCombo;

    @FXML
    private ComboBox<MemberCategory> membersCombo;

    @FXML
    private ChoiceBox<MemberCategory> categorybox;

    @FXML
    private ChoiceBox<Districts> districtsbox;
    
    @FXML
    private ChoiceBox<Status> statusbox;
    
    @FXML
    private ComboBox<Integer> idbox;

    
    //-----------------------------TEXT FIELDS----------------------------------
    
    @FXML
    private TextField addresstext;
    
    @FXML
    private TextField emailtext;

    @FXML
    private TextField fullnametext;

    @FXML
    private TextField mobiletext;
    
    @FXML
    private TextField searchbar;

    //-----------------------------TABLE ITEMS----------------------------------
    
    @FXML
    private TableColumn<MemberTable, String> nameT;

    @FXML
    private TableColumn<MemberTable, Integer> idT;

    @FXML
    private TableColumn<MemberTable, Date> joinedT;

    @FXML
    private TableView<MemberTable> memberTable;

    @FXML
    private TableColumn<MemberTable, String> mobileT;
    
    @FXML
    private TableColumn<MemberTable, String> statusT;

    //--------------------------------LABELS------------------------------------
    
    @FXML
    private Label membercount;
    
    @FXML
    private Label info;
    
    @FXML
    private Button registerbtn;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        idT.setCellValueFactory(new PropertyValueFactory<>("member_id"));
        nameT.setCellValueFactory(new PropertyValueFactory<>("full_name"));
        mobileT.setCellValueFactory(new PropertyValueFactory<>("phone"));
        joinedT.setCellValueFactory(new PropertyValueFactory<>("joined_date"));
        statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
        sorted();
        {
            statusT.setStyle("-fx-text-fill:#66CD00;");
        }
        setLabels();
        setChoiceBox();
        loadMemberidBox();
        
    }
    
    //----------------------RESET AND CLEAR FORM--------------------------------
    @FXML
    void clickResetbtn(ActionEvent event) {
        clearForm();
        registerbtn.setDisable(false);
    }
    private void clearForm(){
        fullnametext.clear();
        categorybox.setValue(MemberCategory.TEMPORY);
        mobiletext.clear();
        districtsbox.setValue(Districts.COLOMBO);
        addresstext.clear();
        emailtext.clear();
        statusbox.setValue(Status.ACTIVE);
        info.setText("");
        registerbtn.setDisable(false);
    }
    
    //--------------------------SET ACTIVE LABELS-------------------------------
    void setLabels() {
        int activecount = 0;
        List<Member> memberlist = getAllMembers();
        for (Member member : memberlist) {
            if (member.getStatus() == Status.ACTIVE) {
                activecount++;
            } 
        }
        membercount.setText(Integer.toString(activecount));
    }
    
    //-------------------------------REGEX--------------------------------------
    
    private final String NAME_REGEX = "^[A-Za-z]+(?:\\s+[A-Za-z]+)*$";
    private final String PHONE_REGEX = "^(?:(?:\\+94|0094|94)[\\s.-]?"
            + "(?:0)?[1-9]\\d{8}|0(?:[1-9]\\d{8}))$";
     
    //-----------------------------------ADD MEMBER-----------------------------
  
    @FXML
    void clickRegisterbtn(ActionEvent event) {

        String name =fullnametext.getText().trim();
        MemberCategory category = categorybox.getValue();
        String number=mobiletext.getText();
        Districts district=districtsbox.getSelectionModel().getSelectedItem();
        String address=addresstext.getText();
        String email=emailtext.getText();
        Status status = statusbox.getSelectionModel().getSelectedItem();
        Date date=new Date();
        
        if(fullnametext.getText().isEmpty()|| !name.matches(NAME_REGEX)){
            info.setText("Double check the Name!");
           
        }else if(mobiletext.getText().isEmpty()|| !number.matches(PHONE_REGEX)){
            info.setText("Invalid phone number");
           
        }else{
            Member newMember = new Member(category,
                    district,
                    name,
                    number,
                    email,
                    address,
                    date,
                    status);
            addMember(newMember);
             clearForm();
        }
        
        sorted();
       
    }
    public void addMember(Member member) {

        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "INSERT INTO member (category_id,district_id,"
                    + "full_name,phone,email,address,joined_date,status) "
                    + "VALUES(?,?,?,?,?,?,?,?)";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, member.getCategory().getIndex());
            stmt.setInt(2, member.getDistrict().getIndex());
            stmt.setString(3, member.getFull_name());
            stmt.setString(4, member.getPhone());
            stmt.setString(5, member.getEmail());
            stmt.setString(6, member.getAddress());
            stmt.setDate(7, new java.sql.Date(member.getJoined_date().getTime()));
            stmt.setString(8, member.getStatus().name());
            int result = stmt.executeUpdate();

            if (result > 0) {
                System.out.println("Member registered successfully!");
                new Alert(Alert.AlertType.INFORMATION, 
                        "Member registered successfully!").show();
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
    
    //--------------------------GET AND SHOW MEMBER TABLE-----------------------
    
    private void sorted() {
        List<Member> memberlist = getAllMembers();
        List<MemberTable> memberoblis = new ArrayList<MemberTable>();
        for (Member mem : memberlist) {
            MemberTable custbl = new MemberTable(
                    mem.getMember_id(),
                    mem.getCategory(),
                    mem.getDistrict(),
                    mem.getFull_name(),
                    mem.getPhone(),
                    mem.getJoined_date(),
                    mem.getStatus()
            );
            memberoblis.add(custbl);
        }

        ObservableList<MemberTable> oblist = FXCollections.
                observableArrayList(memberoblis);
        
        FilteredList<MemberTable> filterdData =
                new FilteredList<>(oblist, b -> true);

        searchbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(userss -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (userss.getFull_name().toLowerCase().
                        indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (userss.getPhone().toLowerCase().
                        indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (userss.getJoined_date().toString().toLowerCase().
                        indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });
        memberTable.setItems(filterdData);
        alldistrictCombo.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
            filterdData.setPredicate(userr -> {
                if (newValue == null || newValue == Districts.ALL) {
                    return true;
                }
                return userr.getDistrict().name().equalsIgnoreCase(newValue.name());
            });
        });
        membersCombo.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
            filterdData.setPredicate(use -> {
                if (newValue == null || newValue == MemberCategory.ALL) {
                    return true;
                }
                return use.getCategory().name().equalsIgnoreCase(newValue.name());
            });
        });

        SortedList<MemberTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(memberTable.comparatorProperty());
        memberTable.setItems(sortdata);

    }
    
    public List<Member> getAllMembers() {
        Member member=null;
        List<Member> memberList = new ArrayList<Member>();
        
        ArrayList<MemberCategory> list = new ArrayList<>
        (Arrays.asList(MemberCategory.values()));
        
        ArrayList<Districts> dlist = new ArrayList<>
        (Arrays.asList(Districts.values()));
        
        try {

            Connection conn = DBConnection.getInstance().getconnection();

            String query = "SELECT * FROM member";

            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int id = result.getInt("member_id");
                int cid = result.getInt("category_id");
                int did = result.getInt("district_id");
                String fullName = result.getString("full_name");
                String phone = result.getString("phone");
                String email = result.getString("email");
                String address = result.getString("address");
                Date joindate = result.getDate("joined_date");
                String status = result.getString("status");

                if(status.equals(Status.ACTIVE.name())){
                    for (Districts districts : dlist) {
                        if(districts.getIndex()==did){
                            for (MemberCategory member1 : list) {
                                if (member1.getIndex() == cid) {
                                    member = new Member(member1, districts, 
                                            fullName, phone, email, address,
                                            joindate, Status.ACTIVE);
                                    member.setMember_id(id);
                                    memberList.add(member);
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
    
    //------------------------------SEARCH MEMBER-------------------------------
    
    public Member searchMember(int mid) {
        Member mem = null;

        ArrayList<MemberCategory> list = new ArrayList<>
        (Arrays.asList(MemberCategory.values()));
        
        ArrayList<Districts> dlist = new ArrayList<>
        (Arrays.asList(Districts.values()));
        
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM member where member_id=?";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, mid);
            ResultSet result = stmt.executeQuery();

            if (result.next()) {
                int id = result.getInt("member_id");
                int cid = result.getInt("category_id");
                int did = result.getInt("district_id");
                String fullName = result.getString("full_name");
                String phone = result.getString("phone");
                String address = result.getString("address");
                String email = result.getString("email");
                String status = result.getString("status");
                Date date = result.getDate("joined_date");

                if (status.equals(Status.ACTIVE.name())) {
                    for (Districts districts : dlist) {
                        if (districts.getIndex() == did) {
                            for (MemberCategory member1 : list) {
                                if (member1.getIndex() == cid) {
                                    mem = new Member(member1, 
                                            districts,fullName,
                                            phone, email, address,
                                            date, Status.ACTIVE
                                    );
                                    mem.setMember_id(id);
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
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();

        }
        return mem;

    }
    
    //-----------------------------UPDATE MEMBER--------------------------------
    
    public void updateMember(Member mem) {

        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "Update member set full_name= ?, phone= ?, status= ?,"
                    + "address=?,category_id=?,district_id=?, email= ? "
                    + "where member_id= ?";
          

            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, mem.getFull_name());
            stmt.setString(2, mem.getPhone());
            stmt.setString(3, mem.getStatus().name());
            stmt.setString(4, mem.getAddress());
            stmt.setInt(5, mem.getCategory().getIndex());
            stmt.setInt(6, mem.getDistrict().getIndex());
            stmt.setString(7, mem.getEmail());
            stmt.setInt(8,mem.getMember_id());
            int result = stmt.executeUpdate();

            if (result > 0) {
                new Alert(Alert.AlertType.INFORMATION, 
                        "Member Updated successfully!").show();
            } else {
                new Alert(Alert.AlertType.ERROR, 
                        "Something went wrong!!").show();
                
            }
            

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");

        }

    }

    
    @FXML
    void clickUpdatebtn(ActionEvent event) {
        
        registerbtn.setDisable(true);
        if (fullnametext.getText().isEmpty() || emailtext.getText().isEmpty()) {
            info.setText("Something went wrong!");
            //new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            registerbtn.setDisable(false);
            return;
        }
        
        int id = idbox.getSelectionModel().getSelectedItem();
        Member mem = searchMember(id);
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Do you want to update \n " + mem.getFull_name());
        Optional<ButtonType> result = alert.showAndWait();
        
        if (result.isEmpty()) {

        } else if (result.get() == ButtonType.OK) {

            if (mem != null) {
               
                String name = fullnametext.getText().trim();
                MemberCategory category = categorybox.getValue();
                String number = mobiletext.getText();
                
                Districts district = districtsbox.
                        getSelectionModel().getSelectedItem();
                
                String address = addresstext.getText();
                String email = emailtext.getText();
                
                Status status = statusbox.
                        getSelectionModel().getSelectedItem();
                
                if (fullnametext.getText().isEmpty() &&
                        !name.matches(NAME_REGEX)) {
                    info.setText("Double check the Name!");
                    
                } else if (mobiletext.getText().isEmpty() &&
                        !number.matches(PHONE_REGEX)) {
                    info.setText("Invalid phone number");
                } else {
                    Member newMember = new Member(
                            category,
                            district,
                            name,
                            number,
                            email,
                            address,
                            status,
                            id);
                    
                    updateMember(newMember);
                }
            }
        } 
        sorted();
        clearForm();
    }
    
    //---------------------------LOAD MEMBERS TO THE COMBO BOX------------------
    
    private void loadMemberidBox() {
        List<Integer> memlist = new ArrayList<Integer>();
        ObservableList<Integer> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();

            String query = "SELECT * FROM member ORDER BY member_id DESC";

            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                String status = result.getString("status");
                int id = result.getInt("member_id");
                String name = result.getString("full_name");
                if(status.equals("ACTIVE")){
                    memlist.add(id);
                }
                

            }
            oblist.addAll(memlist);
            idbox.setItems(oblist);

            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

    }
    
    //------------------------------CLICK DELETE BUTTON-------------------------
    
    @FXML
    void clickDeletebtn(ActionEvent event) {
       
        if(idbox.getValue()==null){
            info.setText("Please selet a member to delete");
            return;
        }
        int id = idbox.getSelectionModel().getSelectedItem();
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Do you want to Delete \n" +fullnametext.getText());
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isEmpty()) {

        } else if (result.get() == ButtonType.OK) {
            try {
                Connection conn = DBConnection.getInstance().getconnection();
                String query = "Update member set status= ? where member_id= ?";
                PreparedStatement stmt = conn.prepareStatement(query);

                stmt.setString(1, "DEACTIVE");
                stmt.setInt(1, id);
                int results = stmt.executeUpdate();
                if(results>0){
                    new Alert(Alert.AlertType.INFORMATION, 
                            "Member Deleted successfully!").show();
                }else{
                    new Alert(Alert.AlertType.INFORMATION, 
                            "Something went wrong").show();
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
         
    }
    
    //----------------------------SELECT ID BOX TO UPDATE-----------------------
    
    @FXML
    void selectidbox(ActionEvent event) {
        registerbtn.setDisable(true);
        int id = idbox.getSelectionModel().getSelectedItem();
        Member mem=searchMember(id);
        fullnametext.setText(mem.getFull_name());
        emailtext.setText(mem.getEmail());
        categorybox.setValue(mem.getCategory());
        mobiletext.setText(mem.getPhone());
        addresstext.setText(mem.getAddress());  
        
    }

    //--------------------------SET CHOICE BOXES--------------------------------
    
    void setChoiceBox(){
        alldistrictCombo.getItems().addAll(Districts.values());
        alldistrictCombo.setValue(Districts.ALL);
        
        membersCombo.getItems().addAll(MemberCategory.values());
        membersCombo.setValue(MemberCategory.ALL);
        
        statusbox.getItems().add(Status.ACTIVE);
        statusbox.setValue(Status.ACTIVE);
        
        categorybox.getItems().setAll(MemberCategory.values());
        categorybox.setValue(MemberCategory.TEMPORY);
        districtsbox.getItems().addAll(Districts.values());
        districtsbox.setValue(Districts.COLOMBO);
        
    }
    
}
