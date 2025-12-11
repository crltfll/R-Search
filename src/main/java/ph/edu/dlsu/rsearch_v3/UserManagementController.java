package ph.edu.dlsu.rsearch_v3;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.mindrot.jbcrypt.BCrypt;
import java.util.Optional;

public class UserManagementController {
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> userIdColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> userTypeColumn;
    @FXML private Button logoutButton;
    private AdminDashboardController mainController;

    private CsvDataManager csvDataManager;

    @FXML
    public void initialize() {
        csvDataManager = new CsvDataManager();
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        userTypeColumn.setCellValueFactory(new PropertyValueFactory<>("userType"));
        loadUsers();
    }

    @FXML
    private void handleLogout() {
        // Delegate call to the main controller's public logout method
        if (mainController != null) {
            mainController.handleLogout();
        }
    }

    private void loadUsers() {
        usersTable.setItems(FXCollections.observableArrayList(csvDataManager.readAllUsers()));
    }

    @FXML
    private void handleAddUser() {
        Dialog<User> dialog = createUserDialog(null);
        Optional<User> result = dialog.showAndWait();
        result.ifPresent(user -> {
            int newId = csvDataManager.readAllUsers().stream()
                    .mapToInt(User::getUserId).max().orElse(0) + 1;

            User newUser;
            if ("admin".equalsIgnoreCase(user.getUserType())) {
                newUser = new AdminUser(newId, user.getUsername(), user.getHashedPassword(), "admin");
            } else {
                newUser = new StudentUser(newId, user.getUsername(), user.getHashedPassword(), "student");
            }
            csvDataManager.addUser(newUser);
            String currentUser = SessionManager.getInstance().getCurrentUser().getUsername();
            csvDataManager.logActivity(currentUser, "Added User", "Created new user: '" + newUser.getUsername() + "' with type '" + newUser.getUserType() + "'");
            loadUsers();
        });
    }

    @FXML
    private void handleEditUser() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            Dialog<User> dialog = createUserDialog(selectedUser);
            Optional<User> result = dialog.showAndWait();
            result.ifPresent(user -> {
                csvDataManager.updateUser(user);
                String currentUser = SessionManager.getInstance().getCurrentUser().getUsername();
                csvDataManager.logActivity(currentUser, "Edited User", "Edited user: '" + user.getUsername() + "'");
                loadUsers();
            });
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a user to edit.");
        }
    }

    @FXML
    private void handleDeleteUser() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            if (SessionManager.getInstance().getCurrentUser().getUserId() == selectedUser.getUserId()) {
                showAlert(Alert.AlertType.ERROR, "Action Not Allowed", "You cannot delete your own account.");
                return;
            }

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Deletion");
            alert.setHeaderText("Delete User: " + selectedUser.getUsername());
            alert.setContentText("Are you sure? This action cannot be undone.");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                String currentUser = SessionManager.getInstance().getCurrentUser().getUsername();
                csvDataManager.logActivity(currentUser, "Deleted User", "Deleted user: '" + selectedUser.getUsername() + "' (ID: " + selectedUser.getUserId() + ")");
                csvDataManager.deleteUser(selectedUser.getUserId());
                loadUsers();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a user to delete.");
        }
    }

    private Dialog<User> createUserDialog(User user) {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle(user == null ? "Add User" : "Edit User");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        ComboBox<String> userTypeComboBox = new ComboBox<>();
        userTypeComboBox.getItems().addAll("student", "admin");

        if (user != null) {
            usernameField.setText(user.getUsername());
            userTypeComboBox.setValue(user.getUserType());
            passwordField.setPromptText("Leave empty to keep current password");
        } else {
            userTypeComboBox.setValue("student");
            passwordField.setPromptText("Password (required for new user)");
        }

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label("User Type:"), 0, 2);
        grid.add(userTypeComboBox, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String password = passwordField.getText();
                String hashedPassword;

                if (user != null && password.isEmpty()) {
                    hashedPassword = user.getHashedPassword();
                } else if (user == null && password.isEmpty()) {
                    showAlert(Alert.AlertType.ERROR, "Validation Error", "Password cannot be empty for a new user.");
                    return null;
                } else {
                    hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
                }

                int userId = (user == null) ? 0 : user.getUserId();
                String username = usernameField.getText();
                String userType = userTypeComboBox.getValue();

                if ("admin".equalsIgnoreCase(userType)) {
                    return new AdminUser(userId, username, hashedPassword, userType);
                } else {
                    return new StudentUser(userId, username, hashedPassword, userType);
                }
            }
            return null;
        });
        return dialog;
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setMainController(AdminDashboardController mainController) {
        this.mainController = mainController;
    }


}