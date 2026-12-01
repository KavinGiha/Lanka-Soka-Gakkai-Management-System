package lk.ijse.lsgmanagementsystem.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;

public class BackupRestoreController  implements Initializable{
    @FXML
    private Button backupbtn;

    @FXML
    private Button restorebtn;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }
    @FXML
    void clickBackupbtn(ActionEvent event) {
        String backupPath = "C:\\Users\\USER\\Documents\\LSGBackups\\lsg_backup.sql";
       
        boolean isSuccessful
                = backup(backupPath);

        if (isSuccessful) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Backup completed successfully!").show();
        } else {
            new Alert(Alert.AlertType.ERROR,
                    "Databse backup failed").show();
        }

    }
    

    @FXML
    void clickRestorebtn(ActionEvent event) {
        restoreDatabase("C:\\Users\\USER\\Documents\\LSGBackups\\lsg_backup.sql");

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

            // Send SQL backup file to MySQL
            try (var outputStream = process.getOutputStream(); var inputStream = new java.io.FileInputStream(backupFile)) {

                inputStream.transferTo(outputStream);
            }

            // Read MySQL output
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
                System.out.println("Database restored successfully!");
                return true;
            } else {
                System.out.println("Restore failed: " + output);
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

    private boolean backup(String path){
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
}
