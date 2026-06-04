import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

/*
 * Developer: Brady Mills
 * Project: Battleship Client
 * Last Updated Date: 12/1/2025
 * Description: Connects to the Battleship server using TCP sockets, sends player guesses, receives game results, and updates the graphical game board through a Swing GUI.
 */

public class BattleshipClient 
{
	// Socket used to communicate with the server
	private Socket clientSocket;

	// Stream for sending messages to the server
	private PrintWriter outToServer;

	// Stream for receiving messages from the server
	private BufferedReader inFromServer;

	// GUI for game
	private BattleshipGUI gui;

	// Number of guesses made by the player
	private int moves = 0;

	// Server connection details
	private String serverHost;
	private int serverPort;


	// Constructor
	public BattleshipClient(String host, int port) 
	{
		this.serverHost = host;
		this.serverPort = port;

		// Establish TCP connection and streams
		if (!connectToServer(host, port)) 
		{
			// Connection failed, don't setup GUI
			return;
		}

		// Create the GUI after successful connection
		setupGUI();

		// Attach button listeners (user interaction)
		setupListeners();
	}


	// Create socket and streams
	private boolean connectToServer(String host, int port) 
	{
		try 
		{
			// Create the TCP socket and connect to the server
			clientSocket = new Socket(host, port);

			// Output stream to send commands to the server
			outToServer = new PrintWriter(clientSocket.getOutputStream(), true);

			// Input stream to receive responses from the server
			inFromServer = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

			// Read initial WELCOME message
			inFromServer.readLine();

			System.out.println("Successfully connected to server at " + host + ":" + port);
			return true;

		} 
		catch (IOException e) 
		{
			System.out.println("Unable to connect to server: " + e.getMessage());
			return false;
		}
	}


	// Initialize GUI
	private void setupGUI() 
	{
		// Creates a 10x10 Battleship board
		gui = new BattleshipGUI(10);
	}

	// Attach listeners for GUI controls
	private void setupListeners() 
	{
		int size = gui.getSizeValue();

		// Add listeners to each board button
		for (int r = 0; r < size; r++) 
		{
			for (int c = 0; c < size; c++) 
			{
				final int row = r;
				final int col = c;

				gui.addButtonListener(row, col, new ActionListener() 
				{
					public void actionPerformed(ActionEvent e) 
					{
						// Send guess to server when a button is clicked
						sendGuess(row, col);
					}
				});
			}
		}

		// Restart button reconnects to server and resets GUI
		gui.addRestartListener(e -> restartGame());

		// Quit button exits program
		gui.addQuitListener(e -> quitGame());
	}


	// Send data to server and receive response
	private void sendGuess(int row, int col) 
	{
		try 
		{
			moves++;

			// Send GUESS command to the server
			outToServer.println("GUESS " + row + " " + col);

			// Read the primary response from the server
			String response = inFromServer.readLine();
			if (response == null) 
			{
				gui.showMessage("Server disconnected");
				return;
			}

			// Process the response from the server
			processResponse(response, row, col);

			// Process extra messages
			while (inFromServer.ready()) 
			{
				processResponse(inFromServer.readLine(), row, col);
			}

		} 
		catch (IOException e) 
		{
			gui.showMessage("Communication error");
		}
	}


	// Interpret server messages and update GUI
	private void processResponse(String line, int row, int col) 
	{

		if (line.startsWith("RESULT HIT")) 
		{
			// Update board and notify user of hit
			gui.updateButton(row, col, "X", Color.RED);
			gui.showMessage("Hit!");
		}
		else if (line.startsWith("RESULT MISS")) 
		{
			// Update board and notify user of miss
			gui.updateButton(row, col, "O", Color.CYAN);
			gui.showMessage("Miss.");
		}
		else if (line.startsWith("SUNK")) 
		{
			// Handle sunk ship message
			handleSunk(line);
		}
		else if (line.startsWith("GAME_OVER")) 
		{
			// Game has ended successfully
			gui.showMessage("All ships sunk!");
			gui.disableBoard();
			JOptionPane.showMessageDialog(gui, "Victory! Total moves: " + moves);
		}
	}


	// Handle SUNK message from server
	private void handleSunk(String line) 
	{

		// Parse ship name and coordinates
		String[] parts = line.split(" ", 3);
		String shipName = parts[1];
		String coords = (parts.length > 2) ? parts[2] : "";

		gui.showMessage("You sunk a " + shipName + "!");

		// Convert coordinate list into Point objects
		List<Point> points = new ArrayList<>();
		for (String p : coords.split(";")) 
		{
			String[] rc = p.split(",");
			if (rc.length == 2) 
			{
				points.add(new Point(
						Integer.parseInt(rc[0]),
						Integer.parseInt(rc[1])));
			}
		}

		// Highlight sunk ship on the GUI
		gui.getOverlay().addSunkShip(points);
	}


	// Close socket and clean up
	private void closeConnection() 
	{
		try 
		{
			// Notify server we are quitting
			if (outToServer != null) outToServer.println("QUIT");

			// Close TCP socket
			if (clientSocket != null) clientSocket.close();

		} 
		catch (IOException ignored) {}
	}


	// Restart the game
	private void restartGame() 
	{
		closeConnection();
		gui.dispose();

		// Start a new client session with localhost
		new BattleshipClient("localhost", 6789);
	}

	// Quit the client entirely
	private void quitGame() 
	{
		closeConnection();
		gui.dispose();
		System.exit(0);
	}

	// Validate host input, prevent just numbers
	private static boolean isValidHost(String host) 
	{
		if (host == null || host.trim().isEmpty()) 
		{
			return false;
		}

		// Check if it's just numbers
		if (host.matches("^\\d+$")) 
		{
			System.out.println("Invalid host: '" + host + "' - cannot be just numbers");
			return false;
		}

		// Check for valid localhost or IP address format
		if (host.equals("localhost")) 
		{
			return true;
		}

		// Allow hostnames
		if (host.matches("^[a-zA-Z0-9.-]+$")) 
		{
			return true;
		}

		System.out.println("Invalid host format: '" + host + "'");
		return false;
	}

	// Get server connection details from user with retry option in terminal
	private static String getServerConnectionDetails() 
	{
		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

		while (true) 
		{
			try 
			{
				System.out.print("Enter server hostname or IP: ");
				String host = reader.readLine().trim();

				if (host.isEmpty()) 
				{
					host = "localhost";
				}

				// Validate the host input
				if (isValidHost(host)) 
				{
					return host;
				} 
				else 
				{
					System.out.println("Invalid server address. Please enter 'localhost' or a valid IP address/hostname.");
				}

			} 
			catch (IOException e) 
			{
				System.out.println("Error reading input: " + e.getMessage());
			}
		}
	}


	// Program entry point
	public static void main(String[] args) 
	{
		SwingUtilities.invokeLater(() -> 
		{
			boolean connected = false;

			while (!connected) {
				// Get valid server address from user
				String host = getServerConnectionDetails();

				// Try to connect
				BattleshipClient client = new BattleshipClient(host, 6789);

				// Check if connection was successful by testing if the socket is connected
				if (client.clientSocket != null && client.clientSocket.isConnected()) {
					connected = true;
				} else {
					System.out.println("Connection failed! Please try again.\n");
					// Loop will automatically continue and prompt for new input
				}
			}
		});
	}
}