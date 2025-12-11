package ph.edu.dlsu.rsearch_v3;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        new CsvDataManager();

        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("LoginView.fxml"));
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root, 900, 600);

        scene.getStylesheets().add(Objects.
                requireNonNull(getClass().getResource("/ph/edu/dlsu/rsearch_v3/styles.css")).
                toExternalForm());

        stage.setTitle("LBYCPEI-EQ8");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}