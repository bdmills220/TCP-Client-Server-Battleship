import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/*
 * Developer: Brady Mills
 * Project: Battleship GUI
 * Last Updated Date: 12/1/2025
 * Description: Provides the graphical user interface for the Battleship game, including the game board, player controls, status messages, and visual indicators for hits, misses, and sunk ships.
 */

/*
 * To help in creating the GUI I used the following sources:
 * https://docs.oracle.com/javase/8/docs/api/javax/swing/JFrame.html
 * https://docs.oracle.com/en/java/javase/11/docs/api/java.desktop/javax/swing/JFrame.html
 * https://www.tutorialspoint.com/swing/swing_jframe.htm
 */

public class BattleshipGUI extends JFrame 
{
	// Grid buttons for the board
	private JButton[][] buttons;
	// Button to restart game
	private JButton restartButton;
	// Button to quit game
	private JButton quitButton;
	// Show messages to player
	private JLabel response;
	// Panel to draw sunk ships
	private OverlayPanel overlay;
	// Panel containing the grid
	private JPanel boardPanel;
	// Board size
	private final int SIZE;

	// Constructor
	public BattleshipGUI(int size) 
	{
		super("Battleship");
		SIZE = size;

		// Setup main JFrame properties
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(800, 820);
		setLocationRelativeTo(null);

		// GUI Title
		JLabel title = new JLabel("Battleship", SwingConstants.CENTER);
		title.setFont(new Font(Font.SERIF, Font.BOLD, 28));
		getContentPane().add(title, BorderLayout.NORTH);

		// Layered Pane - Allows highlighting sunk ships over the board
		JLayeredPane layeredPane = new JLayeredPane();
		layeredPane.setPreferredSize(new Dimension(760, 720));
		getContentPane().add(layeredPane, BorderLayout.CENTER);

		// Board Panel
		boardPanel = new JPanel(new GridLayout(SIZE + 1, SIZE + 1, 2, 2));
		boardPanel.setBounds(10, 10, 740, 660);
		boardPanel.setBackground(Color.WHITE);
		layeredPane.add(boardPanel, JLayeredPane.DEFAULT_LAYER);

		// Overlay Panel
		overlay = new OverlayPanel();
		// Transparent to see buttons underneath
		overlay.setOpaque(false);
		overlay.setBounds(boardPanel.getBounds());
		layeredPane.add(overlay, JLayeredPane.PALETTE_LAYER);

		// Grid Buttons
		buttons = new JButton[SIZE][SIZE];
		// Create buttons and row/column labels
		buildBoard();

		// Restart, Quit, and Messages
		JPanel bottom = new JPanel();
		response = new JLabel("Click a square to fire");
		bottom.add(response);

		restartButton = new JButton("Restart Game");
		bottom.add(restartButton);

		quitButton = new JButton("Quit");
		bottom.add(quitButton);

		getContentPane().add(bottom, BorderLayout.SOUTH);

		setVisible(true);

		// Overlay rectangles after GUI is visible
		SwingUtilities.invokeLater(new Runnable() 
		{
			public void run() 
			{
				overlay.computeCellRects(buttons, boardPanel);
			}
		});
	}

	// Build grid
	private void buildBoard() 
	{
		boardPanel.removeAll();

		// Top-left empty corner
		boardPanel.add(new JLabel(""));
		// Add column labels
		for (int c = 1; c <= SIZE; c++)
			boardPanel.add(new JLabel("" + c, SwingConstants.CENTER));

		// Add rows with row label and buttons
		for (int r = 0; r < SIZE; r++) 
		{
			// Row label A though J
			boardPanel.add(new JLabel("" + (char) ('A' + r)));
			for (int c = 0; c < SIZE; c++) 
			{
				JButton b = new JButton("~");
				b.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
				b.setFocusable(false);
				buttons[r][c] = b;
				boardPanel.add(b);
			}
		}

		boardPanel.revalidate();
		boardPanel.repaint();
	}

	// Add listener to a board button
	public void addButtonListener(int row, int col, ActionListener listener) 
	{
		buttons[row][col].addActionListener(listener);
	}

	// Add listener to restart button
	public void addRestartListener(ActionListener listener) 
	{
		restartButton.addActionListener(listener);
	}

	// Add listener to quit button
	public void addQuitListener(ActionListener listener) 
	{
		quitButton.addActionListener(listener);
	}

	// Update a button after a guess (hit or miss)
	public void updateButton(int row, int col, String text, Color bg) 
	{
		buttons[row][col].setText(text);
		buttons[row][col].setBackground(bg);
		buttons[row][col].setEnabled(false);
	}

	// Show message in response label
	public void showMessage(String msg) 
	{
		response.setText(msg);
	}

	// Disable all buttons when the game ends
	public void disableBoard() 
	{
		for (int r = 0; r < SIZE; r++)
			for (int c = 0; c < SIZE; c++)
				buttons[r][c].setEnabled(false);
	}

	// Draws overlay over sunk ships
	public OverlayPanel getOverlay() 
	{
		return overlay;
	}

	// Get board size
	public int getSizeValue() 
	{
		return SIZE;
	}

	// Overlay Panel
	public static class OverlayPanel extends JComponent 
	{
		// Stores highlighted areas for sunk ships
		private final List<Rectangle> ships = new ArrayList<Rectangle>();
		// Cell coordinates for drawing
		private Rectangle[][] cells;

		// Compute screen rectangles for each button for overlay drawing
		public void computeCellRects(JButton[][] buttons, JComponent board) 
		{
			int rows = buttons.length;
			int cols = buttons[0].length;
			cells = new Rectangle[rows][cols];
			for (int r = 0; r < rows; r++)
				for (int c = 0; c < cols; c++)
					cells[r][c] = SwingUtilities.convertRectangle(
							board, buttons[r][c].getBounds(), this);
		}

		// Add a sunk ship to highlight overlay
		public void addSunkShip(List<Point> coords) 
		{
			if (cells == null || coords.isEmpty()) return;

			// Determine bounding box for ship
			int minR = Integer.MAX_VALUE, minC = Integer.MAX_VALUE;
			int maxR = Integer.MIN_VALUE, maxC = Integer.MIN_VALUE;
			for (Point p : coords) 
			{
				if (p.x < minR) minR = p.x;
				if (p.y < minC) minC = p.y;
				if (p.x > maxR) maxR = p.x;
				if (p.y > maxC) maxC = p.y;
			}

			Rectangle start = cells[minR][minC];
			Rectangle end = cells[maxR][maxC];

			// Compute rectangle size with padding
			int x = Math.min(start.x, end.x);
			int y = Math.min(start.y, end.y);
			int w = Math.max(start.x + start.width, end.x + end.width) - x;
			int h = Math.max(start.y + start.height, end.y + end.height) - y;
			int padX = Math.max(12, w / 6);
			int padY = Math.max(8, h / 6);

			ships.add(new Rectangle(
					x - padX,
					y - padY,
					w + padX * 2,
					h + padY * 2));

			// Redraw overlay
			repaint();
		}

		// Paint all highlighted ships as orange ovals
		@Override
		protected void paintComponent(Graphics g) 
		{
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setStroke(new BasicStroke(3));
			g2.setColor(Color.ORANGE);
			for (Rectangle r : ships) 
			{
				g2.drawOval(r.x, r.y, r.width, r.height);
			}
			g2.dispose();
		}
	}
}