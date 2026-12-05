package lk.ijse.lsgmanagementsystem.controller;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.enums.Districts;
import lk.ijse.lsgmanagementsystem.model.table.EventPaTable;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class ReportsController implements Initializable{
    
    Connection conn;
    
    @FXML
    private Button btnExportEvents;

    @FXML
    private Button btnExportFunds;

    @FXML
    private Button btnExportMembers;

    @FXML
    private Button btnExportPurchases;

    @FXML
    private Button btnExportSales;

    @FXML
    private Button btnExportStock;

    @FXML
    private Button btnExportSummary;

    @FXML
    private Button btnPreviewEvents;

    @FXML
    private Button btnPreviewFunds;

    @FXML
    private Button btnPreviewMembers;

    @FXML
    private Button btnPreviewPurchases;

    @FXML
    private Button btnPreviewSales;

    @FXML
    private Button btnPreviewStock;

    @FXML
    private Button btnPreviewSummary;

    @FXML
    private ComboBox<String> cmbDistrictFilter;

    @FXML
    private ComboBox<EventPaTable> cmbEventFilter;

    @FXML
    private ComboBox<String> cmbFundFilter;

    @FXML
    private ComboBox<Districts> cmbMemberFilter;

    @FXML
    private ComboBox<String> cmbSaleSelect;

    @FXML
    private ComboBox<String> cmbStockFilter;

    @FXML
    private ComboBox<String> cmbSupplierFilter;

    @FXML
    private AnchorPane reportsAnchor;

    @FXML
    private GridPane reportsGrid;
    

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        memberbox();
        setEvents();
    }
    
    //---------------PREVIEW AND EXPORT EVENTS----------------------------------
    
    @FXML
    void handleExportEventsPdf(ActionEvent event) {
        if (cmbEventFilter.getSelectionModel().isEmpty()) {
            return;
        }
        String eventdate = cmbEventFilter.getValue().getDate().toString();
        String title = cmbEventFilter.getValue().getEvent();
        exportEventPdf(eventdate+" - "+title);
        
    }
    
    @FXML
    void handlePreviewEvents(ActionEvent event) throws Exception {
        if (cmbEventFilter.getSelectionModel().isEmpty()) {
            return;
        }
        buildEventsReport();

    }
    private void exportEventPdf(String type) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Event Report PDF");
            fileChooser.setInitialFileName(type == null ? 
                    "event_report.pdf" : "event" + type + ".pdf");
            fileChooser.getExtensionFilters().add(new FileChooser.
                    ExtensionFilter("PDF Files (*.pdf)", "*.pdf"));

            Window owner = (reportsAnchor != null && 
                    reportsAnchor.getScene() != null)
                    
                    ? reportsAnchor.getScene().getWindow()
                    : null;

            File file = fileChooser.showSaveDialog(owner);
            if (file != null) {
                JasperPrint jp = buildEventsReport();
                JasperExportManager.exportReportToPdfFile(jp, file.getAbsolutePath());
                new Alert(Alert.AlertType.INFORMATION, 
                        "PDF exported successfully:\n" 
                                + file.getAbsolutePath()).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Failed to export PDF: " + e.getMessage()).show();
        }
    }
    
    private JasperPrint buildEventsReport() throws Exception {
        Map<String, Object> params = null;
        JasperReport jr = null;
        if (!cmbEventFilter.getSelectionModel().isEmpty()) {
            int eventId = cmbEventFilter.getValue().getId();
            Connection conn = null;
            
            try {
               
                conn = DBConnection.getInstance().getconnection();

                InputStream inputStream = getClass().
                        getResourceAsStream("/Reports/EventParticipant.jrxml");

                jr = JasperCompileManager.compileReport(inputStream);

                params = new HashMap<>();
                params.put("event", eventId);
                JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);
                JasperViewer.viewReport(jp, false);
                
                

            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            }
            
        }
       
       return JasperFillManager.fillReport(jr, params, conn);
    }
    
    //--------------------------SET FILTERED EVENTS TO CHOISE BOX---------------

    private void setEvents() {
        ObservableList<EventPaTable> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = "SELECT * FROM events";
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                int eventid = result.getInt("event_id");
                String event = result.getString("title");
                Date date = result.getDate("event_date");
                EventPaTable et = new EventPaTable(event, date, eventid);
                oblist.add(et);
            }

            cmbEventFilter.setItems(oblist);

            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    @FXML
    void handleExportFundsPdf(ActionEvent event) {

    }

    @FXML
    void handleExportMembersPdf(ActionEvent event) {

    }

    @FXML
    void handleExportPurchasesPdf(ActionEvent event) {

    }

    
    //--------------------- Print Sales Invoices -------------------------------
//    @FXML
//    void handleExportSalesPdf(ActionEvent event) {
//
//    }
//    
//    @FXML
//    void handlePreviewSales(ActionEvent event) {
//        printInvoice(3);
//
//    }
//    private void printInvoice(int sales_id) {
//        try {
//
//            Connection conn = DBConnection.getInstance().getconnection();
//
//            InputStream inputStream = getClass().getResourceAsStream("/Reports/sales.jrxml");
//
//            JasperReport jr = JasperCompileManager.compileReport(inputStream);
//
//            Map<String, Object> params = new HashMap<>();
//            params.put("SALE_ID", sales_id);
//
//            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);
//
//            JasperViewer.viewReport(jp, false);
//
//        } catch (Exception e) {
//            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
//        }
//
//    }
    @FXML
    void handleExportSalesPdf(ActionEvent event) {
        Integer selectedSaleId = getSelectedSaleId(); // returns null or 0 for all sales, or a specific sale_id
        exportSalesPdf(selectedSaleId);
    }

    @FXML
    void handlePreviewSales(ActionEvent event) {
        Integer selectedSaleId = getSelectedSaleId();
        printInvoice(selectedSaleId);
    }
    private void select(){
        List<String> itemlist = new ArrayList<String>();
        ObservableList<String> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();

            String sql = """
            SELECT
                s.sale_id,
                COALESCE(m.full_name, CONCAT('Member #', s.member_id)) AS member_name,
                s.sale_date,
                s.total_amount
            FROM sales s
            LEFT JOIN member m ON s.member_id = m.member_id
            ORDER BY s.sale_id DESC
            """;

            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                int id = rs.getInt("sale_id");
                String memberName = rs.getString("member_name");
                String dateStr = rs.getDate("sale_date") != null ? rs.getDate("sale_date").toString() : "";
                String amountStr = rs.getBigDecimal("total_amount") != null ? rs.getBigDecimal("total_amount").toPlainString() : "0.00";

                String display = "#" + id + " - " + memberName + " (" + dateStr + " | LKR " + amountStr + ")";
                //cmbSaleSelect.add(new String(id, display));
            }
            oblist.addAll(itemlist);
            cmbSaleSelect.setItems(oblist);

            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }
    }
    private Integer getSelectedSaleId() {
        if (cmbSaleSelect == null || cmbSaleSelect.getValue() == null) {
            return null; // null or 0 returns all sales per your WHERE clause
        }
        String raw = cmbSaleSelect.getValue().toString().trim();
        if (raw.isEmpty() || raw.equalsIgnoreCase("All Sales")) {
            return null;
        }
        // Extracts leading digits if your ComboBox items look like "3 - Mevon Sithija" or just "3"
        String digitsOnly = raw.split("\\s+")[0].replace("#", "");
        try {
            return Integer.parseInt(digitsOnly);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private JasperPrint buildSalesReport(Integer saleId) throws Exception {
        Connection conn = DBConnection.getInstance().getconnection();

        InputStream inputStream = getClass().getResourceAsStream("/Reports/sales.jrxml");
        if (inputStream == null) {
            inputStream = getClass().getResourceAsStream("/Reports/sales.jrxml");
        }
        if (inputStream == null) {
            throw new IllegalStateException("Could not find sales.jrxml in classpath (/Reports/sales.jrxml)");
        }

        JasperReport jr = JasperCompileManager.compileReport(inputStream);

        Map<String, Object> params = new HashMap<>();
        params.put("SALE_ID", saleId); // matches <parameter name="SALE_ID" .../> in sales.jrxml

        return JasperFillManager.fillReport(jr, params, conn);
    }

    private void printInvoice(Integer salesId) {
        try {
            JasperPrint jp = buildSalesReport(salesId);
            JasperViewer.viewReport(jp, false);
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to preview report: " + e.getMessage()).show();
        }
    }

    private void exportSalesPdf(Integer salesId) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Sales Report PDF");
            fileChooser.setInitialFileName(salesId == null ? "sales_report.pdf" : "sales_" + salesId + ".pdf");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files (*.pdf)", "*.pdf"));

            Window owner = (reportsAnchor != null && reportsAnchor.getScene() != null)
                    ? reportsAnchor.getScene().getWindow()
                    : null;

            File file = fileChooser.showSaveDialog(owner);
            if (file != null) {
                JasperPrint jp = buildSalesReport(salesId);
                JasperExportManager.exportReportToPdfFile(jp, file.getAbsolutePath());
                new Alert(Alert.AlertType.INFORMATION, "PDF exported successfully:\n" + file.getAbsolutePath()).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to export PDF: " + e.getMessage()).show();
        }
    }
    

    @FXML
    void handleExportStockPdf(ActionEvent event) {
        
    }

    @FXML
    void handleExportSummaryPdf(ActionEvent event) {

    }

    
    @FXML
    void handlePreviewFunds(ActionEvent event) {

    }
    
    private void memberbox(){
        cmbMemberFilter.getItems().addAll(Districts.values());
        cmbMemberFilter.setValue(Districts.COLOMBO);
        
    }
    @FXML
    void handlePreviewMembers(ActionEvent event) {
        if(cmbMemberFilter.getSelectionModel().isEmpty()){
            return;
        }
        int districtId = cmbMemberFilter.getValue().getIndex();
        try {

            Connection conn = DBConnection.getInstance().getconnection();

            InputStream inputStream = getClass().getResourceAsStream("/Reports/Members.jrxml");

            JasperReport jr = JasperCompileManager.compileReport(inputStream);

            Map<String, Object> params = new HashMap<>();
            params.put("district", districtId);
            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);

            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
        
    }

    @FXML
    void handlePreviewPurchases(ActionEvent event) {

    }

    @FXML
    void handlePreviewStock(ActionEvent event) {
        try {

            Connection conn = DBConnection.getInstance().getconnection();

            InputStream inputStream = getClass().getResourceAsStream("/Reports/Stock.jrxml");

            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            Map<String, Object> params = new HashMap<>();
            params.put("user", "Saman Balasuriya");
            JasperPrint jp = JasperFillManager.fillReport(jr,params, conn);

            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    @FXML
    void handlePreviewSummary(ActionEvent event) {

    }
    
}
