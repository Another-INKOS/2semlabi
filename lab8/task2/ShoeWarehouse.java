import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Склад — общий разделяемый ресурс для Producer/Consumer.
 */
public class ShoeWarehouse {

    /** Список типов товаров (публичное статическое поле). */
    public static final List<String> SHOE_TYPES = List.of(
            "Nike", "Adidas", "Puma", "Reebok", "New Balance"
    );

    /** Вместимость очереди. */
    public static final int CAPACITY = 5;

    private final Deque<Order> orders = new ArrayDeque<>(CAPACITY);

    /**
     * Producer: добавить заказ. Если очередь заполнена — ждём.
     */
    public synchronized void receiveOrder(Order order) {
        while (orders.size() >= CAPACITY) {
            try {
                System.out.println("[Producer] очередь заполнена, ждём...");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        orders.addLast(order); // FIFO
        System.out.println("[Producer] принят заказ: " + order);
        notifyAll(); // разбудить потребителей
    }

    /**
     * Consumer: забрать заказ. Если очередь пуста — ждём.
     */
    public synchronized Order fulfillOrder() {
        while (orders.isEmpty()) {
            try {
                System.out.println("[" + Thread.currentThread().getName() + "] очередь пуста, ждём...");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        Order order = orders.removeFirst(); // FIFO
        System.out.println("[" + Thread.currentThread().getName() + "] выдан заказ: " + order);
        notifyAll(); // разбудить продюсера
        return order;
    }

    /** Текущий размер очереди (для отладки/тестов). */
    public synchronized int size() {
        return orders.size();
    }
}