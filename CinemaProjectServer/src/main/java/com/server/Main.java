package com.server;

import com.server.utility.ClientThread;
import com.server.utility.PasswordHasher;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final int PORT = 7777;
    private static ServerSocket serverSocket;
    private static ClientThread clientThread;
    private static Thread thread;
    private static List<Socket> currentSockets = new ArrayList<>();
    public static void main(String[] args) {
        try {
            double v = 10.5;
            serverSocket = new ServerSocket(PORT);
            while (true) {
                for (Socket socket : currentSockets) {
                    if (socket.isClosed()) {
                        currentSockets.remove(socket);
                        continue;
                    }
                    String socketConnectionInfo = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
                    System.out.println(socketConnectionInfo);
                }
                Socket socket = serverSocket.accept();
                currentSockets.add(socket);
                clientThread = new ClientThread(socket);
                thread = new Thread(clientThread);
                thread.start();
                System.out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (serverSocket != null && !serverSocket.isClosed()) {
                try {
                    serverSocket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}