import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.PrintWriter;

public class GameBoard extends JFrame {
    private JButton[][] buttons = new JButton[3][3];
    private boolean isMyTurn;
    private char myMark;
    private char opponentMark;
    private PrintWriter out;
    private JLabel statusLabel;
    private boolean gameActive = true;
    private boolean isComputerOpponent = false;

    public GameBoard(String title, char myMark, char opponentMark, boolean startTurn) {
        setTitle(title);
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        this.myMark = myMark;
        this.opponentMark = opponentMark;
        this.isMyTurn = startTurn;

        // Initialize the 3x3 grid panel
        JPanel boardPanel = new JPanel(new GridLayout(3, 3));
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                buttons[r][c] = new JButton("");
                buttons[r][c].setFont(new Font("Arial", Font.BOLD, 60));
                buttons[r][c].setFocusPainted(false);

                int finalR = r;
                int finalC = c;
                // Add action listener for button clicks
                buttons[r][c].addActionListener(e -> handleButtonClick(finalR, finalC));
                boardPanel.add(buttons[r][c]);
            }
        }

        statusLabel = new JLabel(isMyTurn ? "Your turn (" + myMark + ")" : "Waiting for opponent...");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(boardPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    // Sets the network output stream to send moves
    public void setWriter(PrintWriter out) {
        this.out = out;
    }

    public void setComputerOpponent(boolean isComputerOpponent) {
        this.isComputerOpponent = isComputerOpponent;
        if (isComputerOpponent && isMyTurn) {
            makeComputerMove();
        }
    }

    // Handles the local player clicking a button
    private void handleButtonClick(int r, int c) {
        if (!gameActive || !isMyTurn || !buttons[r][c].getText().isEmpty()) {
            return; // Invalid move or not player's turn
        }

        buttons[r][c].setText(String.valueOf(myMark));
        isMyTurn = false;
        statusLabel.setText("Waiting for opponent...");

        // Send the move to the other player via the network
        if (out != null) {
            out.println(r + "," + c);
        }

        checkGameState();

        if (isComputerOpponent && gameActive) {
            // Delay the computer move slightly for better UX
            new Thread(() -> {
                try {
                    // Add a small delay
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                SwingUtilities.invokeLater(() -> makeComputerMove());
            }).start();
        }
    }

    private void makeComputerMove() {
        if (!gameActive || !isMyTurn) return;

        // Simple random move logic
        java.util.List<int[]> availableMoves = new java.util.ArrayList<>();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (buttons[r][c].getText().isEmpty()) {
                    availableMoves.add(new int[]{r, c});
                }
            }
        }

        if (!availableMoves.isEmpty()) {
            int[] move = availableMoves.get(new java.util.Random().nextInt(availableMoves.size()));
            int r = move[0];
            int c = move[1];

            buttons[r][c].setText(String.valueOf(myMark));
            isMyTurn = false;
            statusLabel.setText("Waiting for opponent...");

            if (out != null) {
                out.println(r + "," + c);
            }

            checkGameState();
        }
    }

    // Called by ReceiverThread when the opponent makes a move over the network
    public void applyOpponentMove(int r, int c) {
        buttons[r][c].setText(String.valueOf(opponentMark));
        isMyTurn = true;
        statusLabel.setText("Your turn (" + myMark + ")");
        checkGameState();

        if (isComputerOpponent && isMyTurn && gameActive) {
            new Thread(() -> {
                try {
                    // Add a small delay
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                SwingUtilities.invokeLater(() -> makeComputerMove());
            }).start();
        }
    }

    // Checks for a win or draw
    private void checkGameState() {
        String[][] board = new String[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c] = buttons[r][c].getText();
            }
        }

        // Check rows, columns, and diagonals
        for (int i = 0; i < 3; i++) {
            if (checkLine(board[i][0], board[i][1], board[i][2])) endGame(board[i][0]);
            if (checkLine(board[0][i], board[1][i], board[2][i])) endGame(board[0][i]);
        }
        if (checkLine(board[0][0], board[1][1], board[2][2])) endGame(board[0][0]);
        if (checkLine(board[0][2], board[1][1], board[2][0])) endGame(board[0][2]);

        // Check for draw
        if (gameActive) {
            boolean isDraw = true;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c].isEmpty()) isDraw = false;
                }
            }
            if (isDraw) {
                statusLabel.setText("Game Over! It's a Draw!");
                gameActive = false;
                promptPlayAgain();
            }
        }
    }

    private boolean checkLine(String s1, String s2, String s3) {
        return !s1.isEmpty() && s1.equals(s2) && s2.equals(s3);
    }

    private void endGame(String winner) {
        gameActive = false;
        if (winner != null) {
            if (winner.charAt(0) == myMark) {
                statusLabel.setText("Game Over! You Win!");
                JOptionPane.showMessageDialog(this, "Congratulations, You Win!");
            } else {
                statusLabel.setText("Game Over! " + winner + " Wins!");
                JOptionPane.showMessageDialog(this, "You Lose!");
            }
        }

        promptPlayAgain();
    }

    private void promptPlayAgain() {
        int response = JOptionPane.showConfirmDialog(this,
                "Do you want to play again?", "Play Again?",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (response == JOptionPane.YES_OPTION) {
            resetGame();
            if (out != null) {
                out.println("RESET");
            }
        } else {
            System.exit(0);
        }
    }

    public void resetGame() {
        if (gameActive) return; // Don't reset if game is still running

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                buttons[r][c].setText("");
            }
        }
        // Both games effectively swap starting conditions if you implement it 
        // to alternate, but for simplicity, X always starts. 
        isMyTurn = myMark == 'X'; 
        gameActive = true;

        statusLabel.setText(isMyTurn ? "Your turn (" + myMark + ")" : "Waiting for opponent...");

        if (isComputerOpponent && isMyTurn) {
            new Thread(() -> {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                SwingUtilities.invokeLater(() -> makeComputerMove());
            }).start();
        }
    }
}

