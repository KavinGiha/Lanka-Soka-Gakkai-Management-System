package lk.ijse.lsgmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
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
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.table.SaleItemTable;
import org.controlsfx.control.textfield.TextFields;

public class SaleController implements Initializable {
    
    
    @FXML
    private ComboBox<String> categorybox;

    @FXML
    private Button clearcarbtn;
    
    @FXML
    private TableView<SaleItemTable> cartTable;
    
    @FXML
    private TableColumn<SaleItemTable, Void> addbtn;
    
    @FXML
    private TableColumn<?, ?> itemT;

    @FXML
    private TableColumn<?, ?> priceT;
    
    @FXML
    private TableColumn<?, ?> stockT;
    
    @FXML
    private TableView<SaleItemTable> itemTable;

    @FXML
    private TableColumn<?, ?> cpriceT;

    @FXML
    private TableColumn<?, ?> cqtyT;

    @FXML
    private TableColumn<SaleItemTable, Void> cremove;
    
    @FXML
    private TableColumn<?, ?> citemT;
   
    @FXML
    private TextField memberText;

    @FXML
    private ChoiceBox<String> paymentbox;
   
    @FXML
    private Button salebtn;

    @FXML
    private TextField searchbar;
    
    @FXML
    private Spinner<?> qty;

    @FXML
    private Label total;
    
    public double tot=0.00 ;
    
    List<SaleItemTable> cartTbList = new ArrayList<SaleItemTable>();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
             
        itemT.setCellValueFactory(new PropertyValueFactory<>("item"));
        priceT.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockT.setCellValueFactory(new PropertyValueFactory<>("qty"));
        
        addbtn.setCellFactory(col -> new TableCell<SaleItemTable, Void>() {

            private Button btn = new Button("   + ");

            {
                btn.setStyle("-fx-background-color:none;-fx-text-fill:green;");
            }

            {
                btn.setOnAction(event -> {
                    SaleItemTable pur = getTableView().getItems().get(getIndex());
                    if(qty.getValue()==null){
                        
                    }
                    pur.setQty(2);
                    tot=tot+(2*pur.getPrice());
                    cartTbList.add(pur);
                    loardcartTable(pur);
                    loardCartTable();
                    
                   
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
        setSelectModes();
        loadItemtable();
        loadCategoryTable();
    }
    public void loardcartTable(SaleItemTable item){
        
        total.setText(Double.toString(tot));
        
        citemT.setCellValueFactory(new PropertyValueFactory<>("item"));
        cpriceT.setCellValueFactory(new PropertyValueFactory<>("price"));
        cqtyT.setCellValueFactory(new PropertyValueFactory<>("qty"));

        cremove.setCellFactory(col -> new TableCell<SaleItemTable, Void>() {

            private Button btn = new Button("🗑");

            {
                btn.setStyle("-fx-background-color:none;-fx-text-fill:red;");
            }

            {
                btn.setOnAction(event -> {
                    SaleItemTable crt = getTableView().getItems().get(getIndex());
                    cartTbList.remove(crt);
                    tot = tot - (crt.getPrice()*crt.getQty());
                    total.setText(Double.toString(tot));
                    loardCartTable();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
       
    }
    private void setSelectModes() {
        ObservableList<String> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT member_id,full_name FROM member";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int eventid = result.getInt("member_id");
                String name = result.getString("full_name");
                String id = String.format("M%03d", eventid);
                oblist.add(id + " - " + name);

            }
            TextFields.bindAutoCompletion(memberText, oblist);

            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        paymentbox.getItems().addAll("Card","Cash","Check");
        paymentbox.setValue("Cash");
    }
    private void loardCartTable() {
        ObservableList<SaleItemTable> custeomerIdObList = FXCollections.
                observableArrayList(cartTbList);
        cartTable.setItems(custeomerIdObList);

    }
    private void updateItem(){
        try {
            for (SaleItemTable items : cartTbList) {
                Connection conn = DBConnection.getInstance().getconnection();

                String query = "Update stock_items set quantity= quantity - ? where item_id= ?";
                PreparedStatement stmt1 = conn.prepareStatement(query);

                stmt1.setInt(1, items.getQty());
                stmt1.setInt(2, items.getItemid());
                int result = stmt1.executeUpdate();
                if (result > 0) {
                    System.out.println("Items updated");
                } else {
                    System.out.println("Something went wrong");
                }
            stmt1.close();
            }
         //cartTbList.removeAll();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
    }
    public void loadCategoryTable() {
        List<String> itemlis = new ArrayList<String>();
        itemlis.add("All");
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM stock_categories";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                String name = result.getString("category_name");
                itemlis.add(name);
            }
            ObservableList<String> oblist
                    = FXCollections.observableArrayList(itemlis);
            categorybox.setItems(oblist);

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }
        
    }
    public List<SaleItemTable> getallItems() {
        List<SaleItemTable> itemlist = new ArrayList<SaleItemTable>();
        SaleItemTable sup = null;

        try {
            Connection conn = DBConnection.getInstance().getconnection();
         
            String query ="SELECT s.item_name, s.unit_price, s.quantity ,s.item_id ,c.category_name "
                    + "FROM stock_items s "
                    + "INNER JOIN stock_categories c ON s.category_id = c.category_id ;";
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);
            while (result.next()) {
                int itemid = result.getInt("item_id");
                String item = result.getString("item_name");
                double price = result.getDouble("unit_price");
                int qty = result.getInt("quantity");
                String category = result.getString("category_name");
               
                sup = new SaleItemTable(item, price, qty,category,itemid);
                itemlist.add(sup);

            }
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return itemlist;
    }
    private void loadItemtable(){
        List<SaleItemTable> items = getallItems();
        ObservableList<SaleItemTable> oblist = FXCollections.observableArrayList(items);
        FilteredList<SaleItemTable> filterdData = new FilteredList<>(oblist, b -> true);

        searchbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(userss -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (userss.getItem().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });
        categorybox.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                filterdData.setPredicate(use -> {
                    if (newValue == null || newValue == "All") {
                        return true;
                    }
                    return use.getCategory().equalsIgnoreCase(newValue);
                });
            });
        
        SortedList<SaleItemTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(itemTable.comparatorProperty());
        itemTable.setItems(sortdata);
    }
    @FXML
    void clickclearcartbtn(ActionEvent event) {

    }

    @FXML
    void clicksalebtn(ActionEvent event) {

    }
    
    
}
