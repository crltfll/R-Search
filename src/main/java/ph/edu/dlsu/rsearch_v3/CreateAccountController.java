package ph.edu.dlsu.rsearch_v3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;
import java.io.IOException;
import java.util.Objects;

public class CreateAccountController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button signInButton;

    private final CsvDataManager dataManager = new CsvDataManager();

    @FXML
    private void handleCreateAccount() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username and password cannot be empty.");
            return;
        }

        if (dataManager.userExists(username)) {
            errorLabel.setText("Username is already taken. Please choose another.");
            return;
        }

        int newId = dataManager.readAllUsers().stream()
                .mapToInt(User::getUserId).max().orElse(0) + 1;

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        StudentUser newUser = new StudentUser(newId, username, hashedPassword, "student");

        dataManager.addUser(newUser);
        dataManager.logActivity(username, "Account Created", "New student account registered via public form.");

        showAlert();
        handleSignIn();
    }

    @FXML
    private void handleSignIn() {
        try {
            Stage stage = (Stage) signInButton.getScene().getWindow();
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("LoginView.fxml")));
            Scene scene = stage.getScene();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText("Account created successfully! You can now log in.");
        alert.showAndWait();
    }
}