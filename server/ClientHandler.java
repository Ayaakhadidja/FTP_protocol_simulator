package server;

import common.FTPConstants;
import common.FTPResponse;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.*;

/**
 * Handles individual client connections
 * This is Part 1 - Contains setup, command processing, and authentication
 */
public class ClientHandler implements Runnable {
    private Socket controlSocket;
    private BufferedReader reader;
    private PrintWriter writer;
    private UserManager userManager;
    private String username;
    private boolean authenticated;
    private String currentDirectory;
    private ServerSocket dataServerSocket;
    private int dataPort;
    
    public ClientHandler(Socket socket, UserManager userManager) {
        this.controlSocket = socket;
        this.userManager = userManager;
        this.authenticated = false;
        this.currentDirectory = "/";
    }
    
    @Override
    public void run() {
        try {
            reader = new BufferedReader(new InputStreamReader(controlSocket.getInputStream()));
            writer = new PrintWriter(controlSocket.getOutputStream(), true);
            
            // Send welcome message
            writer.print(FTPResponse.ready());
            writer.flush();
            
            // Process commands
            String command;
            while ((command = reader.readLine()) != null) {
                System.out.println("Received: " + command);
                processCommand(command);
            }
        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            cleanup();
        }
    }
    
    private void processCommand(String commandLine) {
        String[] parts = commandLine.split(" ", 2);
        String command = parts[0].toUpperCase();
        String argument = parts.length > 1 ? parts[1] : "";
        
        switch (command) {
            case FTPConstants.USER:
                handleUser(argument);
                break;
            case FTPConstants.PASS:
                handlePass(argument);
                break;
            case FTPConstants.PWD:
                handlePwd();
                break;
            case FTPConstants.CWD:
                handleCwd(argument);
                break;
            case FTPConstants.CDUP:
                handleCdup();
                break;
            case FTPConstants.LIST:
                handleList();
                break;
            case FTPConstants.RETR:
                handleRetr(argument);
                break;
            case FTPConstants.STOR:
                handleStor(argument);
                break;
            case FTPConstants.PASV:
                handlePasv();
                break;
            case FTPConstants.SYST:
                handleSyst();
                break;
            case FTPConstants.MKD:
                handleMkd(argument);
                break;
            case FTPConstants.RMD:
                handleRmd(argument);
                break;
            case FTPConstants.QUIT:
                handleQuit();
                break;
            default:
                writer.print(FTPResponse.commandNotImplemented());
                writer.flush();
        }
    }
    
    private void handleUser(String username) {
        if (userManager.userExists(username)) {
            this.username = username;
            writer.print(FTPResponse.passwordRequired());
        } else {
            writer.print(FTPResponse.notLoggedIn());
        }
        writer.flush();
    }
    
    private void handlePass(String password) {
        if (username != null && userManager.authenticate(username, password)) {
            authenticated = true;
            writer.print(FTPResponse.loginSuccess());
        } else {
            writer.print(FTPResponse.notLoggedIn());
        }
        writer.flush();
    }
    
    private void handlePwd() {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        writer.print(FTPResponse.pathnameCreated(currentDirectory));
        writer.flush();
    }
    
    private void handleCwd(String directory) {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        
        String newPath = resolvePath(directory);
        File dir = new File(FTPConstants.SERVER_ROOT + newPath);
        
        if (dir.exists() && dir.isDirectory()) {
            currentDirectory = newPath;
            writer.print(FTPResponse.fileActionOk("CWD"));
        } else {
            writer.print(FTPResponse.fileUnavailable("Directory not found"));
        }
        writer.flush();
    }
    
    private void handleCdup() {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        
        if (!currentDirectory.equals("/")) {
            Path path = Paths.get(currentDirectory).getParent();
            currentDirectory = path != null ? path.toString().replace("\\", "/") : "/";
            if (!currentDirectory.startsWith("/")) {
                currentDirectory = "/" + currentDirectory;
            }
        }
        writer.print(FTPResponse.fileActionOk("CDUP"));
        writer.flush();
    }
    
    private void handleList() {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        
        if (dataServerSocket == null) {
            writer.print(FTPResponse.fileUnavailable("Use PASV first"));
            writer.flush();
            return;
        }
        
        try {
            writer.print(FTPResponse.fileStatusOk("Opening data connection for directory listing"));
            writer.flush();
            
            Socket dataSocket = dataServerSocket.accept();
            PrintWriter dataWriter = new PrintWriter(dataSocket.getOutputStream(), true);
            
            File dir = new File(FTPConstants.SERVER_ROOT + currentDirectory);
            File[] files = dir.listFiles();
            
            if (files != null) {
                for (File file : files) {
                    String type = file.isDirectory() ? "d" : "-";
                    String perms = "rwxr-xr-x";
                    String size = String.valueOf(file.length());
                    String name = file.getName();
                    dataWriter.println(type + perms + " 1 owner group " + size + " " + name);
                }
            }
            
            dataWriter.close();
            dataSocket.close();
            dataServerSocket.close();
            dataServerSocket = null;
            
            writer.print(FTPResponse.transferComplete());
            writer.flush();
        } catch (IOException e) {
            writer.print(FTPResponse.fileUnavailable("Error listing directory"));
            writer.flush();
        }
    }
    
    private void handleRetr(String filename) {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        
        if (dataServerSocket == null) {
            writer.print(FTPResponse.fileUnavailable("Use PASV first"));
            writer.flush();
            return;
        }
        
        File file = new File(FTPConstants.SERVER_ROOT + currentDirectory + "/" + filename);
        
        if (!file.exists() || !file.isFile()) {
            writer.print(FTPResponse.fileUnavailable("File not found"));
            writer.flush();
            return;
        }
        
        try {
            writer.print(FTPResponse.fileStatusOk("Opening data connection for " + filename));
            writer.flush();
            
            Socket dataSocket = dataServerSocket.accept();
            OutputStream dataOut = dataSocket.getOutputStream();
            
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[FTPConstants.BUFFER_SIZE];
            int bytesRead;
            
            while ((bytesRead = fis.read(buffer)) != -1) {
                dataOut.write(buffer, 0, bytesRead);
            }
            
            fis.close();
            dataOut.close();
            dataSocket.close();
            dataServerSocket.close();
            dataServerSocket = null;
            
            writer.print(FTPResponse.transferComplete());
            writer.flush();
        } catch (IOException e) {
            writer.print(FTPResponse.fileUnavailable("Error retrieving file"));
            writer.flush();
        }
    }
    
    private void handleStor(String filename) {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        
        if (dataServerSocket == null) {
            writer.print(FTPResponse.fileUnavailable("Use PASV first"));
            writer.flush();
            return;
        }
        
        File file = new File(FTPConstants.SERVER_ROOT + currentDirectory + "/" + filename);
        
        try {
            writer.print(FTPResponse.fileStatusOk("Ready to receive " + filename));
            writer.flush();
            
            Socket dataSocket = dataServerSocket.accept();
            InputStream dataIn = dataSocket.getInputStream();
            
            FileOutputStream fos = new FileOutputStream(file);
            byte[] buffer = new byte[FTPConstants.BUFFER_SIZE];
            int bytesRead;
            
            while ((bytesRead = dataIn.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
            
            fos.close();
            dataIn.close();
            dataSocket.close();
            dataServerSocket.close();
            dataServerSocket = null;
            
            writer.print(FTPResponse.transferComplete());
            writer.flush();
        } catch (IOException e) {
            writer.print(FTPResponse.fileUnavailable("Error storing file"));
            writer.flush();
        }
    }
    
    private void handlePasv() {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        
        try {
            dataServerSocket = new ServerSocket(0);
            dataPort = dataServerSocket.getLocalPort();
            
            String ip = controlSocket.getLocalAddress().getHostAddress().replace(".", ",");
            int p1 = dataPort / 256;
            int p2 = dataPort % 256;
            
            String response = String.format("227 Entering Passive Mode (%s,%d,%d)\r\n", ip, p1, p2);
            writer.print(response);
            writer.flush();
        } catch (IOException e) {
            writer.print(FTPResponse.fileUnavailable("Cannot enter passive mode"));
            writer.flush();
        }
    }
    
    private void handleSyst() {
        writer.print(FTPResponse.generate(215, "UNIX Type: L8"));
        writer.flush();
    }
    
    private void handleMkd(String dirname) {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        
        File dir = new File(FTPConstants.SERVER_ROOT + currentDirectory + "/" + dirname);
        if (dir.mkdir()) {
            writer.print(FTPResponse.pathnameCreated(currentDirectory + "/" + dirname));
        } else {
            writer.print(FTPResponse.fileUnavailable("Cannot create directory"));
        }
        writer.flush();
    }
    
    private void handleRmd(String dirname) {
        if (!authenticated) {
            writer.print(FTPResponse.notLoggedIn());
            writer.flush();
            return;
        }
        
        File dir = new File(FTPConstants.SERVER_ROOT + currentDirectory + "/" + dirname);
        if (dir.exists() && dir.isDirectory() && dir.delete()) {
            writer.print(FTPResponse.fileActionOk("RMD"));
        } else {
            writer.print(FTPResponse.fileUnavailable("Cannot remove directory"));
        }
        writer.flush();
    }
    
    private void handleQuit() {
        writer.print(FTPResponse.goodbye());
        writer.flush();
        cleanup();
    }
    
    private String resolvePath(String path) {
        if (path.startsWith("/")) {
            return path;
        }
        String newPath = currentDirectory.endsWith("/") 
            ? currentDirectory + path 
            : currentDirectory + "/" + path;
        return Paths.get(newPath).normalize().toString().replace("\\", "/");
    }
    
    private void cleanup() {
        try {
            if (dataServerSocket != null) dataServerSocket.close();
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (controlSocket != null) controlSocket.close();
        } catch (IOException e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }
    }
}