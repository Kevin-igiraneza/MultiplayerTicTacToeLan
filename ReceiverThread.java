import java.io.BufferedReader;
import java.io.IOException;
import javax.swing.SwingUtilities;

// MULTITHREADING USED HERE
// This class extends Thread so it can run independently of the Java Swing GUI thread.
// It constantly listens to the input stream from the socket so the GUI doesn't freeze.
public class ReceiverThread extends Thread {
    private BufferedReader in;
    private GameBoard board;

    public ReceiverThread(BufferedReader in, GameBoard board) {
        this.in = in;
        this.board = board;
    }

    @Override
    public void run() {
        try {
            String message;
            // The thread runs in an infinite loop while the connection is open, waiting for messages.
            while ((message = in.readLine()) != null) {
                if (message.equals("RESET")) {
                    SwingUtilities.invokeLater(() -> board.resetGame());
                    continue;
                }
                // Expected message format: "row,col" -> e.g. "0,1"
                String[] parts = message.split(",");
                if (parts.length == 2) {
                    int r = Integer.parseInt(parts[0]);
                    int c = Integer.parseInt(parts[1]);
                    // Update the GUI with the opponent's move
                    SwingUtilities.invokeLater(() -> board.applyOpponentMove(r, c));
                }
            }
        } catch (IOException e) {
            System.out.println("Connection closed or error occurred.");
            e.printStackTrace();
        }
    }
}
