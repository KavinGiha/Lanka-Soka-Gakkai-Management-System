package lk.ijse.lsgmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.Purchase;
import lk.ijse.lsgmanagementsystem.model.PurchaseDetail;
import lk.ijse.lsgmanagementsystem.model.table.PurchaseTable;
import org.controlsfx.control.textfield.TextFields;

public class PurchaseController  implements Initializable{
    @FXML
    private Button addbtn;

    @FXML
    private Button cancelbtn;
    
    @FXML
    private Button puchasebtn;
    
    @FXML
    private Button additembtn;
    
    @FXML
    private TextField itemnameText;
    
    @FXML
    private TextField categorytext;

    @FXML
    private TextField costText;

    @FXML
    private TextField qtyText;
    
    @FXML
    private TextField rateText;

    @FXML
    private TableColumn<Purchase, String> itemT;
    
    @FXML
    private TableView<Purchase> itemtable;

    @FXML
    private TableColumn<Purchase, Integer> qtyT;
    
    @FXML
    private TableColumn<Purchase, Double> totalT;
    
    @FXML
    private TableColumn<Purchase, Integer> unitcosT;

    @FXML
    private TableColumn<Purchase, Void> removeT;

    @FXML
    private ComboBox<String> itemidselect;

    @FXML
    private ComboBox<String> supplierid;
    
    @FXML
    private ComboBox<String> categorybox;
    
    @FXML
    private ComboBox<String> supcombo;
    
    @FXML
    private TableColumn<?, ?> pdateT;

    @FXML
    private TableColumn<?, ?> pidT;
    
    @FXML
    private TableColumn<?, ?> ptotalT;

    @FXML
    private TableColumn<?, ?> psupplierT;
    
    @FXML
    private TableView<PurchaseTable> purchaseDetails;
    
    @FXML
    private Label info;
   
    @FXML
    private Label totallabel;
   
    @FXML
    private Label date;
    private double tot=0;
    
    List<Purchase> cartTbList = new ArrayList<Purchase>();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        itemT.setCellValueFactory(new PropertyValueFactory<>("item"));
        qtyT.setCellValueFactory(new PropertyValueFactory<>("qty"));
        unitcosT.setCellValueFactory(new PropertyValueFactory<>("price"));
        totalT.setCellValueFactory(new PropertyValueFactory<>("total"));
        
        removeT.setCellFactory(col -> new TableCell<Purchase, Void>() {

            private Button btn = new Button("   🗑 ");

            {
                btn.setStyle("-fx-background-color:white;-fx-text-fill:red;");
            }

            {
                btn.setOnAction(event -> {
                    Purchase pur = getTableView().getItems().get(getIndex());
                    cartTbList.remove(pur);
                    tot = tot - pur.getTotal();
                    totallabel.setText(Double.toString(tot));
                    loardCartTable();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
        category();
        loadItemtable();
        loadsupplieridBox();
        loaduserBox();
        date.setText(LocalDate.now().toString());
    }
    private void loadItemtable(){
       
        List<PurchaseTable> itemlist = getpurchase();
        ObservableList<PurchaseTable> oblist = FXCollections.observableArrayList(itemlist);
        purchaseDetails.setItems(oblist);
        
        pidT.setCellValueFactory(new PropertyValueFactory<>("id"));
        pdateT.setCellValueFactory(new PropertyValueFactory<>("date"));
        ptotalT.setCellValueFactory(new PropertyValueFactory<>("total"));
        psupplierT.setCellValueFactory(new PropertyValueFactory<>("supname"));

 

    }
    
    @FXML
    void clickadditembtn(ActionEvent event) {
        info.setText("");
        if(itemnameText.getText().isEmpty()||categorytext.getText().isEmpty()){
            info.setText("Need more details");
            
             return;
        }else if(supcombo.getValue()==null){
            info.setText("Select supplier for the new item");
            
        }
        String item = itemnameText.getText().trim();
        String cate = categorytext.getText().trim();
        String strI = supcombo.getValue();
        String getrate = rateText.getText().trim();
        double rate=0;
        try{
             rate = Double.parseDouble(getrate);
             if(rate<0||rate>=100){
                 info.setText("Double check the rate!");
                 return;
             }
        }catch(NumberFormatException e){
            info.setText("Please enter correct rate");
            return;
        }
        String sid  = strI.substring(0,1);
        int suppid  = Integer.parseInt(sid);
              
        try{
            Connection conn = DBConnection.getInstance().getconnection();

            String itemQuery = "SELECT * FROM stock_categories WHERE category_name=?";
            PreparedStatement itemPstmt = conn.prepareStatement(itemQuery);
            itemPstmt.setString(1,cate );

            ResultSet rs = itemPstmt.executeQuery();

            if (rs.next()) {
                int category_id=rs.getInt("category_id");
                
                String query = "INSERT INTO stock_items (category_id,supplier_id,item_name,unit_price,quantity,rate) VALUES(?,?,?,?,?,?)";
                PreparedStatement stmt = conn.prepareStatement(query);

                stmt.setInt(1, category_id);
                stmt.setInt(2, suppid);
                stmt.setString(3, item);
                stmt.setDouble(4, 0);
                stmt.setInt(5, 0);
                stmt.setDouble(6, rate);
                
                int result = stmt.executeUpdate();

                if (result > 0) {
                     new Alert(Alert.AlertType.INFORMATION, "New item added\n "+item ).show();
                }
                
            } else {
                throw new SQLException("Invalid category Item!");
            }
            
        }catch(SQLException e){
            e.printStackTrace();
        }
        
    }

    private List<PurchaseTable> getpurchase(){

        List<PurchaseTable> itemlis = new ArrayList<PurchaseTable>();
        PurchaseTable ca = null;
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                           SELECT p.purchase_id,p.date,p.total,s.name
                           FROM purchases p
                           INNER JOIN suppliers s ON p.supplier_id = s.supplier_id;
                           """;
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int id         = result.getInt("purchase_id");
                String date    = result.getString("date");
                Double total   = result.getDouble("total");
                String supname = result.getString("name");
                String pId     = String.format("PU%04d", id);
                
                ca= new PurchaseTable(
                        pId,
                        date,
                        total,
                        supname);
                itemlis.add(ca);
            }
            
            ObservableList<PurchaseTable> oblist
                    = FXCollections.observableArrayList(itemlis);
            purchaseDetails.setItems(oblist);

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

        return itemlis;

    }
    private void clearForm(){
        supplierid.setValue(null);
        categorybox.setValue(null);
        itemidselect.setValue(null);
        qtyText.clear();
        costText.clear();
        itemtable.getItems().clear();
        totallabel.setText("0.0");
        cartTbList.clear();
        tot = 0;
        info.setText("");
    }
    private void clean(){
        itemidselect.setValue(null);
        qtyText.clear();
        costText.clear();
        info.setText("");
    }
    @FXML
    void selectsupplier(ActionEvent event) {
         info.setText("");
        loadItemBox();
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
                    suplist.add(id + " - " + name);
                }
            }
            oblist.addAll(suplist);
            supplierid.setItems(oblist);
            supcombo.setItems(oblist);
            stmt.close();

        } catch (SQLException e) {

            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

    }
    private void category(){
        
        List<String> category=new ArrayList<>();
        try{
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM stock_categories ";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            while(result.next()){
                category.add(result.getString("category_name"));
            }
            
            TextFields.bindAutoCompletion(categorytext, category);
            stmt.close();
            
        }catch(SQLException e){
            
        }
    }
    private void loaduserBox() {
        List<String> category = new ArrayList<String>();
        ObservableList<String> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM users ORDER BY user_id DESC";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int uid = result.getInt("user_id");
                String name = result.getString("full_name"); 
                category.add(uid+" - "+name);
                
            }
            oblist.addAll(category);
            categorybox.setItems(oblist);

            stmt.close();

        } catch (SQLException e) {

            e.printStackTrace();
            System.out.println("Something went wrong!");
        }

    }
    private int getsupId(){
        try{
            
            String strid = supplierid.getValue();
            String getid = strid.substring(0, 1);
            int sid = Integer.parseInt(getid);
            return sid;
            
        }catch(NullPointerException e){
             
             return 0;
        }
        
    }
    private void loadItemBox() {
        List<String> itemlist = new ArrayList<String>();
        ObservableList<String> oblist = FXCollections.observableArrayList();
        
        try {
            
            int sid=getsupId();
            if(sid<0){
                return;
            }
            
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM stock_items WHERE supplier_id = ?";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, sid);
            ResultSet result = stmt.executeQuery();

            while (result.next()) {
                int id = result.getInt("item_id");
                String name = result.getString("item_name");

                itemlist.add(id+" - "+name);

            }
            oblist.addAll(itemlist);
            itemidselect.setItems(oblist);

            stmt.close();

        } catch (SQLException e) {

            e.printStackTrace();
            System.out.println("Something went wrong!");
        } catch(NullPointerException e){
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Select the supplier").show();
        }

    }

    public void setLabels(){
         date.setText(LocalDate.now().toString());
    }
    private void loardCartTable() {
        ObservableList<Purchase> custeomerIdObList = FXCollections.
                observableArrayList(cartTbList);
        itemtable.setItems(custeomerIdObList);

    }
    private final String QTY_REGEX = "^[0-9]+$";
    
    @FXML
    void clickAddbtn(ActionEvent event) {
        String id = supplierid.getSelectionModel().getSelectedItem();
        String itemName = itemidselect.getSelectionModel().getSelectedItem();
        String stringqty = qtyText.getText().trim();
        String stringcost = costText.getText().trim();
      
        if (stringqty.matches(QTY_REGEX)) {
            if(itemName==null || costText.getText().isEmpty()){
                new Alert(Alert.AlertType.ERROR, "Missing input details ").show();
                return;
            }
            int ordqty = Integer.parseInt(stringqty);
            Double cost = Double.parseDouble(stringcost);
            if (!(ordqty < 1) && !(cost<0)) {
                
                
                String sItemid=itemName.substring(0,1);
                int itemid=Integer.parseInt(sItemid);
                int supid =getsupId();
                
                Purchase crt = new Purchase(
                        itemName,
                        ordqty,
                        ordqty * cost,
                        cost);
                cartTbList.add(crt);
                crt.setItemId(itemid);
                crt.setSid(supid);
                
                tot = tot + (ordqty * cost);
                totallabel.setText(Double.toString(tot));
                loardCartTable();
                clean();

            } else {
                new Alert(Alert.AlertType.ERROR, "Invalid Details").show();
            }
        } else {
            new Alert(Alert.AlertType.ERROR, "Invalid qty!").show();
        }
    }
    

    @FXML
    void clickCancelbtn(ActionEvent event) {
        clearForm();
    }
    @FXML
    void clickpurchasebtn(ActionEvent event) {
        
        String user = categorybox.getSelectionModel().getSelectedItem();
        
        if (user == null) {
            new Alert(Alert.AlertType.WARNING, "Select the user").show();
            return;
        }else if(cartTbList.isEmpty()){
            new Alert(Alert.AlertType.WARNING, "Add items to purchase").show();
            return;
        }
        
        String stringuid = user.substring(0, 1);
        int userid = Integer.parseInt(stringuid);
         int id=getsupId();
         if(id<0){
              new Alert(Alert.AlertType.ERROR, "Invalid Details").show();
         }
         Date orderDate = new Date();
         List<PurchaseDetail> orderlist= new ArrayList<>();
         
         for (Purchase pu : cartTbList) {
            PurchaseDetail od = new PurchaseDetail();
            od.setItemid(pu.getItemId());
            od.setQty(pu.getQty());
            od.setCost(pu.getPrice());
            
            orderlist.add(od);
           
        }
        
        Purchase order = new Purchase();
        order.setSid(id);
        order.setDate(orderDate);
        order.setOrderlist(orderlist);
        order.setUid(userid);
        order.setTotal(tot);
        placeOrder(order);
        
    }

    public void placeOrder(Purchase order) {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getconnection();
            conn.setAutoCommit(false);
            String query = "INSERT INTO purchases"
                    + "(supplier_id,user_id,date,total)"
                    + " VALUES(?,?,?,?)";

            PreparedStatement stmt = conn.prepareStatement
        (query, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setInt(1, order.getSid());
            stmt.setInt(2, order.getUid());
            stmt.setDate(3, new java.sql.Date(order.getDate().getTime()));
            stmt.setDouble(4, order.getTotal());

            int result = stmt.executeUpdate();

            if (result > 0) {

                ResultSet rs = stmt.getGeneratedKeys();

                if (rs.next()) {

                    if (rs.getInt(1) != 0) {

                        order.setPid(rs.getInt(1));
                        addOrderDetails(conn, order);
                        new Alert(Alert.AlertType.INFORMATION,
                                "Items are purchased successfully").show();
                        addtoItems();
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
            stmt.close();
            //conn.close();

        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                e.printStackTrace();
                System.out.println("Something went wrong!");
            }
            e.printStackTrace();
            System.out.println("Something went wrong!");

        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("Something went wrong!");
            }
        }

    }
    private void addtoItems(){

        try{
            for (Purchase items : cartTbList) {
                Connection conn = DBConnection.getInstance().getconnection();
               
                    String query = "Update stock_items "
                            + "set quantity= quantity + ?, unit_price= ?  "
                            + "where item_id= ?";
                    
                    PreparedStatement stmt1 = conn.prepareStatement(query);

                    stmt1.setInt(1, items.getQty());
                    stmt1.setDouble(2, items.getPrice());
                    stmt1.setInt(3, items.getItemId());
                    int result = stmt1.executeUpdate();
                    if(result>0){
                        System.out.println("Items updated");
                    }else{
                        System.out.println("Something went wrong");
                    }   
                stmt1.close();
            }
           
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    public void addOrderDetails(Connection conn, Purchase order) throws Exception {

        for (PurchaseDetail orderDetials : order.getOrderlist()) {
            String query = "INSERT INTO purchase_details"
                    + "(purchase_id,item_id,quantity,unit_cost)"
                    + " VALUES(?, ?, ?, ?)";

            PreparedStatement pstmt = conn.prepareStatement(query);

            pstmt.setInt(1, order.getPid());
            pstmt.setInt(2, orderDetials.getItemid());
            pstmt.setInt(3, orderDetials.getQty());
            pstmt.setDouble(4, orderDetials.getCost());

            int result = pstmt.executeUpdate();

            if (!(result > 0)) {
                throw new SQLException("Something went wrong!");
            }
        }

    }



  

    
}
