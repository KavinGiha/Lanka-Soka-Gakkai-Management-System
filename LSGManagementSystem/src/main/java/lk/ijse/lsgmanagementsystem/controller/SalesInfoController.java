package lk.ijse.lsgmanagementsystem.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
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
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import lk.ijse.lsgmanagementsystem.LSGManagementSystem;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.table.ViewSalesTable;

public class SalesInfoController implements Initializable{
    @FXML
    private Button backbtn;

    @FXML
    private TableColumn<?, ?> dateT;

    @FXML
    private TableColumn<?, ?> idT;

    @FXML
    private TableColumn<?, ?> memberT;

    @FXML
    private TableColumn<?, ?> paymethodT;

    @FXML
    private TableView<ViewSalesTable> salesTable;

    @FXML
    private TextField searchfield;

    @FXML
    private TableColumn<?, ?> totalT;

    @FXML
    private Label totalsale;
    
    @FXML
    private Label profitlabel;

    @FXML
    private TableColumn<?, ?> userT;
    
    @FXML
    private AnchorPane saleInfoPane;
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        idT.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateT.setCellValueFactory(new PropertyValueFactory<>("date"));
        memberT.setCellValueFactory(new PropertyValueFactory<>("member"));
        userT.setCellValueFactory(new PropertyValueFactory<>("user"));
        totalT.setCellValueFactory(new PropertyValueFactory<>("total"));
        paymethodT.setCellValueFactory(new PropertyValueFactory<>("paymethod"));
        setTotal();
        loadsalesTable();
    }
    private void loadsalesTable()  {
        List<ViewSalesTable> saleslist = getAllsales() ;

        ObservableList<ViewSalesTable> oblist = 
                FXCollections.observableArrayList(saleslist);
        
        FilteredList<ViewSalesTable> filterdData = 
                new FilteredList<>(oblist, b -> true);

        searchfield.textProperty().addListener((Observable, oldValue, newValue) -> {
            filterdData.setPredicate(saless -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCasefilter = newValue.toLowerCase();
                if (saless.getMember().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (saless.getUser().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else if (saless.getPaymethod().toLowerCase().indexOf(lowerCasefilter) != -1) {
                    return true;
                } else {
                    return false;
                }

            });
        });

        SortedList<ViewSalesTable> sortdata = new SortedList<>(filterdData);
        sortdata.comparatorProperty().bind(salesTable.comparatorProperty());
        salesTable.setItems(sortdata);

    }

    private List<ViewSalesTable> getAllsales() {
        List<ViewSalesTable> saleList = new ArrayList<>();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                          SELECT s.sale_id,s.sale_date,s.payment_method,
                          s.total_amount,m.full_name,u.full_name AS user
                          FROM sales s
                          INNER JOIN member m ON s.member_id = m.member_id
                          INNER JOIN users u ON s.user_id = u.user_id
                          ORDER BY sale_date;
                          """;
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {

                int saledetailid = result.getInt("sale_id");
                Date date = result.getDate("sale_date");
                String paymethod = result.getString("payment_method");
                double total = result.getDouble("total_amount");
                String memname = result.getString("full_name");
                String username = result.getString("user");

                ViewSalesTable sales = new ViewSalesTable(
                        String.format("SD%03d", saledetailid),
                        memname,
                        username,
                        date,
                        paymethod,
                        total);

                saleList.add(sales);
            }

            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return saleList;

    }
    private void setTotal(){
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT SUM(total_amount) AS TOTAL "
                    + "FROM sales ";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            if (result.next()) {
                double tot = result.getDouble("TOTAL");
                totalsale.setText(Double.toString(tot));
                setProfit(tot);
            }
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private void setProfit(double total) {
        
        double cost = 0;
        double profit = 0;
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                           SELECT s.unit_price,sd.quantity
                           FROM stock_items s
                           INNER JOIN sale_details sd ON s.item_id=sd.item_id;
                           """;
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);
            while (result.next()) {
                double price = result.getDouble("unit_price");
                int qty = result.getInt("quantity");
                cost = cost + (price * qty);

            }
            
            profit = total-cost;
            profitlabel.setText(Double.toString(profit));
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    @FXML
    void clickbackbtn(ActionEvent event) throws IOException {
        Parent salesfxml = LSGManagementSystem.LoadFxml("Sale");
        saleInfoPane.getChildren().setAll(salesfxml);
    }
    
}
