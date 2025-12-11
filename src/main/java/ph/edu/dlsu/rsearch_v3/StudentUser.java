package ph.edu.dlsu.rsearch_v3;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;
import java.util.Objects;

public class StudentUser extends User {
    public StudentUser(int userId, String username, String hashedPassword, String userType) {
        super(userId, username, hashedPassword, userType);
    }

    @Override
    public Parent createDashboard() {
        try {
            java.net.URL resourceUrl = getClass().getResource("StudentDashboard.fxml");
            return FXMLLoader.load(Objects.requireNonNull(resourceUrl));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}