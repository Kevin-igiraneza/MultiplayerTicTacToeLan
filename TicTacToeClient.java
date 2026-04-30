import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class TicTacToeClient {
    public static void main(String[] args) {
        System.out.println("Starting Tic-Tac-Toe Client...");
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter server IP address (e.g. localhost or 192.168.x.x): ");
        String serverAddress = scanner.nextLine();
        int port = 5555;

        boolean isLocalhost = serverAddress.equalsIgnoreCase("localhost") || serverAddress.equals("127.0.0.1");

        try {
            Socket socket = new Socket(serverAddress, port);
            System.out.println("Connected to the server!");

            // Setup input and output streams for the socket
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Create the game board for Client (Player 2 is O, goes second)
            GameBoard board = new GameBoard("Tic-Tac-Toe - CLIENT (Player 2 - O)", 'O', 'X', false);
            board.setWriter(out); // Allow the board to send moves
            board.setComputerOpponent(isLocalhost);
            board.setVisible(true);

            // MULTITHREADING USED HERE: Start a separate thread to receive messages

            // This ensures the GUI stays responsive while waiting.
            ReceiverThread receiver = new ReceiverThread(in, board);
            receiver.start();

        } catch (Exception e) {
            System.out.println("Could not connect to server.");
            e.printStackTrace();
        }
    }
}
