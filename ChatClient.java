// Client side application
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Scanner input;

    public ChatClient(String host, int port) {
        try {
            socket = new Socket(host, port);
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
            this.input = new Scanner(System.in);

            System.out.println("Connected to chat server.");
        } catch (IOException e) {
            System.out.println("Could not connect to the server.");
        }
    }

    public void startClient() {

        if (in == null || out == null || input == null) {
            System.out.println("Client is not connected. Exiting.");
            return;
        }

        // Thread for receiving messages from server
        Thread receiveThread = new Thread(() -> {
            try {
                String message;
                while ((message = this.in.readLine()) != null) {
                    System.out.println(message);
                }
            } catch (IOException e) {
                System.out.println("Connection to server lost.");
            }
        });

        receiveThread.start();

        // Main thread for sending messages
        do {
            String message = input.nextLine();
            out.println(message);
        } while (true);
    }

    public static  void main(String[] args) {
        ChatClient client = new ChatClient("localhost", 8000);
        client.startClient();
    }
}
