// One handler object per connected client
//This class will run in its own thread
import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final String userID;
    private final ChatServer server;
    private final BufferedReader in;
    private final PrintWriter out;


    public ClientHandler(Socket clientSocket, String userID, ChatServer chatServer) {
        this.socket = clientSocket;
        this.userID = userID;
        this.server = chatServer;
        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(),  true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getUserID() {
        return userID;
    }

    public void sendMessage(String message) {
        out.println(message);
    }

    @Override
    public void run() {
        System.out.println(userID + " handler started.");
        try  {
            String message;
            while((message = in.readLine()) != null) {
                System.out.println(userID + ": " + message);

                // send message to all clients through server
                server.broadcastMessage(userID + ": " + message, this);
            }
        } catch (IOException e) {
            System.out.println(userID + " disconnected.");
        } finally {
            server.removeClient(this);
            try {
                socket.close();
                System.out.println(userID + " handler stopped.");
            } catch (IOException e) {
                System.out.println("Error closing socket: " + e.getMessage());
            }
        }
    }
}
