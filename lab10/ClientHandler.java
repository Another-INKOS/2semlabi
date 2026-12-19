package edu.chat.server;

import edu.chat.protocol.MessageType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(ClientHandler.class);

    private final Socket socket;
    private final ClientRepository repository;

    private BufferedReader in;
    private PrintWriter out;
    private String nickname;

    public ClientHandler(Socket socket, ClientRepository repository) {
        this.socket = socket;
        this.repository = repository;
    }

    @Override
    public void run() {
        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String line = in.readLine();
            if (line == null || !line.startsWith("NICK:")) {
                out.println("ERROR:Первое сообщение должно быть NICK:<ник>");
                return;
            }
            String requested = line.substring("NICK:".length()).trim();
            if (requested.isEmpty()) {
                out.println("ERROR:Пустой ник");
                return;
            }
            if (!repository.add(requested, out)) {
                out.println("ERROR:Ник уже занят");
                log.warn("Попытка занять занятый ник: {}", requested);
                return;
            }
            nickname = requested;
            log.info("Клиент подключился: {} ({}:{})",
                    nickname, socket.getInetAddress(), socket.getPort());
            out.println("OK");
            repository.broadcast("[SERVER -> ALL]: " + nickname + " присоединился к чату");

            String msg;
            while ((msg = in.readLine()) != null) {
                handleMessage(msg);
            }
        } catch (IOException e) {
            log.warn("Ошибка ввода-вывода у клиента {}: {}", nickname, e.getMessage());
        } finally {
            disconnect();
        }
    }

    private void handleMessage(String line) {
        try {
            if (line.equals("LIST")) {
                String users = String.join(",", repository.nicknames());
                out.println("USERS:" + users);
                log.info("Клиент {} запросил список пользователей ({} чел.)",
                        nickname, repository.size());
                return;
            }

            if (line.startsWith("BROADCAST:")) {
                String text = line.substring("BROADCAST:".length());
                String formatted = "[" + nickname + " -> ALL]: " + text;
                repository.broadcast(formatted);
                log.info("BROADCAST от={} кому=ALL текст=\"{}\"", nickname, text);
                return;
            }

            if (line.startsWith("PRIVATE:")) {

                String rest = line.substring("PRIVATE:".length());
                int sep = rest.indexOf(':');
                if (sep <= 0) {
                    out.println("ERROR:Неверный формат PRIVATE");
                    return;
                }
                String recipient = rest.substring(0, sep);
                String text      = rest.substring(sep + 1);

                if (!repository.sendTo(recipient, "[" + nickname + " -> " + recipient + "]: " + text)) {
                    out.println("ERROR:Получатель не найден: " + recipient);
                    log.warn("PRIVATE от={} кому={} — получатель не найден", nickname, recipient);
                    return;
                }

                out.println("[" + nickname + " -> " + recipient + "]: " + text);
                log.info("PRIVATE от={} кому={} текст=\"{}\"", nickname, recipient, text);
                return;
            }

            out.println("ERROR:Неизвестный тип сообщения");
            log.warn("Неизвестное сообщение от {}: {}", nickname, line);

        } catch (Exception e) {
            log.error("Ошибка обработки сообщения от {}", nickname, e);
            out.println("ERROR:Внутренняя ошибка сервера");
        }
    }

    private void disconnect() {
        if (nickname != null) {
            repository.remove(nickname);
            repository.broadcast("[SERVER -> ALL]: " + nickname + " покинул чат");
            log.info("Клиент отключился: {}", nickname);
        }
        try { socket.close(); } catch (IOException ignored) { }
    }
}