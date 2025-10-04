import java.util.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Tetris-Style Block Game - GUI Version with Continuous Movement
 * Controls: A(left), D(right), S(soft drop), W(rotate), Q(quit)
 */
public class TetrisGame extends JFrame implements KeyListener {
    private static final int BOARD_WIDTH = 12;
    private static final int BOARD_HEIGHT = 20;
    private static final int CELL_SIZE = 25;
    
    private int[][] board;
    private int[][] currentPiece;
    private int pieceX, pieceY;
    private int score;
    private int level;
    private int linesCleared;
    private boolean gameOver;
    private boolean gamePaused;
    
    private javax.swing.Timer gameTimer;
    private Random random;
    private JLabel scoreLabel, levelLabel, linesLabel;
    private GamePanel gamePanel;
    
    // Tetris pieces (7 different shapes)
    private static final int[][][] PIECES = {
        // I-piece
        {{1,1,1,1}},
        // O-piece  
        {{1,1},{1,1}},
        // T-piece
        {{0,1,0},{1,1,1}},
        // S-piece
        {{0,1,1},{1,1,0}},
        // Z-piece
        {{1,1,0},{0,1,1}},
        // J-piece
        {{1,0,0},{1,1,1}},
        // L-piece
        {{0,0,1},{1,1,1}}
    };
    
    public TetrisGame() {
        super("Tetris Game - Block Fall Challenge");
        initGame();
        setupUI();
        startGame();
    }
    
    private void initGame() {
        board = new int[BOARD_HEIGHT][BOARD_WIDTH];
        random = new Random();
        score = 0;
        level = 1;
        linesCleared = 0;
        gameOver = false;
        gamePaused = false;
        
        // Clear the board
        for (int i = 0; i < BOARD_HEIGHT; i++) {
            for (int j = 0; j < BOARD_WIDTH; j++) {
                board[i][j] = 0;
            }
        }
        
        spawnNewPiece();
    }
    
    private void setupUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Game panel
        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);
        
        // Info panel
        JPanel infoPanel = new JPanel(new GridLayout(4, 1));
        scoreLabel = new JLabel("Score: 0");
        levelLabel = new JLabel("Level: 1");
        linesLabel = new JLabel("Lines: 0");
        JLabel controlsLabel = new JLabel("<html>Controls:<br>A/D: Move<br>S: Drop<br>W: Rotate<br>P: Pause<br>Q: Quit</html>");
        
        infoPanel.add(scoreLabel);
        infoPanel.add(levelLabel);
        infoPanel.add(linesLabel);
        infoPanel.add(controlsLabel);
        
        add(infoPanel, BorderLayout.EAST);
        
        addKeyListener(this);
        setFocusable(true);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void startGame() {
        int delay = Math.max(50, 500 - (level - 1) * 50); // Speed increases with level
        gameTimer = new javax.swing.Timer(delay, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!gameOver && !gamePaused) {
                    gameStep();
                }
            }
        });
        gameTimer.start();
    }
    
    private void gameStep() {
        if (canMovePiece(pieceX, pieceY + 1, currentPiece)) {
            pieceY++;
        } else {
            placePiece();
            clearLines();
            spawnNewPiece();
            
            if (!canMovePiece(pieceX, pieceY, currentPiece)) {
                gameOver = true;
                gameTimer.stop();
                JOptionPane.showMessageDialog(this, 
                    "Game Over!\nFinal Score: " + score + 
                    "\nLevel: " + level + 
                    "\nLines Cleared: " + linesCleared);
            }
        }
        gamePanel.repaint();
    }
    
    private void spawnNewPiece() {
        currentPiece = copyPiece(PIECES[random.nextInt(PIECES.length)]);
        pieceX = BOARD_WIDTH / 2 - currentPiece[0].length / 2;
        pieceY = 0;
    }
    
    private int[][] copyPiece(int[][] piece) {
        int[][] copy = new int[piece.length][piece[0].length];
        for (int i = 0; i < piece.length; i++) {
            System.arraycopy(piece[i], 0, copy[i], 0, piece[i].length);
        }
        return copy;
    }
    
    private boolean canMovePiece(int newX, int newY, int[][] piece) {
        for (int i = 0; i < piece.length; i++) {
            for (int j = 0; j < piece[i].length; j++) {
                if (piece[i][j] == 1) {
                    int boardX = newX + j;
                    int boardY = newY + i;
                    
                    if (boardX < 0 || boardX >= BOARD_WIDTH || 
                        boardY >= BOARD_HEIGHT || 
                        (boardY >= 0 && board[boardY][boardX] == 1)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    private void placePiece() {
        // Place the current piece on the board
        for (int i = 0; i < currentPiece.length; i++) {
            for (int j = 0; j < currentPiece[i].length; j++) {
                if (currentPiece[i][j] == 1) {
                    int boardX = pieceX + j;
                    int boardY = pieceY + i;
                    // Make sure we're within bounds
                    if (boardY >= 0 && boardY < BOARD_HEIGHT && boardX >= 0 && boardX < BOARD_WIDTH) {
                        board[boardY][boardX] = 1;
                    }
                }
            }
        }
        
        // Debug output to console
        System.out.println("Piece placed at position (" + pieceX + ", " + pieceY + ")");
        
        // Print current board state for debugging
        printBoardToConsole();
    }
    
    // Debug method to print board to console
    private void printBoardToConsole() {
        System.out.println("Current board state:");
        for (int i = 0; i < BOARD_HEIGHT; i++) {
            for (int j = 0; j < BOARD_WIDTH; j++) {
                System.out.print(board[i][j] == 1 ? "X" : ".");
            }
            System.out.println();
        }
        System.out.println("---");
    }
    
    private void clearLines() {
        int linesCleared = 0;
        
        // Check each row from bottom to top
        for (int i = BOARD_HEIGHT - 1; i >= 0; i--) {
            boolean fullLine = true;
            
            // Check if the entire row is filled
            for (int j = 0; j < BOARD_WIDTH; j++) {
                if (board[i][j] == 0) {
                    fullLine = false;
                    break;
                }
            }
            
            if (fullLine) {
                // Clear the full line and move everything down
                for (int k = i; k > 0; k--) {
                    for (int j = 0; j < BOARD_WIDTH; j++) {
                        board[k][j] = board[k-1][j];
                    }
                }
                // Clear the top line
                for (int j = 0; j < BOARD_WIDTH; j++) {
                    board[0][j] = 0;
                }
                
                linesCleared++;
                i++; // Check the same line again since we moved everything down
            }
        }
        
        // Award points and update level if lines were cleared
        if (linesCleared > 0) {
            this.linesCleared += linesCleared;
            
            // Award points based on number of lines cleared
            int basePoints = 0;
            switch (linesCleared) {
                case 1: basePoints = 100; break;
                case 2: basePoints = 300; break;
                case 3: basePoints = 500; break;
                case 4: basePoints = 800; break; // Tetris!
                default: basePoints = 100 * linesCleared; break;
            }
            
            score += basePoints * level;
            
            // Level up every 10 lines
            int newLevel = this.linesCleared / 10 + 1;
            if (newLevel > level) {
                level = newLevel;
                // Update game speed - gets faster with each level
                int delay = Math.max(50, 500 - (level - 1) * 40);
                gameTimer.setDelay(delay);
            }
            
            updateLabels();
            
            // Visual feedback for line clear
            System.out.println("Lines cleared: " + linesCleared + " | Score: " + score + " | Level: " + level);
        }
    }
    
    private int[][] rotatePiece(int[][] piece) {
        int rows = piece.length;
        int cols = piece[0].length;
        int[][] rotated = new int[cols][rows];
        
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                rotated[j][rows - 1 - i] = piece[i][j];
            }
        }
        return rotated;
    }
    
    private void updateLabels() {
        scoreLabel.setText("Score: " + score);
        levelLabel.setText("Level: " + level);
        linesLabel.setText("Lines: " + linesCleared);
    }
    
    public void keyPressed(KeyEvent e) {
        if (gameOver) return;
        
        switch (e.getKeyCode()) {
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                if (canMovePiece(pieceX - 1, pieceY, currentPiece)) {
                    pieceX--;
                }
                break;
                
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                if (canMovePiece(pieceX + 1, pieceY, currentPiece)) {
                    pieceX++;
                }
                break;
                
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                if (canMovePiece(pieceX, pieceY + 1, currentPiece)) {
                    pieceY++;
                    score += 1; // Bonus for soft drop
                }
                break;
                
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                int[][] rotated = rotatePiece(currentPiece);
                if (canMovePiece(pieceX, pieceY, rotated)) {
                    currentPiece = rotated;
                }
                break;
                
            case KeyEvent.VK_P:
                gamePaused = !gamePaused;
                break;
                
            case KeyEvent.VK_Q:
                System.exit(0);
                break;
        }
        gamePanel.repaint();
        updateLabels();
    }
    
    public void keyTyped(KeyEvent e) {}
    
    public void keyReleased(KeyEvent e) {}
    
    private class GamePanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            // Draw board
            for (int i = 0; i < BOARD_HEIGHT; i++) {
                for (int j = 0; j < BOARD_WIDTH; j++) {
                    if (board[i][j] == 1) {
                        g.setColor(Color.BLUE);
                        g.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    }
                    g.setColor(Color.BLACK);
                    g.drawRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
            
            // Draw current piece
            if (currentPiece != null) {
                g.setColor(Color.RED);
                for (int i = 0; i < currentPiece.length; i++) {
                    for (int j = 0; j < currentPiece[i].length; j++) {
                        if (currentPiece[i][j] == 1) {
                            int x = (pieceX + j) * CELL_SIZE;
                            int y = (pieceY + i) * CELL_SIZE;
                            if (y >= 0) { // Only draw if visible
                                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                                g.setColor(Color.BLACK);
                                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);
                                g.setColor(Color.RED);
                            }
                        }
                    }
                }
            }
            
            // Draw grid lines more prominently
            g.setColor(Color.GRAY);
            for (int i = 0; i <= BOARD_HEIGHT; i++) {
                g.drawLine(0, i * CELL_SIZE, BOARD_WIDTH * CELL_SIZE, i * CELL_SIZE);
            }
            for (int j = 0; j <= BOARD_WIDTH; j++) {
                g.drawLine(j * CELL_SIZE, 0, j * CELL_SIZE, BOARD_HEIGHT * CELL_SIZE);
            }
            
            // Draw pause message
            if (gamePaused) {
                g.setColor(Color.BLACK);
                g.setFont(new Font("Arial", Font.BOLD, 24));
                g.drawString("PAUSED", 50, 200);
            }
            
            // Draw game over message
            if (gameOver) {
                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 24));
                g.drawString("GAME OVER", 30, 200);
            }
        }
        
        public Dimension getPreferredSize() {
            return new Dimension(BOARD_WIDTH * CELL_SIZE, BOARD_HEIGHT * CELL_SIZE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new TetrisGame();
            }
        });
    }
}