package common;

/**
 * Common constants used across the FTP implementation
 */
public class FTPConstants {
    // FTP Commands
    public static final String USER = "USER";
    public static final String PASS = "PASS";
    public static final String PWD = "PWD";
    public static final String CWD = "CWD";
    public static final String CDUP = "CDUP";
    public static final String LIST = "LIST";
    public static final String RETR = "RETR";
    public static final String STOR = "STOR";
    public static final String QUIT = "QUIT";
    public static final String PASV = "PASV";
    public static final String SYST = "SYST";
    public static final String MKD = "MKD";
    public static final String RMD = "RMD";
    
    // FTP Response Codes
    public static final int READY = 220;
    public static final int GOODBYE = 221;
    public static final int TRANSFER_COMPLETE = 226;
    public static final int PASSIVE_MODE = 227;
    public static final int LOGIN_SUCCESS = 230;
    public static final int FILE_ACTION_OK = 250;
    public static final int PATHNAME_CREATED = 257;
    public static final int PASSWORD_REQUIRED = 331;
    public static final int FILE_STATUS_OK = 150;
    public static final int NOT_LOGGED_IN = 530;
    public static final int FILE_UNAVAILABLE = 550;
    public static final int COMMAND_NOT_IMPLEMENTED = 502;
    
    // Server Configuration
    public static final int CONTROL_PORT = 2121;
    public static final int BUFFER_SIZE = 4096;
    public static final String SERVER_ROOT = "./ftp_server_root/";
}