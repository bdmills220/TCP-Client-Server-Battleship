Project 3: README
Brady Mills
Professor Scott Weiss
CMSCI 355 B
12/1/2025

# Battleship: Client/Server Application
A classic Battleship game implemented as a TCP application with:
- Python server (game logic)
- Java client (user interaction & GUI implementation)


## Project Files
'BattleshipServer.py'  | Python TCP server
'BattleshipClient.java'| Java TCP client
'BattleshipGUI.java'   | Java GUI
'boats.txt'            | Ship definitions/sizes loaded by server


## Running the Server (Python)
- Python 3.x
- Python IDE

### Steps Using Python IDE
1. Open your Python IDE (IDLE, PyCharm, VS Code, etc.)
2. Open the 'BattleshipServer.py' file
3. Make sure 'boats.txt' is in the same directory
4. Run the server:
   - **In IDLE**: 'Run --> Run Module'
5. The server will display in the console/terminal:
   * Listening port number
   * Server IP address

**Important:** Leave the server running in the IDE while the client is connected.


## Running the Client (Java)
- Java JDK 8 or newer
- Java IDE

### Steps Using Java IDE
1. Open your Java IDE (Eclipse, IntelliJ IDEA, etc.)
2. Create a new Java project or open existing project
3. Import both Java files:
   - 'BattleshipClient.java'
   - 'BattleshipGUI.java'
4. **In Eclipse**:
   - Right-click the project → 'Build Path' --> 'Configure Build Path'
   - Ensure both Java files are in the 'src' folder
   - Right-click 'BattleshipClient.java' --> 'Run As' → 'Java Application'
6. When prompted in the console, enter:
   * 'localhost' *(if server is on the same machine)*
   * **OR** the server's IP address *(if used remote)*

**A successful connection will open the Battleship GUI window.**


## How to Play

### Game Board
- 10 × 10 grid
- Column numbers and row letters label the board

### Gameplay
1. Click any square in the GUI to **fire a shot**
2. The client sends the shot to the server
3. The server responds with one of the following:
   - **Hit** --> square turns red
   - **Miss** -->  square turns blue
   - **Sunk Ship** --> ship outlined in orange
4. A message appears at the bottom describing the result
5. Continue firing until all ships are destroyed

**Once all ships are sunk, the game ends and your total number of moves is shown.**


## Restarting & Quitting

### Restart Game
- Ends the current session
- Reconnects to the server
- Starts a **new game with fresh ship placements**

### Quit
- Notifies the server
- Closes the client application cleanly


## Usage Notes
- Only **one client** may connect at a time
- The server **must be running first** in the Python IDE
- The client **must be running** in the Java IDE
- The game uses **TCP**