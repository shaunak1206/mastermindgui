/* ECE422C Mastermind Multiplayer Lab
 * ClientHandler
 * 
 * This class handles communication with a single connected client.
 * It runs in its own thread and processes messages from the client.
 * 
 * LEARNING OBJECTIVES:
 * - Thread-based network communication
 * - Protocol design and message parsing
 * - Resource cleanup and error handling
 * 
 * ESTIMATED TIME: 3-4 hours
 */

import java.io.*;
import java.net.*;

/**
 * Handles communication with a single connected client.
 * 
 * <p>Each ClientHandler runs in its own thread and manages the bidirectional
 * communication with one client. It processes incoming messages, routes them
 * to appropriate handlers, and sends responses back to the client.
 * 
 * <p>This class implements the Runnable interface to allow concurrent handling
 * of multiple clients by the server.
 * 
 * @author Shaunak Kapur
 * @version 1.0
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final GameLobbyManager lobby;
    private PrintWriter out;
    private BufferedReader in;
    private String playerId;
    private String playerName;
    private volatile boolean running = true;

    /**
     * Constructs a new ClientHandler for the given socket and lobby manager.
     * 
     * @param socket The socket connection to the client
     * @param lobby The GameLobbyManager for coordinating games
     */
    public ClientHandler(Socket socket, GameLobbyManager lobby) {
        this.socket = socket;
        this.lobby = lobby;
    }

    /**
     * Main execution method for the client handler thread.
     * 
     * <p>Sets up I/O streams, processes client messages, and performs
     * cleanup when the connection is closed.
     */
    @Override
    public void run() {
        try {
            setupStreams();
            handleClientMessages();
        } catch (IOException e) {
            System.err.println("Client handler error: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    /**
     * TODO 1: Setup Input/Output Streams (15 minutes)
     * 
     * Initialize the input and output streams for this client connection.
     * 
     * Steps:
     * 1. Create a PrintWriter from socket.getOutputStream() with auto-flush enabled
     * 2. Create a BufferedReader from socket.getInputStream() wrapped in InputStreamReader
     * 
     * Hint: Use the socket object that was passed in the constructor
     */
    private void setupStreams() throws IOException {
        // TODO: Initialize 'out' as a PrintWriter with auto-flush
        out = new PrintWriter(socket.getOutputStream(), true);
        
        // TODO: Initialize 'in' as a BufferedReader
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        
    }

    /**
     * TODO 2: Message Processing Loop (30 minutes)
     * 
     * Create the main message processing loop that:
     * 1. Continuously reads messages from the client
     * 2. Parses each message to extract the command and data
     * 3. Routes each message to the appropriate handler method
     * 
     * Message format: "COMMAND:data"
     * Examples: "CONNECT:PlayerName", "GUESS:gameId:BGRP"
     * 
     * Steps:
     * 1. Loop while 'running' is true
     * 2. Read a line from 'in' (use readLine())
     * 3. If line is null, break the loop (client disconnected)
     * 4. Split the message on the first ':' to get command and data
     * 5. Use a switch statement to route to handler methods
     * 
     * Commands to handle:
     * - HELLO: handleHello(data)
     * - CONNECT: handleConnect(data)
     * - GET_GAMES: handleGetGames()
     * - CREATE_GAME: handleCreateGame(data)
     * - JOIN_GAME: handleJoinGame(data)
     * - LEAVE_GAME: handleLeaveGame(data)
     * - GUESS: handleGuess(data)
     * - CHAT: handleChat(data)
     * - DISCONNECT: break the loop
     */
    private void handleClientMessages() throws IOException {
        // TODO: Implement the message processing loop
        String line;
        while (running && (line = in.readLine()) != null) {
            if (line.isEmpty()) continue;
            
            // Parse message: split on first colon
            int colonIndex = line.indexOf(':');
            if (colonIndex == -1) {
                // No colon found, treat entire line as command
                String command = line.trim();
                switch (command) {
                    case "GET_GAMES":
                        handleGetGames();
                        break;
                    case "DISCONNECT":
                        running = false;
                        break;
                    default:
                        sendMessage("ERROR:Unknown command");
                }
            } else {
                String command = line.substring(0, colonIndex);
                String data = line.substring(colonIndex + 1);
                
                switch (command) {
                    case "HELLO":
                        handleHello(data);
                        break;
                    case "CONNECT":
                        handleConnect(data);
                        break;
                    case "GET_GAMES":
                        handleGetGames();
                        break;
                    case "CREATE_GAME":
                        handleCreateGame(data);
                        break;
                    case "JOIN_GAME":
                        handleJoinGame(data);
                        break;
                    case "LEAVE_GAME":
                        handleLeaveGame(data);
                        break;
                    case "GUESS":
                        handleGuess(data);
                        break;
                    case "CHAT":
                        handleChat(data);
                        break;
                    case "DISCONNECT":
                        running = false;
                        break;
                    default:
                        sendMessage("ERROR:Unknown command: " + command);
                }
            }
        }
    }

    /**
     * TODO 3: Connection Protocol Handler (20 minutes)
     * 
     * Handle the initial connection handshake.
     * 
     * Steps:
     * 1. Generate a unique player ID (use "p" + System.currentTimeMillis())
     * 2. Store the player name from the data parameter
     * 3. Register this client with the lobby manager
     * 4. Send a "CONNECTED:playerId" message back to the client
     * 
     * @param playerName The name provided by the connecting client
     */
    private void handleConnect(String playerName) {
        // TODO: Generate unique player ID
        playerId = "p" + System.currentTimeMillis();
        
        // TODO: Store player name
        this.playerName = playerName;
        
        // TODO: Add this player to the lobby
        lobby.addPlayer(playerId, playerName, this);
        
        // TODO: Send CONNECTED response with player ID
        sendMessage("CONNECTED:" + playerId);
    }

    /**
     * TODO 4: Game List Handler (15 minutes)
     * 
     * Send the current list of available games to the client.
     * 
     * Steps:
     * 1. Get the game list JSON from the lobby manager
     * 2. Send it to the client with format "GAME_LIST:jsonData"
     */
    private void handleGetGames() {
        // TODO: Get game list from lobby and send to client
        String jsonData = lobby.getGameListJson();
        sendMessage("GAME_LIST:" + jsonData);
    }

    /**
     * TODO 5: Create Game Handler (25 minutes)
     * 
     * Handle a request to create a new game.
     * 
     * Data format: "gameName:requiredPlayers"
     * Example: "MyGame:2"
     * 
     * Steps:
     * 1. Split the data by ':' to extract gameName and requiredPlayers
     * 2. Parse requiredPlayers as an integer
     * 3. Call lobby.createGame() with the parsed parameters
     * 4. Send "GAME_CREATED:gameId" back to the client
     * 5. If any error occurs, send "ERROR:Failed to create game"
     */
    private void handleCreateGame(String data) {
        // TODO: Parse game name and required players
        try {
            int colonIndex = data.indexOf(':');
            if (colonIndex == -1) {
                sendMessage("ERROR:Invalid format. Expected: gameName:requiredPlayers");
                return;
            }
            
            String gameName = data.substring(0, colonIndex);
            String requiredPlayersStr = data.substring(colonIndex + 1);
            int requiredPlayers = Integer.parseInt(requiredPlayersStr);
            
            // TODO: Create game through lobby manager
            String gameId = lobby.createGame(gameName, requiredPlayers, playerId);
            
            // TODO: Send response to client
            if (gameId != null) {
                sendMessage("GAME_CREATED:" + gameId);
            } else {
                sendMessage("ERROR:Failed to create game");
            }
        } catch (NumberFormatException e) {
            sendMessage("ERROR:Invalid number of players");
        } catch (Exception e) {
            sendMessage("ERROR:Failed to create game: " + e.getMessage());
        }
    }

    /**
     * TODO 6: Join Game Handler (30 minutes)
     * 
     * Handle a request to join an existing game.
     * 
     * Data format: "gameId"
     * 
     * Steps:
     * 1. Call lobby.joinGame() with the gameId and this player's ID
     * 2. If successful:
     *    a. Get the GameSession from the lobby
     *    b. Get the list of player names in the game
     *    c. Send "GAME_JOINED:gameId:playersList" to this client
     *    d. Broadcast "PLAYER_JOINED:gameId:playerName" to other players
     *    e. Check if the game can start (session.canStart())
     *    f. If yes, call session.startGame()
     * 3. If join fails, send "ERROR:Failed to join game"
     */
    private void handleJoinGame(String gameId) {
        // TODO: Attempt to join the game
        boolean success = lobby.joinGame(gameId, playerId);
        
        if (success) {
            // TODO: Send appropriate response
            GameSession session = lobby.getSession(gameId);
            if (session != null) {
                // Get list of player names
                java.util.List<String> playerNames = session.getPlayerNames();
                String playersList = String.join(",", playerNames);
                sendMessage("GAME_JOINED:" + gameId + ":" + playersList);
                
                // Broadcast to other players
                session.broadcast("PLAYER_JOINED:" + gameId + ":" + playerName, playerId);
                
                // TODO: Check if game should start
                if (session.canStart()) {
                    session.startGame();
                }
            } else {
                sendMessage("ERROR:Game session not found");
            }
        } else {
            sendMessage("ERROR:Failed to join game");
        }
    }

    /**
     * TODO 7: Leave Game Handler (20 minutes)
     * 
     * Handle a request to leave a game.
     * 
     * Steps:
     * 1. Get the GameSession from the lobby
     * 2. If session exists, call session.removePlayer(playerId)
     * 3. Broadcast "PLAYER_LEFT:gameId:playerName" to remaining players
     */
    private void handleLeaveGame(String gameId) {
        // TODO: Remove player from game session
        GameSession session = lobby.getSession(gameId);
        if (session != null) {
            session.removePlayer(playerId);
            
            // TODO: Notify other players
            session.broadcast("PLAYER_LEFT:" + gameId + ":" + playerName, playerId);
        }
    }

    /**
     * TODO 8: Guess Handler (15 minutes)
     * 
     * Handle a guess submission from the client.
     * 
     * Data format: "gameId:guess"
     * Example: "g12345678:BGRP"
     * 
     * Steps:
     * 1. Split the data to extract gameId and guess
     * 2. Get the GameSession from the lobby
     * 3. If session exists, call session.processGuess(playerId, guess)
     */
    private void handleGuess(String data) {
        // TODO: Parse gameId and guess
        int colonIndex = data.indexOf(':');
        if (colonIndex == -1) {
            sendMessage("ERROR:Invalid guess format");
            return;
        }
        
        String gameId = data.substring(0, colonIndex);
        String guess = data.substring(colonIndex + 1);
        
        // TODO: Forward to game session
        GameSession session = lobby.getSession(gameId);
        if (session != null) {
            session.processGuess(playerId, guess);
        } else {
            sendMessage("ERROR:Game session not found");
        }
    }

    /**
     * TODO 9: Chat Handler (20 minutes)
     * 
     * Handle a chat message from the client.
     * 
     * Data format: "gameId:message"
     * 
     * Steps:
     * 1. Split the data to extract gameId and message
     * 2. Get the GameSession from the lobby
     * 3. If session exists, broadcast "CHAT_MESSAGE:gameId:playerName:message" to all players
     */
    private void handleChat(String data) {
        // TODO: Parse gameId and message
        int colonIndex = data.indexOf(':');
        if (colonIndex == -1) {
            sendMessage("ERROR:Invalid chat format");
            return;
        }
        
        String gameId = data.substring(0, colonIndex);
        String message = data.substring(colonIndex + 1);
        
        // TODO: Broadcast chat message to all players in the game
        GameSession session = lobby.getSession(gameId);
        if (session != null) {
            session.broadcast("CHAT_MESSAGE:" + gameId + ":" + playerName + ":" + message, null);
        } else {
            sendMessage("ERROR:Game session not found");
        }
    }

    /**
     * Handles the initial HELLO message (version check)
     */
    private void handleHello(String version) {
        sendMessage("HELLO:" + version);
    }

    /**
     * TODO 10: Resource Cleanup (20 minutes)
     * 
     * Clean up resources when the client disconnects.
     * 
     * Steps:
     * 1. Set running to false
     * 2. Remove this player from the lobby manager
     * 3. Close the input stream (in)
     * 4. Close the output stream (out)
     * 5. Close the socket
     * 6. Wrap each close operation in a try-catch to handle potential IOExceptions
     */
    private void cleanup() {
        // TODO: Stop the running loop
        running = false;
        
        // TODO: Remove player from lobby
        if (playerId != null) {
            lobby.removePlayer(playerId);
        }
        
        // TODO: Close all streams and socket
        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException e) {
            // Ignore
        }
        
        try {
            if (out != null) {
                out.close();
            }
        } catch (Exception e) {
            // Ignore
        }
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            // Ignore
        }
        
        System.out.println("Client disconnected: " + playerName);
    }

    /**
     * Sends a message to this client.
     * 
     * @param message The message to send to the client
     */
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    /**
     * Gets the unique player ID assigned to this client.
     * 
     * @return The player ID, or null if not yet assigned
     */
    public String getPlayerId() { return playerId; }
    
    /**
     * Gets the display name of the player.
     * 
     * @return The player's name, or null if not yet set
     */
    public String getPlayerName() { return playerName; }
}
