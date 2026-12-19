package edu.chat.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {

    private static final Logger log = LoggerFactory.getLogger(ChatServer.class);

    public static final int PORT = 5555;

    private final ClientRepository repository = new ClientRepository();
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private volatile boolean running = true;

    public void start() {
        log.info("Сервер запускается на порту {}", PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            log.info("Сервер запущен. Ожидание клиентов...");

            while (running) {
                Socket clientSocket = serverSocket.accept();
                log.info("Новое подключение: {}:{}",
                        clientSocket.getInetAddress(), clientSocket.getPort());
                pool.submit(new ClientHandler(clientSocket, repository));
            }
        } catch (IOException e) {
            log.error("Ошибка сервера", e);
        } finally {
            pool.shutdownNow();
            log.info("Сервер остановлен");
        }
    }

    public void stop() {
        running = false;
    }

    public static void main(String[] args) {
        new ChatServer().start();
    }
}