package edu.chat.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {

    private static final Logger log = LoggerFactory.getLogger(ChatClient.class);

    private static final String HOST = "localhost";
    private static final int PORT = 5555;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private final ConsoleUI ui = new ConsoleUI();
    private volatile boolean running = true;

    public void start() {
        try {
            socket = new Socket(HOST, PORT);
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            log.info("Подключение к {}:{} установлено", HOST, PORT);

            if (!register()) {
                System.out.println("Не удалось подключиться.");
                close();
                return;
            }

            Thread reader = new Thread(this::readLoop, "ServerReader");
            reader.setDaemon(true);
            reader.start();

            menuLoop();

        } catch (IOException e) {
            log.error("Ошибка подключения: {}", e.getMessage());
            System.out.println("Не удалось подключиться к серверу.");
        } finally {
            close();
        }
    }

    private boolean register() throws IOException {
        while (true) {
            String nick = ui.askNickname();
            if (nick.isEmpty()) {
                System.out.println("Ник не может быть пустым.");
                continue;
            }
            out.println("NICK:" + nick);

            String response = in.readLine();
            if ("OK".equals(response)) {
                System.out.println("Вы вошли как " + nick);
                return true;
            } else if (response != null && response.startsWith("ERROR:")) {
                System.out.println("Ошибка: " + response.substring("ERROR:".length()));

            } else {
                System.out.println("Неожиданный ответ сервера: " + response);
                return false;
            }
        }
    }

    private void readLoop() {
        try {
            String line;
            while ((line = in.readLine()) != null) {

                System.out.println(line);
            }
        } catch (IOException e) {
            if (running) log.warn("Соединение с сервером потеряно: {}", e.getMessage());
        }
    }

    private void menuLoop() {
        while (running) {
            int choice = ui.askMessageType();
            switch (choice) {
                case 0 -> {
                    running = false;
                    out.println("BYE"); 
                }
                case 1 -> sendPrivate();
                case 2 -> sendBroadcast();
                default -> System.out.println("Некорректный выбор.");
            }
        }
    }

    private void sendPrivate() {
        out.println("LIST");
        try {
        } catch (Exception ignored) { }

        System.out.print("Введите ник получателя: ");
        String recipient = new java.util.Scanner(System.in).nextLine().trim();
        if (recipient.isEmpty()) {
            System.out.println("Отмена.");
            return;
        }
        String text = ui.askMessageText();
        if (text.isEmpty()) return;

        out.println("PRIVATE:" + recipient + ":" + text);
    }

    private void sendBroadcast() {
        String text = ui.askMessageText();
        if (text.isEmpty()) return;
        out.println("BROADCAST:" + text);
    }

    public void close() {
        running = false;
        try {
            if (out != null) out.println("BYE");
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            log.warn("Ошибка при закрытии сокета: {}", e.getMessage());
        }
        log.info("Клиент закрыт");
    }

    public static void main(String[] args) {
        new ChatClient().start();
    }
}