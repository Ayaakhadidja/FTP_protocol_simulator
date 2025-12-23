package client;

import common.FTPConstants;
import java.util.Scanner;

/**
 * Command-line interface for FTP Client
 */
public class FTPClientUI {
    private FTPClient client;
    private Scanner scanner;
    private boolean running;
    
    public FTPClientUI() {
        this.client = new FTPClient();
        this.scanner = new Scanner(System.in);
        this.running = true;
    }
    
    public void start() {
        System.out.println("========================================");
        System.out.println("       FTP Client Application");
        System.out.println("========================================");
        System.out.println();
        
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            processChoice(choice);
        }
        
        scanner.close();
    }
    
    private void printMenu() {
        System.out.println("\n--- FTP Client Menu ---");
        System.out.println("1.  Connect to server");
        System.out.println("2.  Login");
        System.out.println("3.  List directory (ls)");
        System.out.println("4.  Print working directory (pwd)");
        System.out.println("5.  Change directory (cd)");
        System.out.println("6.  Go to parent directory (cd ..)");
        System.out.println("7.  Download file (get)");
        System.out.println("8.  Upload file (put)");
        System.out.println("9.  Create directory (mkdir)");
        System.out.println("10. Remove directory (rmdir)");
        System.out.println("11. Disconnect");
        System.out.println("12. Exit");
        System.out.print("\nEnter choice: ");
    }
    
    private void processChoice(String choice) {
        switch (choice) {
            case "1":
                connectToServer();
                break;
            case "2":
                login();
                break;
            case "3":
                client.list();
                break;
            case "4":
                client.pwd();
                break;
            case "5":
                changeDirectory();
                break;
            case "6":
                client.cdup();
                break;
            case "7":
                downloadFile();
                break;
            case "8":
                uploadFile();
                break;
            case "9":
                createDirectory();
                break;
            case "10":
                removeDirectory();
                break;
            case "11":
                client.disconnect();
                break;
            case "12":
                exit();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    private void connectToServer() {
        System.out.print("Enter server address (default: localhost): ");
        String host = scanner.nextLine().trim();
        if (host.isEmpty()) {
            host = "localhost";
        }
        
        System.out.print("Enter port (default: " + FTPConstants.CONTROL_PORT + "): ");
        String portStr = scanner.nextLine().trim();
        int port = portStr.isEmpty() ? FTPConstants.CONTROL_PORT : Integer.parseInt(portStr);
        
        if (client.connect(host, port)) {
            System.out.println("Connected successfully!");
        } else {
            System.out.println("Connection failed.");
        }
    }
    
    private void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        if (client.login(username, password)) {
            System.out.println("Login successful!");
        } else {
            System.out.println("Login failed.");
        }
    }
    
    private void changeDirectory() {
        System.out.print("Enter directory path: ");
        String directory = scanner.nextLine().trim();
        
        if (!directory.isEmpty()) {
            client.cwd(directory);
        }
    }
    
    private void downloadFile() {
        System.out.print("Enter remote filename: ");
        String remoteFile = scanner.nextLine().trim();
        
        System.out.print("Enter local filename (or press Enter for same name): ");
        String localFile = scanner.nextLine().trim();
        if (localFile.isEmpty()) {
            localFile = remoteFile;
        }
        
        if (!remoteFile.isEmpty()) {
            if (client.retrieveFile(remoteFile, localFile)) {
                System.out.println("File downloaded successfully!");
            } else {
                System.out.println("Download failed.");
            }
        }
    }
    
    private void uploadFile() {
        System.out.print("Enter local filename: ");
        String localFile = scanner.nextLine().trim();
        
        System.out.print("Enter remote filename (or press Enter for same name): ");
        String remoteFile = scanner.nextLine().trim();
        if (remoteFile.isEmpty()) {
            remoteFile = new java.io.File(localFile).getName();
        }
        
        if (!localFile.isEmpty()) {
            if (client.storeFile(localFile, remoteFile)) {
                System.out.println("File uploaded successfully!");
            } else {
                System.out.println("Upload failed.");
            }
        }
    }
    
    private void createDirectory() {
        System.out.print("Enter directory name: ");
        String dirname = scanner.nextLine().trim();
        
        if (!dirname.isEmpty()) {
            client.mkd(dirname);
        }
    }
    
    private void removeDirectory() {
        System.out.print("Enter directory name: ");
        String dirname = scanner.nextLine().trim();
        
        if (!dirname.isEmpty()) {
            client.rmd(dirname);
        }
    }
    
    private void exit() {
        System.out.println("Disconnecting...");
        client.disconnect();
        System.out.println("Goodbye!");
        running = false;
    }
    
    public static void main(String[] args) {
        FTPClientUI ui = new FTPClientUI();
        ui.start();
    }
}