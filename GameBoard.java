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
    }

    // Called by ReceiverThread when the opponent makes a move over the network
    public void applyOpponentMove(int r, int c) {
        buttons[r][c].setText(String.valueOf(opponentMark));
        isMyTurn = true;
        statusLabel.setText("Your turn (" + myMark + ")");
        checkGameState();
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
            }
        }
    }

    private boolean checkLine(String s1, String s2, String s3) {
        return !s1.isEmpty() && s1.equals(s2) && s2.equals(s3);
    }

    private void endGame(String winner) {
        gameActive = false;
        if (winner.charAt(0) == myMark) {
            statusLabel.setText("Game Over! You Win!");
            JOptionPane.showMessageDialog(this, "Congratulations, You Win!");
        } else {
            statusLabel.setText("Game Over! " + winner + " Wins!");
            JOptionPane.showMessageDialog(this, "You Lose!");
        }
    }
}
