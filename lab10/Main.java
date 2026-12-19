package edu.chat;

import edu.chat.client.ChatClient;
import edu.chat.server.ChatServer;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("server")) {
            new ChatServer().start();
        } else {
            new ChatClient().start();
        }
    }
}