package ph.edu.dlsu.rsearch_v3;

public class ActivityLog {
    private final String timestamp;
    private final String username;
    private final String action;
    private final String details;

    public ActivityLog(String timestamp, String username, String action, String details) {
        this.timestamp = timestamp;
        this.username = username;
        this.action = action;
        this.details = details;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getUsername() {
        return username;
    }

    public String getAction() {
        return action;
    }

    public String getDetails() {
        return details;
    }
}