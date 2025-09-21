package com.example.cinemasystemclient.utility;

import com.example.cinemasystemclient.schemas.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientSocket {
    private static final ClientSocket INSTANCE = new ClientSocket();
    private static Socket socket;
    private User user;
    private BufferedReader in;
    private PrintWriter out;

    private ClientSocket() {
        try {
            socket = new Socket("localhost", 7777);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void setSocket(Socket socket) {
        ClientSocket.socket = socket;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setIn(BufferedReader in) {
        this.in = in;
    }

    public void setOut(PrintWriter out) {
        this.out = out;
    }

    public static Socket getSocket() {
        return socket;
    }

    public User getUser() {
        return user;
    }

    public static ClientSocket getInstance() {
        return INSTANCE;
    }

    public BufferedReader getIn() {
        return in;
    }

    public PrintWriter getOut() {
        return out;
    }
}
