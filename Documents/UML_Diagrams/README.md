# UML Diagrams for Mastermind Multiplayer Game

This directory contains UML diagrams documenting the architecture and design of the Mastermind Multiplayer game system.

## Files

- `mastermind_uml.puml` - PlantUML source file (text format)
- `mastermind_uml.png` - **PNG image of the UML diagram** (ready to view!)
- `mastermind_uml.svg` - SVG image of the UML diagram (scalable vector format)

## Viewing the Diagrams

### Option 1: Online PlantUML Viewer
1. Go to http://www.plantuml.com/plantuml/uml/
2. Copy the contents of `mastermind_uml.puml`
3. Paste into the viewer
4. The diagram will be rendered automatically

### Option 2: VS Code Extension
1. Install the "PlantUML" extension in VS Code
2. Open `mastermind_uml.puml`
3. Press `Alt+D` (or `Cmd+D` on Mac) to preview

### Option 3: Command Line (requires PlantUML)
```bash
# Install PlantUML (requires Java)
# On Mac: brew install plantuml
# On Linux: sudo apt-get install plantuml

# Generate PNG
plantuml mastermind_uml.puml

# Generate SVG
plantuml -tsvg mastermind_uml.puml
```

### Option 4: Online Tools
- http://www.plantuml.com/plantuml/uml/
- https://kroki.io/
- https://mermaid.live/ (if converted to Mermaid format)

## Diagram Description

The class diagram shows:

### Server Side
- **MastermindServer**: Main server that accepts connections
- **GameLobbyManager**: Central coordinator for games and players
- **ClientHandler**: Handles individual client connections (implements Runnable)
- **GameSession**: Manages a single game with multiple players

### Client Side
- **MastermindApp**: Main application entry point
- **MastermindClient**: Network communication layer
- **ConnectionPanel**: Server connection UI
- **LobbyPanel**: Game lobby UI with game list
- **GamePanel**: Multiplayer game board UI
- **MainMenuPanel**: Main menu UI
- **SinglePlayerPanel**: Single player game UI

### Game Logic
- **GameState**: Evaluates guesses against secret code
- **SecretCodeGenerator**: Generates random codes (Singleton)
- **GameConfiguration**: Game constants and configuration

## Relationships

- **Composition**: MastermindServer contains GameLobbyManager
- **Aggregation**: GameLobbyManager manages multiple GameSessions
- **Association**: ClientHandler communicates with GameSession
- **Dependency**: GameSession uses GameState and SecretCodeGenerator
- **Implementation**: ClientHandler implements Runnable

