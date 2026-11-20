package lk.ijse.lsgmanagementsystem.controller;


import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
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
import lk.ijse.lsgmanagementsystem.model.User;
import lk.ijse.lsgmanagementsystem.model.enums.Roles;
import lk.ijse.lsgmanagementsystem.model.enums.Status;
import lk.ijse.lsgmanagementsystem.model.table.StaffTable;

public class StaffController implements Initializable{
    
    //--------------------------------------Text Field---------------------------------------
    @FXML
    private TextField addEmail;

    @FXML
    private TextField addFullname;

    @FXML
    private TextField addPassword;

    @FXML
    private TextField addUsername;
    
    @FXML
    private TextField searchbar;
    
    //--------------------------------------Buttons---------------------------------------

    @FXML
    private Button deactivebtn;

    @FXML
    private Button resetbtn;

    @FXML
    private Button saveAccountbtn;
    
    //------------------------------------------Table------------------------------------------------
    
    @FXML
    private TableView<User> staffTable;

    @FXML
    private TableColumn<User, String> tableEmail;

    @FXML
    private TableColumn<User, String> tableFullname;

    @FXML
    private TableColumn<User, String> tableId;

    @FXML
    private TableColumn<User, String> tableRole;

    @FXML
    private TableColumn<User, String> tableStatus;

    @FXML
    private TableColumn<User, String> tableUsername;
    
    //-----------------------------------------------Choice box--------------------------------------
    
    @FXML
    private ChoiceBox<Roles> rolebox;
    
    @FXML
    private ChoiceBox<Status> statusbox;
    
    @FXML
    private ComboBox<Integer> useridbox;
    //-----------------------------------------------Labels---------------------------------------
    @FXML
    private Label activeLabel;
    
    @FXML
    private Label deactiveLabel;
    
    @FXML
    private Label empoyeLabel;
    
    @FXML
    private Label datelabel;
   

    

    private int deactivec =0;
    private final String USER_EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private final String USER_NAME_REGEX = "^[A-Za-z]+(?:\\s+[A-Za-z]+)*$";
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tableId.setCellValueFactory(new PropertyValueFactory<>("user_id"));
        tableFullname.setCellValueFactory(new PropertyValueFactory<>("full_name"));
        tableUsername.setCellValueFactory(new PropertyValueFactory<>("user_name"));
        tableEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        tableRole.setCellValueFactory(new PropertyValueFactory<>("role_name"));
        tableStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        {
            tableStatus.setStyle("-fx-text-fill:#66CD00;");
        }
        
        loadstaffTable();
        setActiveDeactiveLabel();
        setChoiceBoxses();
        loadUserIdComboBox();
       
        datelabel.setText(LocalDate.now().toString());
        
        
 
    }
    void setChoiceBoxses(){
      
        rolebox.getItems().setAll(Roles.values());
        rolebox.setValue(Roles.STAFF);
        
        statusbox.getItems().addAll(Status.ACTIVE,Status.DEACTIVE);
        statusbox.setValue(Status.ACTIVE);
    }
    void setActiveDeactiveLabel(){
        int activecount =0;
        int dactivecount =deactivec;
        List<User> userlist = getAllUsers();
        for (User user : userlist) {
            if(user.getStatus()==Status.ACTIVE){
                activecount++;
            }
        }
        empoyeLabel.setText(Integer.toString(activecount+dactivecount));
        activeLabel.setText(Integer.toString(activecount));
        deactiveLabel.setText(Integer.toString(dactivecount));
        
    }
    
    private void loadstaffTable() {
        List<User> userlist = getAllUsers();

        ObservableList<User> oblist = FXCollections.observableArrayList(userlist);
        FilteredList<User> filterdData = new FilteredList<>(oblist, b -> true);

        searchbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(userss -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (userss.getFull_name().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (userss.getRole_name().name().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (userss.getUser_name().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });
        
        SortedList<User> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(staffTable.comparatorProperty());
        staffTable.setItems(sortdata);


    }
    private void sorted(){
        List<User> userlist = getAllUsers();

        ObservableList<User> oblist = FXCollections.observableArrayList(userlist);
        FilteredList<User> filterdData = new FilteredList<>(oblist,b-> true);
        
        searchbar.textProperty().addListener((Observable,oldValue,newValue)->{
            filterdData.setPredicate(userss-> {
                if(newValue == null || newValue.isEmpty()){
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if(userss.getFull_name().toLowerCase().indexOf(lowerCasefilter)!=-1){
                    return true;
                }else if(userss.getRole_name().name().toLowerCase().indexOf(lowerCasefilter)!=-1){
                    return true;
                }else if(userss.getUser_name().toLowerCase().indexOf(lowerCasefilter)!=-1){
                    return true;
                }else{
                    return false;
                }
                
            }); 
        });
        staffTable.setItems(filterdData);
        rolebox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            filterdData.setPredicate(userr -> {
                if (newValue == null || newValue == Roles.ADMIN) {
                    return true;
                }
                return userr.getRole_name().name().equalsIgnoreCase(newValue.name());
            });
        });
        
        
        SortedList<User> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(staffTable.comparatorProperty());
        staffTable.setItems(sortdata);

        
        
    }
    private void loadUserIdComboBox() {
        List<Integer> itemlist = new ArrayList<Integer>();
        ObservableList<Integer> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();

            String query = "SELECT * FROM users ORDER BY user_id DESC";

            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                String status =result.getString("status");
                int id = result.getInt("user_id");
                if(status.equals("ACTIVE")){
                    itemlist.add(id);
                }
                
            }
            oblist.addAll(itemlist);
            useridbox.setItems(oblist);

            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }
        
    }
    @FXML
    void selectUseridbox(ActionEvent event) {
        int id = useridbox.getSelectionModel().getSelectedItem();
        User user=searchUser(id);
        if(user!=null){
            addFullname.setText(user.getFull_name());
            addUsername.setText(user.getUser_name());
            rolebox.setValue(user.getRole_name());
            statusbox.setValue(user.getStatus());
            addEmail.setText(user.getEmail());

        }
    }
    
    private void sortchoice(){
        List<User> userlist = getAllUsers();

        ObservableList<User> oblist = FXCollections.observableArrayList(userlist);
        FilteredList<User> filterdData = new FilteredList<>(oblist, b -> true);
        
        staffTable.setItems(filterdData);
        rolebox.getSelectionModel().selectedItemProperty().addListener((observable,oldValue,newValue)->{
            filterdData.setPredicate(userr ->{
                if(newValue== null|| newValue==Roles.ADMIN){
                    return true;
                }
                return userr.getRole_name().name().equalsIgnoreCase(newValue.name());
            });
        });
    }
   
    
    
//                                ADD USERS
    
    @FXML
    void clickSavebtn(ActionEvent event){
        String fullname = addFullname.getText().trim();
        String username = addUsername.getText().trim();
        String password = addPassword.getText().trim();
        Roles  role     = rolebox.getValue();
        Status status   = statusbox.getValue();
        String email    = addEmail.getText().trim();
        
        if (!fullname.matches(USER_NAME_REGEX)) {
            new Alert(Alert.AlertType.WARNING, "Invalid Name").show();
        } else if (!email.matches(USER_EMAIL_REGEX)) {
            new Alert(Alert.AlertType.WARNING, "Invalid email").show();
        } else if (addPassword.getText().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Invalid Password").show();
        } else if (role.equals(Roles.STAFF.name())) {
            User user = new User(role.getIndex(), role, fullname, username, password, email);
            addUser(user);

        } else {
            User user = new User(role.getIndex(), role, fullname, username, password, email);
            addUser(user);
        }
        sorted();
        cleanForm();


    }
    
    
    public void addUser(User user) {

        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "INSERT INTO users (role_id,full_name,user_name,password,email,status) VALUES(?,?,?,?,?,?)";

            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setInt(1, user.getRole_id());
            stmt.setString(2, user.getFull_name());
            stmt.setString(3, user.getUser_name());
            stmt.setString(4, user.getPassword());
            stmt.setString(5, user.getEmail());
            stmt.setString(6, user.getStatus().name());
            int result = stmt.executeUpdate();

            if (result > 0) {
                new Alert(Alert.AlertType.INFORMATION, "User saved successfully!").show();
            } else {
                new Alert(Alert.AlertType.INFORMATION, "Something went wrong!").show();
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            System.out.println("Something went wrong!");

        }

    }
        
    //                         VIEW USERS

    public List<User> getAllUsers() {

        List<User> userList = new ArrayList<User>();

        try {

            Connection conn = DBConnection.getInstance().getconnection();

            String query = "SELECT * FROM users";

            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int id = result.getInt("user_id");
                int rid = result.getInt("role_id");
                String fullName = result.getString("full_name");
                String password = result.getString("password");
                String userName = result.getString("user_name");
                String email = result.getString("email");
                String status = result.getString("status");
                
                if(rid==1 && status.equals(Status.ACTIVE.name())){
                    User user = new User(rid,Roles.ADMIN, fullName,userName,password,  email);
                    user.setUser_id(id);
                    userList.add(user);
                }else if(rid==2 && status.equals(Status.ACTIVE.name())){
                    User user = new User(rid, Roles.STAFF, fullName, userName, password, email);
                    user.setUser_id(id);
                    userList.add(user);
                }else if(status.equals(Status.DEACTIVE.name())){
                    deactivec+=1;
                }
                
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

        return userList;

    }
    public void updateUser(User user) {

        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "Update users set full_name= ?, user_name= ?, status= ?, email= ? where user_id= ?";
           // String query1 = "Update customer set name=?, phone= ?, address=?, email=? where id=?";

            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, user.getFull_name());
            stmt.setString(2, user.getUser_name());
            stmt.setString(3, user.getStatus().name());
            stmt.setString(4, user.getEmail());
            stmt.setInt(5, user.getUser_id());
            int result = stmt.executeUpdate();

            if (result > 0) {
                if(user.getStatus().equals("ACTIVE")){
                    new Alert(Alert.AlertType.INFORMATION, "User Updated successfully!").show();
                }else if(user.getStatus()==Status.DEACTIVE){
                    new Alert(Alert.AlertType.INFORMATION, "User deactivated successfully!").show();
                }
            }else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong!!").show();
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");

        }

    }
    
   
    public User searchUser(int uid) {
        User user = null;
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM users where user_id=?";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, uid);
            ResultSet result = stmt.executeQuery();

            if (result.next()) {
                int id = result.getInt("user_id");
                int roleid = result.getInt("role_id");
                String fullName = result.getString("full_name");
                String password = result.getString("password");
                String userName = result.getString("user_name");
                String email = result.getString("email");
                String status = result.getString("status");
                
                if (roleid == 1 && status.equals(Status.ACTIVE.name())) {
                    user = new User(roleid, Roles.ADMIN, fullName, userName, password, email);
                    user.setUser_id(id);
                } else if (roleid == 2 && status.equals(Status.ACTIVE.name())) {
                    user = new User(roleid, Roles.STAFF, fullName, userName, password, email);
                    user.setUser_id(id);
                }


  
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {

            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();

        }
        return user;

    }
    private void cleanForm(){
        addFullname.clear();
        addUsername.clear();
        addPassword.clear();
        rolebox.setValue(Roles.STAFF);
        statusbox.setValue(Status.ACTIVE);
        addEmail.clear();
        //useridbox.setValue(Integer);
    }
    @FXML
    void clickDeactivebtn(ActionEvent event) {
        if(addFullname.getText().isBlank()&&addUsername.getText().isEmpty()){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }else{
            int id = useridbox.getSelectionModel().getSelectedItem();
            User user = searchUser(id);
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setContentText("You are trying to delete \nuser id "+user.getUser_id()+" - "+user.getFull_name());
            Optional<ButtonType> result = alert.showAndWait();
            
            if (result.isEmpty()) {
                  cleanForm();
            } else if (result.get() == ButtonType.OK) {
                
                user.deactiavte();
                updateUser(user);
                loadstaffTable();
            }
        }
       
       
        
    }
    
    @FXML
    void clickUpadtebtn(ActionEvent event) {
        if(addFullname.getText().isEmpty()||addEmail.getText().isEmpty()){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            return;
        }
        int id = useridbox.getSelectionModel().getSelectedItem();
        User user = searchUser(id);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Do you want to upadet \n "+user.getFull_name());
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isEmpty()) {

        } else if (result.get() == ButtonType.OK) {
            
            if (user != null) {
                String fullname = addFullname.getText().trim();
                String username = addUsername.getText().trim();
                Roles role = rolebox.getValue();
                Status status = statusbox.getValue();
                String email = addEmail.getText().trim();
                User updateuser=new User(id,role,fullname,username,email,status);
                updateUser(updateuser);
                loadstaffTable();
                cleanForm();
                
                
            }
        }
    }

   
    @FXML
    void clickresetbtn(ActionEvent event) {
        cleanForm();
    }

        
}
