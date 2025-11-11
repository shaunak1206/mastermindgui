/* ECE422C Mastermind Multiplayer Lab
 * MastermindServer
 */

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

/**
 * The main server class for the Mastermind multiplayer game.
 * 
 * <p>This server accepts client connections and delegates each connection
 * to a ClientHandler thread. It manages a thread pool for handling multiple
 * concurrent client connections and coordinates game sessions through the
 * GameLobbyManager.
 * 
 * <p>The server listens on a configurable port (default 8080) and runs
 * until stopped.
 * 
 * @author Shaunak Kapur
 * @version 1.0
 */
public class MastermindServer {
    private final int port;
    private ServerSocket serverSocket;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final GameLobbyManager lobby = new GameLobbyManager();
    private volatile boolean running = true;

    /**
     * Constructs a new MastermindServer that will listen on the specified port.
     * 
     * @param port The port number to listen on
     */
    public MastermindServer(int port) {
        this.port = port;
    }

    /**
     * Starts the server and begins accepting client connections.
     * 
     * <p>This method creates a ServerSocket and enters a loop that accepts
     * incoming connections. Each connection is handled by a ClientHandler
     * running in a separate thread from the thread pool.
     * 
     * @throws IOException If the server socket cannot be created or bound
     */
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        
        while (running && !pool.isShutdown()) {
            try {
                Socket clientSocket = serverSocket.accept();
                pool.execute(new ClientHandler(clientSocket, lobby));
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error accepting client: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Stops the server gracefully.
     * 
     * <p>Sets the running flag to false, shuts down the thread pool,
     * and closes the server socket.
     */
    public void stop() {
        running = false;
        pool.shutdown();
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing server: " + e.getMessage());
        }
    }

    /**
     * Main entry point for the server application.
     * 
     * <p>Accepts an optional port number as a command-line argument.
     * If not provided, uses the default port from GameConfiguration.
     * 
     * @param args Command-line arguments. args[0] is the port number (optional)
     */
    public static void main(String[] args) {
        int port = GameConfiguration.DEFAULT_PORT;
        
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number. Using default: " + 
                                   GameConfiguration.DEFAULT_PORT);
            }
        }

        MastermindServer server = new MastermindServer(port);
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
