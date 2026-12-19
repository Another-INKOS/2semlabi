import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Task3ExecutorDemo {

    public static void main(String[] args) throws InterruptedException {
        int consumersCount = 4;
        int ordersPerConsumer = 5;
        int totalOrders = consumersCount * ordersPerConsumer;

        ShoeWarehouseExecutor warehouse = new ShoeWarehouseExecutor(consumersCount);
        ExecutorService producerPool = Executors.newSingleThreadExecutor();
        for (int i = 0; i < consumersCount; i++) {
            warehouse.submitConsumer(ordersPerConsumer);
        }
        producerPool.submit(() -> {
            for (int i = 1; i <= totalOrders; i++) {
                String shoeType = ShoeWarehouseExecutor.SHOE_TYPES.get(
                        i % ShoeWarehouseExecutor.SHOE_TYPES.size());
                int quantity = 1 + (i % 10);
                warehouse.receiveOrder(new Order(i, shoeType, quantity));
            }
            System.out.println("[Producer] сгенерировано заказов: " + totalOrders);
        });

        producerPool.shutdown();
        producerPool.awaitTermination(30, TimeUnit.SECONDS);

        warehouse.shutdownAndAwait();

        System.out.println("Task 3 завершён. Остаток на складе: " + warehouse.size());
    }
}