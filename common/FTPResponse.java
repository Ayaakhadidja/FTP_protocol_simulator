package common;

/**
 * Utility class for generating FTP responses
 */
public class FTPResponse {
    
    public static String generate(int code, String message) {
        return code + " " + message + "\r\n";
    }
    
    public static String ready() {
        return generate(FTPConstants.READY, "FTP Server Ready");
    }
    
    public static String goodbye() {
        return generate(FTPConstants.GOODBYE, "Goodbye");
    }
    
    public static String loginSuccess() {
        return generate(FTPConstants.LOGIN_SUCCESS, "User logged in");
    }
    
    public static String passwordRequired() {
        return generate(FTPConstants.PASSWORD_REQUIRED, "Password required");
    }
    
    public static String notLoggedIn() {
        return generate(FTPConstants.NOT_LOGGED_IN, "Not logged in");
    }
    
    public static String fileActionOk(String action) {
        return generate(FTPConstants.FILE_ACTION_OK, action + " command successful");
    }
    
    public static String fileStatusOk(String message) {
        return generate(FTPConstants.FILE_STATUS_OK, message);
    }
    
    public static String transferComplete() {
        return generate(FTPConstants.TRANSFER_COMPLETE, "Transfer complete");
    }
    
    public static String fileUnavailable(String reason) {
        return generate(FTPConstants.FILE_UNAVAILABLE, reason);
    }
    
    public static String commandNotImplemented() {
        return generate(FTPConstants.COMMAND_NOT_IMPLEMENTED, "Command not implemented");
    }
    
    public static String pathnameCreated(String path) {
        return generate(FTPConstants.PATHNAME_CREATED, "\"" + path + "\" created");
    }
}