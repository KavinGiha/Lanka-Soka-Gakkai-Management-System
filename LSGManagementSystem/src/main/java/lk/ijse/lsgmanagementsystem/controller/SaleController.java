package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import lk.ijse.lsgmanagementsystem.LSGManagementSystem;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.Sales;
import lk.ijse.lsgmanagementsystem.model.SalesDetails;
import lk.ijse.lsgmanagementsystem.model.table.SaleItemTable;
import org.controlsfx.control.textfield.TextFields;
import lk.ijse.lsgmanagementsystem.model.User;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;



public class SaleController implements Initializable {
    
    @FXML
    private AnchorPane saleanchor;
    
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
    private Spinner<Integer> qty;

    @FXML
    private Label total;

    @FXML
    private Label info;
    
    public double tot=0.00 ;
    
    User user = null;
    
    List<SaleItemTable> cartTbList = new ArrayList<SaleItemTable>();
    
    //--------------------------------------------------------------------------
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        user = LoginController.getLoginuser();

        salebtn.setDisable(true);
        
        SpinnerValueFactory<Integer> quantity = 
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 30);
        quantity.setValue(1);
        qty.setValueFactory(quantity);
        
        itemT.setCellValueFactory(new PropertyValueFactory<>("item"));
        priceT.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockT.setCellValueFactory(new PropertyValueFactory<>("qty"));
        
        addbtn.setCellFactory(col -> new TableCell<SaleItemTable, Void>() {

            private Button btn = new Button("  ✚ ");

            {
                btn.setStyle("-fx-background-color:none;-fx-text-fill:green;-fx-cursor: hand;");
            }

            {
                btn.setOnAction(event -> {
                    SaleItemTable pur = getTableView().getItems().get(getIndex());
                    if(qty.getValue()==null){
                        
                    }
                    int getqty = qty.getValue();
                    boolean qtyresult = isavailable(pur.getItemid(),getqty);
                    if(qtyresult==false){
                        new Alert(Alert.AlertType.WARNING, "Out of stock to that quantity").show();
                        return;
                    }
                    salebtn.setDisable(false);
                    pur.setQty(getqty);
                    tot=tot+(getqty * pur.getPrice());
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
    private boolean isavailable(int itemid,int qty){
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT quantity FROM stock_items WHERE item_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            
            stmt.setInt(1, itemid);
            ResultSet result = stmt.executeQuery();
            
            boolean isavailable = false;
            if(result.next()){
                int availableQty = result.getInt("quantity");
                
                if(availableQty>qty){
                     return isavailable = true;
                }
                
            }
            stmt.close();
        }catch(SQLException e){
            e.printStackTrace();
        }
        return false;
    }
    
    public void loardcartTable(SaleItemTable item){
        
        total.setText(Double.toString(tot));
        
        citemT.setCellValueFactory(new PropertyValueFactory<>("item"));
        cpriceT.setCellValueFactory(new PropertyValueFactory<>("price"));
        cqtyT.setCellValueFactory(new PropertyValueFactory<>("qty"));

        cremove.setCellFactory(col -> new TableCell<SaleItemTable, Void>() {

            private Button btn = new Button("🗑");

            {
                btn.setStyle("-fx-background-color:none;-fx-text-fill:red;-fx-cursor: hand;");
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
    
    @FXML
    void clickDetailbtn(ActionEvent event) throws IOException {

        Parent saledetailfxml = LSGManagementSystem.LoadFxml("SaleDetails");
        saleanchor.getChildren().setAll(saledetailfxml);
        //loadsalesTable();
       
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
         
            String query ="SELECT s.item_name, s.unit_price, s.quantity ,s.rate ,"
                    + "s.item_id ,c.category_name "
                    + "FROM stock_items s "
                    + "INNER JOIN stock_categories c "
                    + "ON s.category_id = c.category_id ;";
            
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);
            while (result.next()) {
                int itemid = result.getInt("item_id");
                String item = result.getString("item_name");
                double price = result.getDouble("unit_price");
                int qty = result.getInt("quantity");
                double rate = result.getDouble("rate");
                String category = result.getString("category_name");
                
                double pricerate = price * (rate+100)/100;
                
                sup = new SaleItemTable(item, pricerate, qty,category,itemid);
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
    private void clean(){
        salebtn.setDisable(true);
        cartTable.getItems().clear();
        total.setText("0.0");
        cartTbList.clear();
        tot = 0;
        info.setText("");
        memberText.clear();
        categorybox.setValue(null);
        paymentbox.setValue("Cash");
    }
    @FXML
    void clickclearcartbtn(ActionEvent event) {
        clean();
    }
    
    @FXML
    void clickClearbtn(ActionEvent event) {
        memberText.clear();
        paymentbox.setValue("Cash");
    }

    @FXML
    void clicksalebtn(ActionEvent event) {
        if(cartTbList==null){
            info.setText("Add items to the cart ");
            return;  
        }
        
        if ( memberText.getText().isEmpty()) {
            
            info.setText("Please enter the member");   
            return;
        }
        String member = memberText.getText();
        String stringmid = member.substring(1, 4);
        int memid = Integer.parseInt(stringmid);
        
        String payment = paymentbox.getValue();
        
        Date orderDate = new Date();
        List<SalesDetails> orderlist = new ArrayList<>();

        for (SaleItemTable pu : cartTbList) {
            SalesDetails od = new SalesDetails();
            od.setItemid(pu.getItemid());
            od.setQty(pu.getQty());
            od.setUnitprice(pu.getPrice());

            orderlist.add(od);

        }

        Sales order = new Sales(memid,user.getUser_id(),orderDate,payment,tot);        
        order.setOrderlist(orderlist);

        placeOrder(order);

    }
    
    public void placeOrder(Sales sale) {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getconnection();
            conn.setAutoCommit(false);
            String query = "INSERT INTO sales(member_id,user_id,sale_date,"
                    + "payment_method,total_amount) "
                    + "VALUES(?,?,?,?,?)";

            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, sale.getMemberid());
            stmt.setInt(2, sale.getUserid());
            stmt.setDate(3, new java.sql.Date(sale.getDate().getTime()));
            stmt.setString(4, sale.getPaymethod());
            stmt.setDouble(5, sale.getTotal());

            int result = stmt.executeUpdate();

            if (result > 0) {

                ResultSet rs = stmt.getGeneratedKeys();

                if (rs.next()) {

                    if (rs.getInt(1) != 0) {

                        sale.setSaleid(rs.getInt(1));
                        addOrderDetails(conn, sale);
                        new Alert(Alert.AlertType.INFORMATION, "Sale Created").show();
                        updateItem();
                        clean();
                        loadItemtable();

                    } else {
                        throw new SQLException("Something went wrong!!!");
                    }
                } else {
                    throw new SQLException("Something went wrong!!");
                }

            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            }
            conn.commit();
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setContentText("Do you want to preview Invoice ");
            Optional<ButtonType> res = alert.showAndWait();

            if (res.isEmpty()) {
               
            } else if (res.get() == ButtonType.OK) {
                int id =sale.getSaleid();
                buildSaleInvoicesReport(id);
            }
            
            stmt.close();
            //conn.close();

        } catch (Exception e) {
            
            try {  
                conn.rollback();
                
            } catch (SQLException ex) {              
                e.printStackTrace();
                
            }
            
            e.printStackTrace();
            

        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
                
            }
        }

    }
    private JasperPrint buildSaleInvoicesReport(int id) throws Exception {
        Map<String, Object> params = null;
        JasperReport jr = null;
        Connection conn = null;
        try {

            conn = DBConnection.getInstance().getconnection();

            InputStream inputStream = getClass().
                    getResourceAsStream("/Reports/SaleBill.jrxml");

            jr = JasperCompileManager.compileReport(inputStream);

            params = new HashMap<>();
            params.put("SALEID", id);
            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);
            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

        return JasperFillManager.fillReport(jr, params, conn);
    }

    
    public void addOrderDetails(Connection conn, Sales sale) throws Exception {

        for (SalesDetails saleDetials : sale.getOrderlist()) {
            String query = "INSERT INTO sale_details(sale_id,item_id,quantity,unit_price) VALUES(?, ?, ?, ?)";

            PreparedStatement pstmt = conn.prepareStatement(query);

            pstmt.setInt(1, sale.getSaleid());
            pstmt.setInt(2, saleDetials.getItemid());
            pstmt.setInt(3, saleDetials.getQty());
            pstmt.setDouble(4, saleDetials.getUnitprice());

            int result = pstmt.executeUpdate();

            if (!(result > 0)) {
                throw new SQLException("Something went wrong!");
            }
        }

    }
    private void updateItem() {
        try {
            for (SaleItemTable items : cartTbList) {
                Connection conn = DBConnection.getInstance().getconnection();

                String query = "Update stock_items set quantity= quantity - ? "
                        + "where item_id= ?";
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
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }
    
    
}
