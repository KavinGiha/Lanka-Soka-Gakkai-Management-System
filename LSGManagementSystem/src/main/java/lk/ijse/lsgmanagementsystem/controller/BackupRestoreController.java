package lk.ijse.lsgmanagementsystem.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import lk.ijse.lsgmanagementsystem.db.DBConnection;
import lk.ijse.lsgmanagementsystem.model.User;
import lk.ijse.lsgmanagementsystem.model.table.BackupLogTable;

public class BackupRestoreController  implements Initializable{
    @FXML
    private Button backupbtn;

    @FXML
    private Button restorebtn;
    
    @FXML
    private TextField backupLoccation;
    
    @FXML
    private TextField restoreLocation;
    
    @FXML
    private TableView<BackupLogTable> backupTable;
    
    @FXML
    private TableColumn<?, ?> dateT;

    @FXML
    private TableColumn<?, ?> doneT;

    @FXML
    private TableColumn<?, ?> fileT;

    @FXML
    private TableColumn<?, ?> idT;
    
     @FXML
    private TableColumn<?, ?> statusT;

    
    String path = null;
    String restorePath = null;
    User user = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        user = LoginController.getLoginuser();
        getAllEvents();
        {
            statusT.setStyle("-fx-text-fill:#66CD00;");
        }
    }
    @FXML
    void chooseBackupLocation(MouseEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();

        directoryChooser.setTitle("Choose Backup Location");

        File selectedDirectory = directoryChooser.showDialog(
                backupLoccation.getScene().getWindow()
        );

        if (selectedDirectory != null) {
            backupLoccation.setText(selectedDirectory.getAbsolutePath());
            path = selectedDirectory.getAbsolutePath();
        }
    }
    @FXML
    void clickBackupbtn(ActionEvent event) {
        if(path == null || path.isEmpty()){
            new Alert(Alert.AlertType.WARNING,
                    "Select a folder").show();
            return;
        }
        
        LocalDate date = LocalDate.now();
        
        String fileName = "lsg_Backup_" + date + ".sql";
//        String backupPath = "C:\\Users\\USER\\Documents\\LSGBackups\\lsg_backup.sql";
        String backupPath = path+File.separator+fileName;
        backup(backupPath ,fileName);
    }
    @FXML
    void chooseRestoreFile(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select SQL Backup File");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("SQL Files (*.sql)", "*.sql")
        );

        File selectedFile = fileChooser.showOpenDialog(
                restoreLocation.getScene().getWindow()
        );

        if (selectedFile != null) {
            restoreLocation.setText(selectedFile.getAbsolutePath());
            restorePath = selectedFile.getAbsolutePath();
            
        }
    }


    @FXML
    void clickRestorebtn(ActionEvent event) {
        if(restorePath == null || restorePath.isEmpty()){
            new Alert(Alert.AlertType.WARNING,"Selecet a backup file").show();
            return;
        }
        restoreDatabase(restorePath);

    }
    public static boolean restoreDatabase(String backupPath) {

        String username = "root";
        String password = "ijse@123";
        String database = "lsgsystem";

        File backupFile = new File(backupPath);

        if (!backupFile.exists() || !backupFile.isFile()) {
            System.out.println("Backup file does not exist!");
            return false;
        }

        ProcessBuilder processBuilder = new ProcessBuilder(
                "mysql",
                "-u" + username,
                "-p" + password
        );

        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();

            try (var outputStream = process.getOutputStream(); 
                    var inputStream = new java.io.FileInputStream(backupFile)) {

                inputStream.transferTo(outputStream);
            }

            StringBuilder output = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                new Alert(Alert.AlertType.INFORMATION,
                        "Datbase restored successfully").show();
                return true;
            } else {
                new Alert(Alert.AlertType.WARNING,
                        "Restored fail "+output).show();
                return false;
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            return false;
        }
    }

    private boolean backup(String path ,String file){
        String username = "root";
        String password = "ijse@123";
        String database = "lsgsystem";

        String mysqldump = "mysqldump";

        ProcessBuilder processBuilder = new ProcessBuilder(
                mysqldump,
                "-u" + username,
                "-p" + password,
                "--databases",
                database,
                "--set-gtid-purged=OFF",
                "--result-file=" + path
        );

        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                addTobackupLog(file);
                getAllEvents();
                System.out.println("Database backup successful!");
                
                return true;
            } else {
                System.out.println("Backup failed: " + output);
                return false;
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            return false;
        }

    }
    private void addTobackupLog(String path){
         LocalDateTime dateTime = LocalDateTime.now();
        try {
            Connection conn = DBConnection.getInstance().getconnection();
            String query = "INSERT INTO backup_log (user_id,file_name,"
                    + "backup_time,status) "
                    + "VALUES(?,?,?,?)";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1,user.getUser_id());
            stmt.setString(2, path);
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf(dateTime));
            stmt.setString(4, "Success");
            int result = stmt.executeUpdate();

            if (result > 0) {
                System.out.println("Backup log added successfully!");
                
            } else {
                System.out.println("Something went wrong!");
                
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            System.out.println("Something went wrong!");

        }
    }
    
    public void getAllEvents() {
        ObservableList<BackupLogTable> list = FXCollections.observableArrayList();
        try {

            Connection conn = DBConnection.getInstance().getconnection();
            String query = """
                           SELECT 
                               b.backup_id,
                               u.user_name,
                               b.file_name,
                               b.backup_time,
                               b.status
                           FROM backup_log b
                           INNER JOIN users u
                           ON b.user_id = u.user_id
                           ORDER BY b.backup_id DESC;
                           """;
            Statement stmt = conn.createStatement();

            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                
                String doneby = result.getString("user_name");
                String file = result.getString("file_name");
                String backupId = String.format("BA%03d",
                                    result.getInt("backup_id"));
                Timestamp backupTime = result.getTimestamp("backup_time");
                String time = backupTime.toString();
                String status = result.getString("status");
                
                list.add(new BackupLogTable(
                        backupId,
                        file,
                        doneby,
                        time,
                        status
                ));
                
                idT.setCellValueFactory(new PropertyValueFactory<>("id"));
                fileT.setCellValueFactory(new PropertyValueFactory<>("file"));
                dateT.setCellValueFactory(new PropertyValueFactory<>("time"));
                doneT.setCellValueFactory(new PropertyValueFactory<>("doneBy"));
                statusT.setCellValueFactory(new PropertyValueFactory<>("status"));
                
                backupTable.setItems(list);
            }

            stmt.close();
            //conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Something went wrong!");
        }


    }

   
}
