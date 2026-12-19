package edu.chat.server;

import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientRepository {

    private final Map<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public boolean add(String nickname, PrintWriter out) {
        return clients.putIfAbsent(nickname, out) == null;
    }

    public void remove(String nickname) {
        clients.remove(nickname);
    }
    public List<String> nicknames() {
        return clients.keySet().stream().sorted().toList();
    }

    public boolean sendTo(String nickname, String message) {
        PrintWriter out = clients.get(nickname);
        if (out == null) return false;
        synchronized (out) {
            out.println(message);
        }
        return true;
    }

    public void broadcast(String message) {
        for (PrintWriter out : clients.values()) {
            synchronized (out) {
                out.println(message);
            }
        }
    }

    public int size() {
        return clients.size();
    }
}