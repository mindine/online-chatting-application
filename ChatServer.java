// Main Server loop
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatServer {
    private final int port;
    private final List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());
    private int IDCounter;
    public ChatServer(int port) {
        this.port = port;
        this.IDCounter = 0;
    }

    public void startServer() {

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started successfully and listening on port " + port);

            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();

                    IDCounter++;
                    String userID = "USR" + IDCounter;

                    System.out.println(userID + " connected");

                    ClientHandler clientHandler = new ClientHandler(clientSocket, userID, this);
                    clients.add(clientHandler);

                    Thread newThread = new Thread(clientHandler);
                    newThread.start();
                } catch (IOException e) {
                    System.out.println("Error accepting client connection " + e.getMessage() );
                }
            }
        } catch (IOException e) {
            System.out.println("Server failed to start: " + e.getMessage());
        }
    }

    public List<ClientHandler> getClients() {
        return clients;
    }

    public void broadcastMessage(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : getClients()) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }

    public void removeClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
        System.out.println(clientHandler.getUserID() + " removed from chat.");
    }

    public static void main(String[] args) {
        ChatServer server = new ChatServer(8000);
        server.startServer();
    }
}
