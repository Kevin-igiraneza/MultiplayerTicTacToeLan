import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TicTacToeServer {
    public static void main(String[] args) {
        System.out.println("Starting Tic-Tac-Toe Server...");
        int port = 5555;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Waiting for Player 2 (Client) to connect on port " + port + "...");
            Socket socket = serverSocket.accept();
            System.out.println("Player 2 connected!");

            // Setup input and output streams for the socket
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Create the game board for Server (Player 1 is X, goes first)
            GameBoard board = new GameBoard("Tic-Tac-Toe - SERVER (Player 1 - X)", 'X', 'O', true);
            board.setWriter(out); // Allow the board to send moves
            board.setVisible(true);

            // MULTITHREADING USED HERE: Start a separate thread to receive messages
            // This prevents the application from pausing while waiting for the opponent.
            ReceiverThread receiver = new ReceiverThread(in, board);
            receiver.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
