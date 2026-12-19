package edu.chat.client;

import java.util.Scanner;

/**
 * Консольный ввод/вывод клиента.
 */
public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);

    public String askNickname() {
        System.out.print("Введите ваш ник: ");
        return scanner.nextLine().trim();
    }

    public int askMessageType() {
        System.out.println("\n--- Меню ---");
        System.out.println("1 — личное сообщение");
        System.out.println("2 — широковещательное сообщение");
        System.out.println("0 — выход");
        System.out.print("Выбор: ");
        String s = scanner.nextLine().trim();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public String askMessageText() {
        System.out.print("Текст сообщения: ");
        return scanner.nextLine();
    }

    public String chooseRecipient(String usersLine) {
        System.out.println("Подключённые пользователи:");
        String[] users = usersLine.isEmpty() ? new String[0] : usersLine.split(",");
        for (int i = 0; i < users.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, users[i]);
        }
        System.out.print("Введите номер получателя: ");
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim());
            if (idx < 1 || idx > users.length) return null;
            return users[idx - 1];
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public void print(String text) {
        System.out.println(text);
    }
}