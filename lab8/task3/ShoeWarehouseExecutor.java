import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.*;

public class ShoeWarehouseExecutor {

    public static final List<String> SHOE_TYPES = List.of(
            "Nike", "Adidas", "Puma", "Reebok", "New Balance"
    );

    public static final int CAPACITY = 5;

    private final Deque<Order> orders = new ArrayDeque<>(CAPACITY);

    private final ExecutorService consumerPool;

    public ShoeWarehouseExecutor(int consumerThreads) {
        this.consumerPool = Executors.newFixedThreadPool(consumerThreads,
                r -> {
                    Thread t = new Thread(r);
                    t.setName("Warehouse-Consumer-" + t.getId());
                    return t;
                });
    }

    public synchronized void receiveOrder(Order order) {
        while (orders.size() >= CAPACITY) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        orders.addLast(order);
        System.out.println("[Producer] принят заказ: " + order);
        notifyAll();
    }

    public synchronized Order fulfillOrder() {
        while (orders.isEmpty()) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        Order order = orders.removeFirst();
        System.out.println("[" + Thread.currentThread().getName() + "] выдан заказ: " + order);
        notifyAll();
        return order;
    }

    public void submitConsumer(int ordersToProcess) {
        consumerPool.submit(() -> {
            for (int i = 0; i < ordersToProcess; i++) {
                Order order = fulfillOrder();
                if (order == null) return;
                try {
                    Thread.sleep(50); // имитация обработки
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            System.out.println("[" + Thread.currentThread().getName()
                    + "] обработано заказов: " + ordersToProcess);
        });
    }

    public void shutdownAndAwait() throws InterruptedException {
        consumerPool.shutdown();
        if (!consumerPool.awaitTermination(30, TimeUnit.SECONDS)) {
            consumerPool.shutdownNow();
        }
    }

    public synchronized int size() {
        return orders.size();
    }
}