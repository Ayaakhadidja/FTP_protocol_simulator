package server;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages user authentication
 */
public class UserManager {
    private Map<String, String> users;
    
    public UserManager() {
        users = new HashMap<>();
        // Add default users
        users.put("admin", "admin123");
        users.put("user", "password");
        users.put("test", "test");
    }
    
    /**
     * Validates username and password
     */
    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        String storedPassword = users.get(username);
        return storedPassword != null && storedPassword.equals(password);
    }
    
    /**
     * Checks if username exists
     */
    public boolean userExists(String username) {
        return users.containsKey(username);
    }
    
    /**
     * Add a new user
     */
    public void addUser(String username, String password) {
        users.put(username, password);
    }
}