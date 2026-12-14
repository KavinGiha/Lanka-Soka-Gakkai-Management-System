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
    
    @FXML
    private TableColumn<MemberTable, String> emailT;

    //--------------------------------LABELS------------------------------------
    
    @FXML
    private Label membercount;
    
    @FXML
    private Label info;
    
    @FXML
    private Button registerbtn;
    
    private int selectMemId = 0;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        clickOnAction();
        idT.setCellValueFactory(new PropertyValueFactory<>("memberId"));
        nameT.setCellValueFactory(new PropertyValueFactory<>("full_name"));
        mobileT.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailT.setCellValueFactory(new PropertyValueFactory<>("email"));
        joinedT.setCellValueFactory(new PropertyValueFactory<>("joined_date"));
        statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
        sorted();
        {
            statusT.setStyle("-fx-text-fill:#66CD00;");
        }
        setLabels();
        setChoiceBox();
        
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
        selectMemId=0;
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
        List<MemberTable> memberoblis = new ArrayList<>();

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

            custbl.setMemberId(String.format("M%03d", mem.getMember_id()));
            custbl.setAddress(mem.getAddress());
            custbl.setEmail(mem.getEmail());

            memberoblis.add(custbl);
        }

        ObservableList<MemberTable> oblist
                = FXCollections.observableArrayList(memberoblis);

        FilteredList<MemberTable> filterdData
                = new FilteredList<>(oblist, b -> true);

        // Combined filtering method
        Runnable updateFilter = () -> {

            String searchText = searchbar.getText() == null
                    ? ""
                    : searchbar.getText().toLowerCase().trim();

            Districts selectedDistrict
                    = alldistrictCombo.getSelectionModel().getSelectedItem();

            MemberCategory selectedCategory
                    = membersCombo.getSelectionModel().getSelectedItem();

            filterdData.setPredicate(member -> {

                boolean matchesSearch = searchText.isEmpty()
                        || member.getFull_name().toLowerCase().contains(searchText)
                        || member.getPhone().toLowerCase().contains(searchText)
                        || member.getJoined_date().toString().toLowerCase().contains(searchText);

                boolean matchesDistrict
                        = selectedDistrict == null
                        || selectedDistrict == Districts.ALL
                        || member.getDistrict() == selectedDistrict;

                boolean matchesCategory
                        = selectedCategory == null
                        || selectedCategory == MemberCategory.ALL
                        || member.getCategory() == selectedCategory;

                return matchesSearch && matchesDistrict && matchesCategory;
            });
        };

        searchbar.textProperty().addListener(
                (observable, oldValue, newValue) -> updateFilter.run()
        );

        alldistrictCombo.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateFilter.run()
        );

        membersCombo.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateFilter.run()
        );

        SortedList<MemberTable> sortdata = new SortedList<>(filterdData);

        sortdata.comparatorProperty().bind(
                memberTable.comparatorProperty()
        );

        memberTable.setItems(sortdata);

        updateFilter.run();
    }

    private void clickOnAction(){
        
        memberTable.setOnMouseClicked(mem ->{
            if(mem.getClickCount()==2){
                registerbtn.setDisable(true);
                
                MemberTable clickmem = memberTable.getSelectionModel().getSelectedItem();
                selectMemId = clickmem.getMember_id();
                
                fullnametext.setText(clickmem.getFull_name());
                emailtext.setText(clickmem.getEmail());
                categorybox.setValue(clickmem.getCategory());
                mobiletext.setText(clickmem.getPhone());
                addresstext.setText(clickmem.getAddress());
                districtsbox.setValue(clickmem.getDistrict());
            }
            
        });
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
           
            registerbtn.setDisable(false);
            return;
        }
        if(selectMemId==0){
            info.setText("Please select member to update ");
            return;
        }
        
        Member mem = searchMember(selectMemId);
        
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
                } else if(selectMemId!=0){
                    Member newMember = new Member(
                            category,
                            district,
                            name,
                            number,
                            email,
                            address,
                            status,
                            selectMemId);
                    
                    updateMember(newMember);
                }else{
                    System.out.println("Something Went wrong");
                }
            }
        } 
        sorted();
        clearForm();
    }
    
    
    //------------------------------CLICK DELETE BUTTON-------------------------
    
    @FXML
    void clickDeletebtn(ActionEvent event) {
       
        if( selectMemId==0){
            info.setText("Please selet a member to delete");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Do you want to Delete \n" +fullnametext.getText());
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isEmpty()) {

        } else if (result.get() == ButtonType.OK ) {
            try {
                Connection conn = DBConnection.getInstance().getconnection();
                String query = "Update member set status= ? where member_id= ?";
                PreparedStatement stmt = conn.prepareStatement(query);

                stmt.setString(1, "DEACTIVE");
                stmt.setInt(1, selectMemId);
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
        }else{
            info.setText("Please selet a member to delete");
        }
        
         
    }
    
    //----------------------------SELECT ID BOX TO UPDATE-----------------------
    
    @FXML
    void selectidbox(ActionEvent event) {
       
        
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
