package ph.edu.dlsu.rsearch_v3;

import javafx.scene.Parent;

public abstract class User {
    private final int userId;
    private final String username;
    private final String hashedPassword;
    private final String userType;

    public User(int userId, String username, String hashedPassword, String userType) {
        this.userId = userId;
        this.username = username;
        this.hashedPassword = hashedPassword;
        this.userType = userType;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getHashedPassword() { return hashedPassword; }
    public String getUserType() { return userType; }

    public abstract Parent createDashboard();
}