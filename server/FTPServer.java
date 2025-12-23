package server;

import common.FTPConstants;
import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Main FTP Server class
 */
public class FTPServer {
    private ServerSocket serverSocket;
    private UserManager userManager;
    private boolean running;
    
    public FTPServer() {
        this.userManager = new UserManager();
        this.running = false;
        initializeServerRoot();
    }
    
    /**
     * Initialize the server root directory
     */
    private void initializeServerRoot() {
        File root = new File(FTPConstants.SERVER_ROOT);
        if (!root.exists()) {
            root.mkdirs();
            System.out.println("Created server root directory: " + FTPConstants.SERVER_ROOT);
        }
    }
    
    /**
     * Start the FTP server
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(FTPConstants.CONTROL_PORT);
            running = true;
            System.out.println("FTP Server started on port " + FTPConstants.CONTROL_PORT);
            System.out.println("Server root: " + new File(FTPConstants.SERVER_ROOT).getAbsolutePath());
            System.out.println("Waiting for connections...");
            
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected: " + clientSocket.getInetAddress());
                    
                    ClientHandler handler = new ClientHandler(clientSocket, userManager);
                    Thread thread = new Thread(handler);
                    thread.start();
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not start server: " + e.getMessage());
        }
    }
    
    /**
     * Stop the FTP server
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            System.out.println("FTP Server stopped");
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        FTPServer server = new FTPServer();
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            server.stop();
        }));
        
        server.start();
    }
}