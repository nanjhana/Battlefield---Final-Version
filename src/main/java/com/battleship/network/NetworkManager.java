package com.battleship.network;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

public class NetworkManager {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private final Consumer<NetworkMessage> onMessageReceived;
    private final Runnable onConnected;
    private final Consumer<String> onError;

    public NetworkManager(Consumer<NetworkMessage> onMessageReceived,
                          Runnable onConnected,
                          Consumer<String> onError) {
        this.onMessageReceived = onMessageReceived;
        this.onConnected = onConnected;
        this.onError = onError;
    }

    // Player 1: Host a match
    public void startHost(int port) {
        Thread thread = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                socket = serverSocket.accept();
                setupStreams();
                SwingUtilities.invokeLater(onConnected);
                listenLoop();
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> onError.accept("Host error: " + e.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    // Player 2: Join an existing host (LAN IP or public tunnel IP)
    public void connectToHost(String hostIp, int port) {
        Thread thread = new Thread(() -> {
            try {
                socket = new Socket(hostIp, port);
                setupStreams();
                SwingUtilities.invokeLater(onConnected);
                listenLoop();
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> onError.accept("Connection failed: " + e.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void setupStreams() throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    private void listenLoop() {
        try {
            while (!socket.isClosed()) {
                NetworkMessage msg = (NetworkMessage) in.readObject();
                SwingUtilities.invokeLater(() -> onMessageReceived.accept(msg));
            }
        } catch (IOException | ClassNotFoundException e) {
            SwingUtilities.invokeLater(() ->
                onMessageReceived.accept(new NetworkMessage(NetworkMessage.Type.DISCONNECT)));
        }
    }

    public synchronized void send(NetworkMessage message) {
        try {
            if (out != null) {
                out.writeObject(message);
                out.flush();
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> onError.accept("Send failed: " + e.getMessage()));
        }
    }

    public void close() {
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }
}