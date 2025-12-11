package ph.edu.dlsu.rsearch_v3;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.util.Objects;

public class AdminUser extends User {
    public AdminUser(int userId, String username,
                     String hashedPassword, String userType) {
        super(userId, username, hashedPassword,
                userType);
    }

    @Override
    public Parent createDashboard() {
        try {
            java.net.URL resourceUrl = getClass().getResource("AdminDashboard.fxml");
            return FXMLLoader.load(Objects.requireNonNull(resourceUrl));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}