Multiplayer Tic-Tac-Toe over LAN - Project Report

## Overview
This is a simple two-player Tic-Tac-Toe game built in Java. It allows two players to play across a Local Area Network (LAN) using a Server-Client architecture.

## How Multithreading is Used
In network programming, `BufferedReader.readLine()` is a blocking method. If we try to read a message from the socket on the main GUI thread, the entire user interface will freeze while waiting for the other player to move. 

To solve this we use **Multithreading**.
- The main thread handles the Swing GUI, drawing the board and detecting user clicks.
- The `ReceiverThread` class extends `Thread`. It runs in the background concurrently, continuously listening to the input stream from the socket. 
- When `ReceiverThread` receives a move, it updates the `GameBoard` without freezing the main application.

## How to Run This Project in IntelliJ IDEA / NetBeans
1. Create a new Java project.
2. Copy the four Java files (`TicTacToeServer.java`, `TicTacToeClient.java`, `GameBoard.java`, `ReceiverThread.java`) into your `src` folder.
3. If using packages, ensure all files define the same package at the top.
4. Build the project.

### Testing on One Computer (Localhost)
1. Run `TicTacToeServer.java` first. You will see a console message waiting for a connection.
2. Run `TicTacToeClient.java`.
3. In the client’s console, it will ask for the IP address. Type `localhost` and hit Enter.
4. Both GUI windows will open and you can play against yourself!

### Playing Across Two Computers on the Same Network
1. On Computer A (the Server), find its local IP Address:
   - Open Command Prompt (Windows).
   - Type `ipconfig` and press Enter.
   - Look for the **IPv4 Address** (e.g., `192.168.1.5`).
2. Run `TicTacToeServer.java` on Computer A.
3. On Computer B (the Client), run `TicTacToeClient.java`.
4. When asked for the IP Address, type Computer A's IPv4 address (`192.168.1.5`) and press Enter.
5. The connection will be established and you can play across the network!

## Step by Step Explanation of Code
1. **TicTacToeServer**: It starts a `ServerSocket` on port 5555 and uses `.accept()` to wait for a client. When connected, it sets up the GameBoard as Player 1 ('X').
2. **TicTacToeClient**: It attempts to connect to the Server's IP address on port 5555 using a `Socket`. On success, it sets up the GameBoard as Player 2 ('O').
3. **GameBoard**: This class extends `JFrame` and draws a 3x3 grid of `JButton`s. When a player clicks a button, we write the player's letter locally, then send a message like "row,col" over the socket's `PrintWriter`. It also checks for win/draw shapes each turn.
4. **ReceiverThread**: Both Server and Client start an instance of this thread. The thread infinite loops `readLine()`. When it receives "row,col", it triggers the `GameBoard.applyOpponentMove()` to update the local interface to reflect what the other person did.
