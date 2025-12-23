package client;

import common.FTPConstants;
import java.io.*;
import java.net.Socket;

/**
 * FTP Client implementation - Part 1
 * Contains connection, authentication, and basic operations
 */
public class FTPClient {
    private Socket controlSocket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String currentServer;
    private int currentPort;
    private boolean connected;
    
    public FTPClient() {
        this.connected = false;
    }
    
    /**
     * Connect to FTP server
     */
    public boolean connect(String host, int port) {
        try {
            controlSocket = new Socket(host, port);
            reader = new BufferedReader(new InputStreamReader(controlSocket.getInputStream()));
            writer = new PrintWriter(controlSocket.getOutputStream(), true);
            
            currentServer = host;
            currentPort = port;
            connected = true;
            
            // Read welcome message
            String response = readResponse();
            System.out.println(response);
            
            return response.startsWith("220");
        } catch (IOException e) {
            System.err.println("Connection failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Login with username and password
     */
    public boolean login(String username, String password) {
        if (!connected) {
            System.out.println("Not connected to server");
            return false;
        }
        
        try {
            // Send USER command
            sendCommand(FTPConstants.USER + " " + username);
            String response = readResponse();
            System.out.println(response);
            
            if (!response.startsWith("331")) {
                return false;
            }
            
            // Send PASS command
            sendCommand(FTPConstants.PASS + " " + password);
            response = readResponse();
            System.out.println(response);
            
            return response.startsWith("230");
        } catch (IOException e) {
            System.err.println("Login failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get current working directory
     */
    public String pwd() {
        try {
            sendCommand(FTPConstants.PWD);
            String response = readResponse();
            System.out.println(response);
            return response;
        } catch (IOException e) {
            System.err.println("PWD failed: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Change working directory
     */
    public boolean cwd(String directory) {
        try {
            sendCommand(FTPConstants.CWD + " " + directory);
            String response = readResponse();
            System.out.println(response);
            return response.startsWith("250");
        } catch (IOException e) {
            System.err.println("CWD failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Change to parent directory
     */
    public boolean cdup() {
        try {
            sendCommand(FTPConstants.CDUP);
            String response = readResponse();
            System.out.println(response);
            return response.startsWith("250");
        } catch (IOException e) {
            System.err.println("CDUP failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * List directory contents
     */
    public boolean list() {
        try {
            // Enter passive mode
            DataConnection dataConn = enterPassiveMode();
            if (dataConn == null) {
                return false;
            }
            
            // Send LIST command
            sendCommand(FTPConstants.LIST);
            String response = readResponse();
            System.out.println(response);
            
            if (!response.startsWith("150")) {
                return false;
            }
            
            // Connect and read data
            Socket dataSocket = dataConn.connect();
            BufferedReader dataReader = new BufferedReader(
                new InputStreamReader(dataSocket.getInputStream()));
            
            String line;
            System.out.println("\nDirectory listing:");
            System.out.println("--------------------------------------------------");
            while ((line = dataReader.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println("--------------------------------------------------");
            
            dataReader.close();
            dataSocket.close();
            
            // Read completion response
            response = readResponse();
            System.out.println(response);
            
            return response.startsWith("226");
        } catch (IOException e) {
            System.err.println("LIST failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Create directory
     */
    public boolean mkd(String dirname) {
        try {
            sendCommand(FTPConstants.MKD + " " + dirname);
            String response = readResponse();
            System.out.println(response);
            return response.startsWith("257");
        } catch (IOException e) {
            System.err.println("MKD failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Remove directory
     */
    public boolean rmd(String dirname) {
        try {
            sendCommand(FTPConstants.RMD + " " + dirname);
            String response = readResponse();
            System.out.println(response);
            return response.startsWith("250");
        } catch (IOException e) {
            System.err.println("RMD failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Disconnect from server
     */
    public void disconnect() {
        if (!connected) {
            return;
        }
        
        try {
            sendCommand(FTPConstants.QUIT);
            String response = readResponse();
            System.out.println(response);
            
            reader.close();
            writer.close();
            controlSocket.close();
            connected = false;
        } catch (IOException e) {
            System.err.println("Disconnect error: " + e.getMessage());
        }
    }
    
    public boolean retrieveFile(String remoteFile, String localFile) {
        try {
            // Enter passive mode
            DataConnection dataConn = enterPassiveMode();
            if (dataConn == null) {
                return false;
            }
            
            // Send RETR command
            sendCommand(FTPConstants.RETR + " " + remoteFile);
            String response = readResponse();
            System.out.println(response);
            
            if (!response.startsWith("150")) {
                return false;
            }
            
            // Connect and receive file
            Socket dataSocket = dataConn.connect();
            InputStream dataIn = dataSocket.getInputStream();
            FileOutputStream fos = new FileOutputStream(localFile);
            
            byte[] buffer = new byte[FTPConstants.BUFFER_SIZE];
            int bytesRead;
            long totalBytes = 0;
            
            while ((bytesRead = dataIn.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
                totalBytes += bytesRead;
            }
            
            fos.close();
            dataIn.close();
            dataSocket.close();
            
            System.out.println("Downloaded " + totalBytes + " bytes");
            
            // Read completion response
            response = readResponse();
            System.out.println(response);
            
            return response.startsWith("226");
        } catch (IOException e) {
            System.err.println("RETR failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Upload file to server
     */
    public boolean storeFile(String localFile, String remoteFile) {
        try {
            File file = new File(localFile);
            if (!file.exists()) {
                System.out.println("Local file not found: " + localFile);
                return false;
            }
            
            // Enter passive mode
            DataConnection dataConn = enterPassiveMode();
            if (dataConn == null) {
                return false;
            }
            
            // Send STOR command
            sendCommand(FTPConstants.STOR + " " + remoteFile);
            String response = readResponse();
            System.out.println(response);
            
            if (!response.startsWith("150")) {
                return false;
            }
            
            // Connect and send file
            Socket dataSocket = dataConn.connect();
            OutputStream dataOut = dataSocket.getOutputStream();
            FileInputStream fis = new FileInputStream(file);
            
            byte[] buffer = new byte[FTPConstants.BUFFER_SIZE];
            int bytesRead;
            long totalBytes = 0;
            
            while ((bytesRead = fis.read(buffer)) != -1) {
                dataOut.write(buffer, 0, bytesRead);
                totalBytes += bytesRead;
            }
            
            fis.close();
            dataOut.flush();
            dataOut.close();
            dataSocket.close();
            
            System.out.println("Uploaded " + totalBytes + " bytes");
            
            // Read completion response
            response = readResponse();
            System.out.println(response);
            
            return response.startsWith("226");
        } catch (IOException e) {
            System.err.println("STOR failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Enter passive mode and get data connection info
     */
    private DataConnection enterPassiveMode() throws IOException {
        sendCommand(FTPConstants.PASV);
        String response = readResponse();
        System.out.println(response);
        
        if (!response.startsWith("227")) {
            return null;
        }
        
        // Parse PASV response: 227 Entering Passive Mode (h1,h2,h3,h4,p1,p2)
        int start = response.indexOf('(');
        int end = response.indexOf(')');
        String[] parts = response.substring(start + 1, end).split(",");
        
        String host = parts[0] + "." + parts[1] + "." + parts[2] + "." + parts[3];
        int port = Integer.parseInt(parts[4]) * 256 + Integer.parseInt(parts[5]);
        
        return new DataConnection(host, port);
    }
    
    /**
     * Send command to server
     */
    private void sendCommand(String command) {
        writer.println(command);
        writer.flush();
    }
    
    /**
     * Read response from server
     */
    private String readResponse() throws IOException {
        return reader.readLine();
    }
    
    /**
     * Helper class for data connections
     */
    private static class DataConnection {
        private String host;
        private int port;
        
        public DataConnection(String host, int port) {
            this.host = host;
            this.port = port;
        }
        
        public Socket connect() throws IOException {
            return new Socket(host, port);
        }
    }
}