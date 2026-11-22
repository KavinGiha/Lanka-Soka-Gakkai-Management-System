package lk.ijse.lsgmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
import lk.ijse.lsgmanagementsystem.model.Supplier;
import lk.ijse.lsgmanagementsystem.model.enums.Status;
import lk.ijse.lsgmanagementsystem.model.table.SupplierTable;
import org.controlsfx.control.textfield.TextFields;

public class SuppliersController implements Initializable{
    
    @FXML
    private Label activesup;

    @FXML
    private Button addsupplierbtn;

    @FXML
    private TableColumn<?, ?> categoryT;

    @FXML
    private TextField categorytext;

    @FXML
    private Button clearbtn;

    @FXML
    private TableColumn<?, ?> contacT;

    @FXML
    private Button deletebtn;

    @FXML
    private Label deletedsup;

    @FXML
    private TableColumn<?, ?> emailT;

    @FXML
    private TextField emailtext;

    @FXML
    private TableColumn<?, ?> idT;

    @FXML
    private ComboBox<String> idbox;

    @FXML
    private TableColumn<?, ?> nameT;

    @FXML
    private TextField nametext;

    @FXML
    private TextField phonetext;

    @FXML
    private TextField searchbar;

    @FXML
    private TableColumn<?, ?> statusT;

    @FXML
    private ChoiceBox<Status> statusbox;

    @FXML
    private TableView<SupplierTable> supplierTable;

    @FXML
    private Button updatebtn;
    
    @FXML
    private Label info;
    
    int acount;
    int dcount;

    private final String NAME_REGEX = "^[A-Za-z]+(?:\\s+[A-Za-z]+)*$";
    private final String PHONE_REGEX = "^(?:(?:\\+94|0094|94)[\\s.-]?(?:0)?[1-9]\\d{8}|0(?:[1-9]\\d{8}))$";
    private final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        idT.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameT.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryT.setCellValueFactory(new PropertyValueFactory<>("category"));
        contacT.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailT.setCellValueFactory(new PropertyValueFactory<>("email"));
        statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
        loadSupplierTable();
        {
            statusT.setStyle("-fx-text-fill:#66CD00;");
        }
        suggest();
        loadsupplieridBox();
        setlabels();
        statusbox.getItems().addAll(Status.ACTIVE);
        statusbox.setValue(Status.ACTIVE);
        
    }
    
    private void loadSupplierTable() {
        List<SupplierTable> leaderlist = getAllSuppliers();
        ObservableList<SupplierTable> oblist = FXCollections.observableArrayList(leaderlist);
        FilteredList<SupplierTable> filterdData = new FilteredList<>(oblist, b -> true);

        searchbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(supp -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (supp.getName().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (supp.getPhone().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (supp.getCategory().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });

        SortedList<SupplierTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(supplierTable.comparatorProperty());
        supplierTable.setItems(sortdata);

    }
    public void suggest(){
        List<String> category = new ArrayList<String>();
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM stock_categories";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            while(result.next()){
                String name = result.getString("category_name");
                category.add(name);
            }

            TextFields.bindAutoCompletion(categorytext, category);
        }catch(SQLException e){
            
        }
    }
    public void setlabels(){

        activesup.setText(Integer.toString(acount));
        deletedsup.setText(Integer.toString(dcount));
        
    }
    
    public List<SupplierTable> getAllSuppliers() {
        acount=0;
        dcount=0;
        List<SupplierTable> suplist = new ArrayList<SupplierTable>();
        SupplierTable sup = null;
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM suppliers";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int id = result.getInt("supplier_id");
                String name = result.getString("name");
                String category = result.getString("category");
                String phone = result.getString("contact");
                String email = result.getString("email");
                String status = result.getString("status");
                if (status.equals("ACTIVE")) {
                    sup = new SupplierTable(name,
                            category,
                            phone,
                            email,
                            Status.ACTIVE);
                    sup.setId(id);
                    suplist.add(sup);
                    acount+=1;
                }else if(status.equals("DEACTIVE")){
                    dcount+=1;
                }
            }
            

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

        return suplist;

    }
    public void addSupplier(Supplier sup) {

        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "INSERT INTO suppliers (name,category,"
                    + "contact,email,status) "
                    + "VALUES(?,?,?,?,?)";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, sup.getName());
            stmt.setString(2, sup.getCategory());
            stmt.setString(3, sup.getPhone());
            stmt.setString(4, sup.getEmail());
            stmt.setString(5, sup.getStatus().name());

            int result = stmt.executeUpdate();

            if (result > 0) {
                System.out.println("Supplier registered successfully!");
                new Alert(Alert.AlertType.INFORMATION, "Member registered successfully!").show();
            } else {
                System.out.println("Something went wrong!");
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
    public void addorUpdatesup(String perform){
        String name = nametext.getText().trim();
        String category = categorytext.getText().trim();
        String phone = phonetext.getText().trim();
        String email = emailtext.getText().trim();
        Supplier sup =null;
        
        if (nametext.getText().isEmpty() || !name.matches(NAME_REGEX)) {
            info.setText("Double check the Name!");
            //new Alert(Alert.AlertType.ERROR, "Double check the Name!").show();
        } else if (phonetext.getText().isEmpty() || !phone.matches(PHONE_REGEX)) {
            info.setText("Invalid phone number");
            //new Alert(Alert.AlertType.ERROR, "Invalid phone number").show();
        } else if (emailtext.getText().isEmpty() || !email.matches(EMAIL_REGEX)) {
            info.setText("Invalid email number");
            //new Alert(Alert.AlertType.ERROR, "Invalid email number").show();
        } else {
            sup = new Supplier(name,
                    category,
                    phone,
                    email,
                    Status.ACTIVE);    
        }
        if(perform.equals("ADD")&& sup!=null){
            System.out.println("hi");
            addSupplier(sup);
            clearForm();
            
        }else if(perform.equals("UPDATE")&& sup!=null){
            int id = getselectid();
            if (id == 0) {
                return;
            }
            sup.setId(id);
            updateSupplier(sup);
            clearForm();
            addsupplierbtn.setDisable(false);
        }
        loadSupplierTable();
        setlabels();
    }    
    @FXML
    void clickaddbtn(ActionEvent event) {
        info.setText("");
        addorUpdatesup("ADD");

    }

    void clearForm() {
        nametext.clear();
        categorytext.clear();
        phonetext.clear();
        emailtext.clear();
        idbox.setValue(null);
        info.setText("");
        addsupplierbtn.setDisable(false);
    }

    @FXML
    void clickclearbtn(ActionEvent event) {
        clearForm();
    }
    public Supplier serchSupplier(int id) {
        Supplier sup = null;
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM suppliers where supplier_id=?";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            ResultSet result = stmt.executeQuery();

            if (result.next()) {

                String name = result.getString("name");
                String category = result.getString("category");
                String phone = result.getString("contact");
                String email = result.getString("email");
                sup = new Supplier(name,
                        category,
                        phone,
                        email,
                        Status.ACTIVE);
                sup.setId(id);
                return sup;

            } else {
                System.out.println("Something went wrong!");
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");

        }
        return sup;

    }
    @FXML
    void selectid(ActionEvent event) {
        info.setText("");
        addsupplierbtn.setDisable(true);
        int id =getselectid();
        if(id==0){
            return;
        }
        Supplier sup=serchSupplier(id);
        nametext.setText(sup.getName());
        categorytext.setText(sup.getCategory());
        phonetext.setText(sup.getPhone());
        emailtext.setText(sup.getEmail());
    }
    private int getselectid(){
        String stringid = idbox.getSelectionModel().getSelectedItem();
        if (stringid == null) {
            return 0;
        }
        int id = Integer.parseInt(stringid.substring(0, 1));
        return id;
    }


    @FXML
    void clickdeletebtn(ActionEvent event) {
        info.setText("");
        int id = getselectid();
        if (id == 0) {
            return;
        } 
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Do you want to Delete \n" + nametext.getText());
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isEmpty()) {

        } else if (result.get() == ButtonType.OK) {
            try {
                Connection conn = DBConnection.getInstance().getconnection();
                String query = "Update suppliers set status= ? where supplier_id= ?";
                PreparedStatement stmt = conn.prepareStatement(query);

                stmt.setString(1, "DEACTIVE");
                stmt.setInt(2, id);
                int results = stmt.executeUpdate();
                if(results>0){
                    new Alert(Alert.AlertType.INFORMATION, "Supplier Deleted successfully!").show();
                    loadSupplierTable();
                    setlabels();
                    clearForm();
                }else{
                    new Alert(Alert.AlertType.INFORMATION, "Something went wrong").show();
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    private void loadsupplieridBox() {
        List<String> suplist = new ArrayList<String>();
        ObservableList<String> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM suppliers ORDER BY supplier_id DESC";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                String status = result.getString("status");
                int id = result.getInt("supplier_id");
                String name = result.getString("name");
                if (status.equals("ACTIVE")) {
                    suplist.add(id+" - "+name);
                }
            }
            oblist.addAll(suplist);
            idbox.setItems(oblist);

            stmt.close();

        } catch (SQLException e) {
            
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

    }
    public void updateSupplier(Supplier sup) {
       
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "Update suppliers set name= ?, category= ?, contact= ?,"
                    + "email=? where supplier_id= ?";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, sup.getName());
            stmt.setString(2, sup.getCategory());
            stmt.setString(3, sup.getPhone());
            stmt.setString(4, sup.getEmail());
            stmt.setInt(5, sup.getId());
            int result = stmt.executeUpdate();

            if (result > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Supplier Updated successfully!").show();
                loadSupplierTable();
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong!!").show();

            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");

        }

    }
    @FXML
    void clickupdatebtn(ActionEvent event) {
        info.setText("");
        addsupplierbtn.setDisable(true);
        if (nametext.getText().isEmpty() || emailtext.getText().isEmpty()) {
            info.setText("Something went wrong!");
            //new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            addsupplierbtn.setDisable(false);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Do you want to update \n " + nametext.getText());
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isEmpty()) {

        } else if (result.get() == ButtonType.OK) {
            
           addorUpdatesup("UPDATE");
            
        }
       
    }

   

    
}
