void main() {
    ChatServer server = new ChatServer(8000);
    server.startServer();
    ChatClient client = new ChatClient("localhost", 8000);
    client.startClient();
}

