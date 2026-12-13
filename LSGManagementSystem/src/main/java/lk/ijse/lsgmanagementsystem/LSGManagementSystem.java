package lk.ijse.lsgmanagementsystem;

import java.io.IOException;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LSGManagementSystem extends Application{

    private static Scene scene;

    @Override
    public void start(Stage stage) throws Exception {
        scene = new Scene(LoadFxml("Layout"),1280,720);
        stage.setScene(scene);
//        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
        stage.setResizable(false);
        stage.show();
    }

    public static Parent LoadFxml(String fxml) throws IOException {
        FXMLLoader fxmlloader = new FXMLLoader(LSGManagementSystem.class.getResource("/views/" + fxml + ".fxml"));
        return fxmlloader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
