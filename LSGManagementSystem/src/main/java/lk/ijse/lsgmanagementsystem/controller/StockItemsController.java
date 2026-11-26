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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.StockItem;
import lk.ijse.lsgmanagementsystem.model.table.CategoryTable;

public class StockItemsController implements Initializable{
    
    @FXML
    private TableColumn<?, ?> categoryT;

    @FXML
    private TableView<CategoryTable> categoryTable;

    @FXML
    private Button categorybtn;

    @FXML
    private TextField categorytext;

    @FXML
    private TableColumn<?,String> cidT;

    @FXML
    private Button clearbtn;

    @FXML
    private TableColumn<?, ?> cstockCategoryT;

    @FXML
    private TableColumn<?, ?> idT;

    @FXML
    private TableColumn<?, ?> itemT;

    @FXML
    private TableView<StockItem> itemTable;

    @FXML
    private TableColumn<?, ?> priceT;
    
    @FXML
    private TableColumn<?, ?> rateT;

    @FXML
    private TableColumn<StockItem, Integer> qtyT;

    @FXML
    private TextField searchbar;

    @FXML
    private TableColumn<?, ?> supplierT;
    
    @FXML
    private Label lowstock;
    
    @FXML
    private Label qtyLabel;

    
    private int lowstockalert=0;
    
    private final String ITEM_REGEX = "^[A-Za-z]+(?:\\s+[A-Za-z]+)*$";
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cidT.setCellValueFactory(new PropertyValueFactory<>("id"));
        cstockCategoryT.setCellValueFactory(new PropertyValueFactory<>("name"));
        loadCategoryTable();

        idT.setCellValueFactory(new PropertyValueFactory<>("id"));
        itemT.setCellValueFactory(new PropertyValueFactory<>("item"));
        categoryT.setCellValueFactory(new PropertyValueFactory<>("category"));
        supplierT.setCellValueFactory(new PropertyValueFactory<>("supplier"));
        priceT.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        rateT.setCellValueFactory(new PropertyValueFactory<>("rates"));
        qtyT.setCellValueFactory(new PropertyValueFactory<>("qty"));
        loadItemTable();
         
    }
    public void setcell(){
        qtyT.setCellFactory(column -> new TableCell<StockItem, Integer>() {
            @Override
            protected void updateItem(Integer qty, boolean empty) {
                super.updateItem(qty, empty);
                if (empty || qty == null) {
                    setText("");
                    setStyle("");
                } else {
                    setText(qty.toString());
                    if (qty < 10) {
                        setStyle("-fx-text-fill:#F01E2C;");
                    }else{
                        setStyle("-fx-text-fill:#66CD00;");
                    }
                }
            }
        });
    }
    
    public void loadCategoryTable(){
        List<CategoryTable> itemlis = new ArrayList<CategoryTable>();
        CategoryTable ca=null;
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM stock_categories";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            
            while (result.next()) {
                int id = result.getInt("category_id");
                String name = result.getString("category_name");
                ca=new CategoryTable("C0"+id,name);
                itemlis.add(ca);   
            }
            ObservableList<CategoryTable> oblist = 
                    FXCollections.observableArrayList(itemlis);
            categoryTable.setItems(oblist);
            
            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }


    }

    @FXML
    void addCategorybtn(ActionEvent event) {
        String caName = categorytext.getText().trim();
        if(categorytext.getText().isEmpty()||!caName.matches(ITEM_REGEX)){
            new Alert(Alert.AlertType.WARNING, "Invalid Category name!").show();
            return;
        }
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "INSERT INTO stock_categories (category_name) VALUES(?)";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1,caName);
            int result = stmt.executeUpdate();

            if (result > 0) {
                 new Alert(Alert.AlertType.INFORMATION, "Category name Added!").show();
                 loadCategoryTable();
            } else {
                new Alert(Alert.AlertType.WARNING, "Something went wrong!").show();
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");

        }
    }
    public List<StockItem> getallItems(){
        List<StockItem> itemlist = new ArrayList<StockItem>();
        StockItem sup = null;
        
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT i.item_id,i.item_name,i.unit_price,i.quantity,"
                    + "s.name,c.category_name"
                    + "FROM stock_items i"
                    + "INNER JOIN suppliers s ON i.supplier_id = s.supplier_id"
                    + "INNER JOIN stock_categories c ON i.category_id = c.category_id";
            
            String q ="""
                       SELECT i.item_id,i.item_name,i.unit_price,i.quantity,i.rate,s.name,c.category_name
                       FROM stock_items i
                       INNER JOIN suppliers s ON i.supplier_id = s.supplier_id
                       INNER JOIN stock_categories c ON i.category_id = c.category_id;
                      """;
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(q);
            while(result.next()){
                
                int id=result.getInt("item_id");
                String item=result.getString("item_name");
                double price=result.getDouble("unit_price");
                int qty = result.getInt("quantity");
                double rate = result.getInt("rate");
                String supplier = result.getString("name");
                String category = result.getString("category_name");
                
                sup = new StockItem(id,
                        supplier,
                        item,
                        category,
                        price ,
                        qty,
                        rate);
                sup.setRates(rate+"%");
                itemlist.add(sup);
                
            }
            setLabels();
            stmt.close();
        }catch(SQLException e){
            e.printStackTrace();
        }
        return itemlist;
    }
    private void loadItemTable() {
        List<StockItem> leaderlist = getallItems();
        ObservableList<StockItem> oblist = FXCollections.observableArrayList(leaderlist);
        FilteredList<StockItem> filterdData = new FilteredList<>(oblist, b -> true);

        searchbar.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(ite -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (ite.getItem().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (ite.getCategory().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (ite.getSupplier().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });
        setcell();
        SortedList<StockItem> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(itemTable.comparatorProperty());
        itemTable.setItems(sortdata);

    }
    private void setLabels(){
        
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT COUNT(quantity) AS LOWQTY FROM stock_items WHERE quantity < 5 ";
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);
            
            if (result.next()) {
                int lowqty = result.getInt("LOWQTY");
                lowstock.setText(Integer.toString(lowqty));
              
            }
            String query2 = "SELECT COUNT(quantity) AS QTY FROM stock_items ";
            Statement stmt2 = conn.createStatement();
            ResultSet result2 = stmt2.executeQuery(query2);

            if (result2.next()) {
                int qty = result2.getInt("QTY");
                qtyLabel.setText(Integer.toString(qty));

            }
            stmt.close();
            stmt2.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void clickClearbtn(ActionEvent event) {
        categorytext.clear();
    }
    
    
}
