import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.Serializable;

class Authenticator {

    // Store user data in a persistent file
    private static final String USER_DB_FILE = "userDatabase.ser";
    private Map<String, String> signedUsers = new HashMap<String, String>();

    private Socket socket;
    private ServerSocket serverSocket;
    private ObjectInputStream input;
    private ObjectOutputStream output;

    public Authenticator() {
        // Load existing users or create initial test users if file doesn't exist
        loadUserDatabase();
        
        run();
    }

    private void run() {
        try {
            serverSocket = new ServerSocket(50000);
            System.out.println("Server started on port 50000");
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        
        while (true) {
            try {
                waitingForConnection();
                setupStreams();
                handleAuthenticationProcess();
            } catch (Exception e) {
                System.out.println("ERROR: Exception in main server loop");
                e.printStackTrace();
            } finally {
                closeConnections();
            }
        }
    }

    private void handleAuthenticationProcess() {
        try {
            // Read the operation type first (1 for login, 2 for registration)
            Integer operationType = (Integer) input.readObject();
            System.out.println("Operation type received: " + operationType);
            
            if (operationType == 1) {
                // Handle login
                if(authenticate()){
                    redirection();
                }
            } else if (operationType == 2) {
                // Handle registration
                registerUser();
            } else {
                System.out.println("INFO: Unknown operation type: " + operationType);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("ERROR: Exception in handleAuthenticationProcess");
            e.printStackTrace();
        }
    }

    private void waitingForConnection(){
        // puts the server in state of waiting & listening at a given port for upcoming connections from a client
        try {
            System.out.println("Waiting for connections...");
            socket = serverSocket.accept();
            System.out.println("\n\t Client connected from " + socket.getInetAddress().getHostAddress() + "\n");
        } catch (IOException e) {
            System.out.println("ERROR: Exception in waitingForConnection");
            e.printStackTrace();
        }
    }

    // Establishes input & output streams with the server
    private void setupStreams() {
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());
            System.out.println("Streams established successfully");
        } catch (IOException e) {
            System.out.println("ERROR: Exception in setupStreams");
            e.printStackTrace();
        }
    }

    private boolean authenticate() {
        String email;
        String password;
        int attemptsCount = 0;
        boolean connectedStatus = false;

        while (attemptsCount < 5 && !connectedStatus) {
            try {
                email = (String) input.readObject();
                password = (String) input.readObject();
                System.out.println("Login attempt for user: " + email);
                
                if (signedUsers.containsKey(email)) {
                    if (signedUsers.get(email).equals(password)) {
                        System.out.println("\nINFO : User <"+email+"> has connected!\n---------------------------------\n");
                        connectedStatus = true;
                        output.writeObject(Boolean.TRUE);
                        output.flush();
                        return true;
                    } else {
                        System.out.println("INFO : Wrong password for user: " + email);
                        output.writeObject(Boolean.FALSE);
                        output.flush();
                    }
                } else {
                    System.out.println("INFO : Unknown user: " + email);
                    output.writeObject(Boolean.FALSE);
                    output.flush();
                }
            } catch (Exception e) {
                System.out.println("ERROR: Exception in authenticate");
                e.printStackTrace();
                return false;
            }
            attemptsCount++;
        }
        return false;
    }
    
    private void registerUser() {
        try {
            String email = (String) input.readObject();
            String password = (String) input.readObject();
            
            System.out.println("Registration attempt for: " + email);
            
            // Validate email format
            if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                System.out.println("Registration failed: Invalid email format");
                output.writeObject(Boolean.FALSE);
                output.writeObject("Invalid email format");
                output.flush();
                return;
            }
            
            // Check if email already exists
            if (signedUsers.containsKey(email)) {
                System.out.println("Registration failed: Email already registered");
                output.writeObject(Boolean.FALSE);
                output.writeObject("Email already registered");
                output.flush();
                return;
            }
            
            // Validate password (at least 6 characters)
            if (password.length() < 6) {
                System.out.println("Registration failed: Password too short");
                output.writeObject(Boolean.FALSE);
                output.writeObject("Password must be at least 6 characters");
                output.flush();
                return;
            }
            
            // Register the new user
            signedUsers.put(email, password);
            saveUserDatabase();
            
            System.out.println("\nINFO : New user registered: <"+email+">\n---------------------------------\n");
            output.writeObject(Boolean.TRUE);
            output.writeObject("Registration successful");
            output.flush();
            
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("ERROR: Exception in registerUser");
            e.printStackTrace();
            try {
                output.writeObject(Boolean.FALSE);
                output.writeObject("Server error during registration");
                output.flush();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
    
    private void redirection() {
        // this function calls the redirection agent
        try {
            System.out.println("Redirecting to client services...");
            RedirectionAgent redirectionAgent = new RedirectionAgent(socket);
        } catch (Exception e) {
            System.out.println("ERROR: Exception in redirection");
            e.printStackTrace();
        }
    }

    private void closeConnections() {
        // for cleaning up
        try {
            if (output != null) output.close();
            if (input != null) input.close();
            if (socket != null && !socket.isClosed()) socket.close();
            System.out.print("\n\tClient disconnected\n\t-----------------\n");
        } catch (IOException e) {
            System.out.println("ERROR: Exception in closeConnections");
            e.printStackTrace();
        }
    }
    
    private void loadUserDatabase() {
        File dbFile = new File(USER_DB_FILE);
        
        if (dbFile.exists()) {
            try (FileInputStream fis = new FileInputStream(USER_DB_FILE);
                 ObjectInputStream ois = new ObjectInputStream(fis)) {
                @SuppressWarnings("unchecked")
                HashMap<String, String> loadedUsers = (HashMap<String, String>) ois.readObject();
                signedUsers = loadedUsers;
                System.out.println("INFO: User database loaded successfully with " + signedUsers.size() + " users");
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("ERROR: Failed to load user database, creating new one");
                e.printStackTrace();
                createDefaultUsers();
            }
        } else {
            System.out.println("INFO: User database file not found, creating default users");
            createDefaultUsers();
        }
    }
    
    private void createDefaultUsers() {
        // hardcoded dummy data for testing!
        signedUsers.put("user1@mailserver.com", "password1");
        signedUsers.put("user2@mailserver.com", "password2");
        saveUserDatabase();
    }
    
    private void saveUserDatabase() {
        try (FileOutputStream fos = new FileOutputStream(USER_DB_FILE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(signedUsers);
            System.out.println("INFO: User database saved successfully with " + signedUsers.size() + " users");
        } catch (IOException e) {
            System.out.println("ERROR: Failed to save user database");
            e.printStackTrace();
        }
    }
}