package lk.ijse.lsgmanagementsystem.controller;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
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
import javafx.scene.control.DatePicker;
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
    private Button btnExportSales;

    @FXML
    private Button btnExportStock;

    @FXML
    private Button btnPreviewInvoice;

    @FXML
    private Button btnPreviewEvents;

    @FXML
    private Button btnPreviewFunds;

    @FXML
    private Button btnPreviewMembers;

    @FXML
    private Button btnPreviewSales;

    @FXML
    private Button btnPreviewStock;

    @FXML
    private Button btnExportInvoices;


    @FXML
    private ComboBox<EventPaTable> cmbEventFilter;

    @FXML
    private ComboBox<Districts> cmbMemberFilter;

    @FXML
    private ComboBox<String> cmbSaleSelect;

    @FXML
    private ComboBox<String> cmbInvoiceFilter;
    
    
    @FXML
    private DatePicker endDate;

    @FXML
    private DatePicker startDate;

    @FXML
    private AnchorPane reportsAnchor;

    @FXML
    private GridPane reportsGrid;
    

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        memberbox();
        setEvents();
        getSalesItems();
    }
    
    //---------------PREVIEW AND EXPORT EVENTS----------------------------------
    
    @FXML
    void handleExportEventsPdf(ActionEvent event) {
        if (cmbEventFilter.getSelectionModel().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Select event to export").show();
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

    //------------MEMBERS IN EVERY DISTRICT (PREVIEW AND EXPORT)----------------
    
    private void memberbox() {
        cmbMemberFilter.getItems().addAll(Districts.values());
        cmbMemberFilter.setValue(Districts.COLOMBO);

    }
    private void exportMembersPdf(String type) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Event Report PDF");
            fileChooser.setInitialFileName(type == null
                    ? "member_report.pdf" : "members" + type + ".pdf");
            fileChooser.getExtensionFilters().
                    add(new FileChooser.
                            ExtensionFilter("PDF Files (*.pdf)", "*.pdf"));

            Window owner = (reportsAnchor != null
                    && reportsAnchor.getScene() != null)
                    ? reportsAnchor.getScene().getWindow()
                    : null;

            File file = fileChooser.showSaveDialog(owner);
            if (file != null) {
                JasperPrint jp = buildMembersReport();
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
    
    private JasperPrint buildMembersReport() throws Exception {
        Map<String, Object> params = null;
        JasperReport jr = null;
        if (!cmbMemberFilter.getSelectionModel().isEmpty()) {
            int districtId = cmbMemberFilter.getValue().getIndex();
            Connection conn = null;

            try {

                conn = DBConnection.getInstance().getconnection();

                InputStream inputStream = getClass().
                        getResourceAsStream("/Reports/Members.jrxml");

                jr = JasperCompileManager.compileReport(inputStream);

                params = new HashMap<>();
                params.put("district", districtId);
                JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);
                JasperViewer.viewReport(jp, false);

            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            }

        }

        return JasperFillManager.fillReport(jr, params, conn);
    }

    @FXML
    void handlePreviewMembers(ActionEvent event) throws Exception {
        if (cmbMemberFilter.getSelectionModel().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Select ditrict").show();
            return;
        }
        buildMembersReport();

    }
    
    @FXML
    void handleExportMembersPdf(ActionEvent event) {
        if (cmbMemberFilter.getSelectionModel().isEmpty()) {
            return;
        }
        String distric = cmbMemberFilter.getValue().name();
        String date = LocalDate.now().toString();
        exportMembersPdf(distric +" - "+date);
    }
//----------------EXPORT AND PREVIEW STOCK REPORT LEVEL-------------------------
    
    @FXML
    void handlePreviewStock(ActionEvent event) throws Exception {
        
       buildStockReport();
    }
    private JasperPrint buildStockReport() throws Exception {
        Map<String, Object> params = null;
        JasperReport jr = null;       
        Connection conn = null;

        try {

            conn = DBConnection.getInstance().getconnection();

            InputStream inputStream = getClass().
                    getResourceAsStream("/Reports/Stock.jrxml");
            
            jr = JasperCompileManager.compileReport(inputStream);

            params = new HashMap<>();
             params.put("user", "Saman Balasuriya");
            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);
            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

        return JasperFillManager.fillReport(jr, params, conn);
    }

    
    @FXML
    void handleExportStockPdf(ActionEvent event) {
        
        String date = LocalDate.now().toString();
        exportStockPdf(date);
    }
    private void exportStockPdf(String type) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Stock Report PDF");
            fileChooser.setInitialFileName(type == null
                    ? "stock_report.pdf" : "stock_" + type + ".pdf");
            fileChooser.getExtensionFilters().
                    add(new FileChooser.ExtensionFilter("PDF Files (*.pdf)", "*.pdf"));

            Window owner = (reportsAnchor != null
                    && reportsAnchor.getScene() != null)
                    ? reportsAnchor.getScene().getWindow()
                    : null;

            File file = fileChooser.showSaveDialog(owner);
            if (file != null) {
                JasperPrint jp = buildStockReport();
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
    

    private JasperPrint buildFundReport() throws Exception {
        LocalDate sdate = startDate.getValue();
        LocalDate edate = endDate.getValue();
        
        Date sDate = Date.valueOf(sdate);
        Date eDate = Date.valueOf(edate);
        
        Map<String, Object> params = null;
        JasperReport jr = null;
        Connection conn = null;

        try {

            conn = DBConnection.getInstance().getconnection();

            InputStream inputStream = getClass().
                    getResourceAsStream("/Reports/FundReport.jrxml");

            jr = JasperCompileManager.compileReport(inputStream);

            params = new HashMap<>();
            params.put("date1", sDate);
            params.put("date2", eDate);
            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);
            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

        return JasperFillManager.fillReport(jr, params, conn);
    }
    @FXML
    void handlePreviewFunds(ActionEvent event) throws Exception {
        if(startDate.getValue()== null & endDate.getValue()==null){
            return;
        }
        if(startDate.getValue().isAfter(endDate.getValue())){
            new Alert(Alert.AlertType.ERROR, "Invalid date range").show();
            return;
        }
        buildFundReport();
    }
    private void exportFundPdf(String type) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Fund Contribution PDF");
            fileChooser.setInitialFileName("Fund_" + type + ".pdf");
            fileChooser.getExtensionFilters().
                    add(new FileChooser.ExtensionFilter("PDF Files (*.pdf)", "*.pdf"));

            Window owner = (reportsAnchor != null
                    && reportsAnchor.getScene() != null)
                    ? reportsAnchor.getScene().getWindow()
                    : null;

            File file = fileChooser.showSaveDialog(owner);
            if (file != null) {
                JasperPrint jp = buildFundReport() ;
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
    
    @FXML
    void handleExportFundsPdf(ActionEvent event) {
        if (startDate.getValue() == null & endDate.getValue() == null) {
            return;
        }
        if (startDate.getValue().isAfter(endDate.getValue())) {
            new Alert(Alert.AlertType.ERROR, "Invalid date range").show();
            return;
        }
        
        String date = LocalDate.now().toString();
        exportFundPdf(date);
        
    }

    
    //------------------sale invoice print--------------------------------------

    private JasperPrint buildSaleInvoicesReport() throws Exception {
        Map<String, Object> params = null;
        JasperReport jr = null;
        Connection conn = null;
        String strId = cmbInvoiceFilter.getValue();
        int sId = Integer.parseInt(strId.substring(1, 4));
        try {

            conn = DBConnection.getInstance().getconnection();

            InputStream inputStream = getClass().
                    getResourceAsStream("/Reports/SaleBill.jrxml");

            jr = JasperCompileManager.compileReport(inputStream);

            params = new HashMap<>();
            params.put("SALEID", sId);
            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);
            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

        return JasperFillManager.fillReport(jr, params, conn);
    }
    @FXML
    void handlePreviewInvoice(ActionEvent event) throws Exception {
        if(cmbInvoiceFilter.getSelectionModel().isEmpty()){
            return;
        }
        buildSaleInvoicesReport();
    }
    @FXML
    void handleExportInvoicePdf(ActionEvent event) {
        
        if(!cmbInvoiceFilter.getSelectionModel().isEmpty()){
            
            String strId = cmbInvoiceFilter.getValue();
            String saleID = strId.substring(0,4);
            String date = LocalDate.now().toString();
            exportInvoicePdf(date+" - "+saleID);
        }
        
    }
    private void exportInvoicePdf(String type) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Invoice PDF");
            fileChooser.setInitialFileName("Invoice" + type + ".pdf");
            fileChooser.getExtensionFilters().
                    add(new FileChooser.ExtensionFilter("PDF Files (*.pdf)", "*.pdf"));

            Window owner = (reportsAnchor != null
                    && reportsAnchor.getScene() != null)
                    ? reportsAnchor.getScene().getWindow()
                    : null;

            File file = fileChooser.showSaveDialog(owner);
            if (file != null) {
                JasperPrint jp = buildSaleInvoicesReport();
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
    private void getSalesItems() {
        ObservableList<String> oblist = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String sql = """
            SELECT
                CONCAT('S', LPAD(s.sale_id, 3, '0')) AS sale_id,
                s.sale_date,
                m.full_name
            FROM sales s
            INNER JOIN member m ON s.member_id = m.member_id;
            """;

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                String id = rs.getString("sale_id");
                String memberName = rs.getString("full_name");
                Date date = rs.getDate("sale_date");

                oblist.add(id + " - " + date);
            }
            cmbInvoiceFilter.setItems(oblist);

            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }
    }
    
    private JasperPrint buildallSaleReport(int saleId) throws Exception {
        Map<String, Object> params = null;
        JasperReport jr = null;
        Connection conn = null;

        try {

            conn = DBConnection.getInstance().getconnection();

            InputStream inputStream = getClass().
                    getResourceAsStream("/Reports/sales.jrxml");

            jr = JasperCompileManager.compileReport(inputStream);

            params = new HashMap<>();
            params.put("SALE_ID", saleId);
            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);
            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

        return JasperFillManager.fillReport(jr, params, conn);
    }


   
    @FXML
    void handleExportSalesPdf(ActionEvent event) {
        Integer selectedSaleId = getSelectedSaleId(); 
        exportSalesPdf(selectedSaleId);
    }

    @FXML
    void handlePreviewSales(ActionEvent event) {
        Integer selectedSaleId = getSelectedSaleId();
        printInvoice(selectedSaleId);
    }
    
    private Integer getSelectedSaleId() {
        if (cmbSaleSelect == null || cmbSaleSelect.getValue() == null) {
            return null; // null or 0 returns all sales per your WHERE clause
        }
        String raw = cmbSaleSelect.getValue().toString().trim();
        if (raw.isEmpty() || raw.equalsIgnoreCase("All Sales")) {
            return null;
        }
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
        params.put("SALE_ID", saleId);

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

    
    

    

    
}
