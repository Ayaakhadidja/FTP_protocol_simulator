package test;

import client.FTPClient;
import common.FTPConstants;
import java.io.*;

/**
 * Test class for FTP functionality
 */
public class FTPTest {
    
    public static void main(String[] args) {
        System.out.println("Starting FTP Client Tests...\n");
        
        FTPClient client = new FTPClient();
        
        // Test 1: Connection
        System.out.println("Test 1: Connecting to server...");
        if (client.connect("localhost", FTPConstants.CONTROL_PORT)) {
            System.out.println("✓ Connection successful\n");
        } else {
            System.out.println("✗ Connection failed\n");
            return;
        }
        
        // Test 2: Login
        System.out.println("Test 2: Logging in...");
        if (client.login("admin", "admin123")) {
            System.out.println("✓ Login successful\n");
        } else {
            System.out.println("✗ Login failed\n");
            return;
        }
        
        // Test 3: Print working directory
        System.out.println("Test 3: Print working directory...");
        client.pwd();
        System.out.println();
        
        // Test 4: Create test file
        System.out.println("Test 4: Creating test file...");
        createTestFile("test_upload.txt", "Hello from FTP client!");
        System.out.println("✓ Test file created\n");
        
        // Test 5: Upload file
        System.out.println("Test 5: Uploading file...");
        if (client.storeFile("test_upload.txt", "uploaded_file.txt")) {
            System.out.println("✓ Upload successful\n");
        } else {
            System.out.println("✗ Upload failed\n");
        }
        
        // Test 6: List directory
        System.out.println("Test 6: Listing directory...");
        if (client.list()) {
            System.out.println("✓ List successful\n");
        } else {
            System.out.println("✗ List failed\n");
        }
        
        // Test 7: Download file
        System.out.println("Test 7: Downloading file...");
        if (client.retrieveFile("uploaded_file.txt", "test_download.txt")) {
            System.out.println("✓ Download successful\n");
        } else {
            System.out.println("✗ Download failed\n");
        }
        
        // Test 8: Create directory
        System.out.println("Test 8: Creating directory...");
        if (client.mkd("test_directory")) {
            System.out.println("✓ Directory created\n");
        } else {
            System.out.println("✗ Directory creation failed\n");
        }
        
        // Test 9: Change directory
        System.out.println("Test 9: Changing directory...");
        if (client.cwd("test_directory")) {
            System.out.println("✓ Changed directory\n");
        } else {
            System.out.println("✗ Change directory failed\n");
        }
        
        // Test 10: Go to parent directory
        System.out.println("Test 10: Going to parent directory...");
        if (client.cdup()) {
            System.out.println("✓ Returned to parent directory\n");
        } else {
            System.out.println("✗ CDUP failed\n");
        }
        
        // Test 11: Remove directory
        System.out.println("Test 11: Removing directory...");
        if (client.rmd("test_directory")) {
            System.out.println("✓ Directory removed\n");
        } else {
            System.out.println("✗ Directory removal failed\n");
        }
        
        // Test 12: Disconnect
        System.out.println("Test 12: Disconnecting...");
        client.disconnect();
        System.out.println("✓ Disconnected\n");
        
        System.out.println("All tests completed!");
        
        // Cleanup
        cleanupTestFiles();
    }
    
    private static void createTestFile(String filename, String content) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(content);
        } catch (IOException e) {
            System.err.println("Error creating test file: " + e.getMessage());
        }
    }
    
    private static void cleanupTestFiles() {
        new File("test_upload.txt").delete();
        new File("test_download.txt").delete();
    }
}