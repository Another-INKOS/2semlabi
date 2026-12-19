public class Task2WarehouseDemo {

    public static void main(String[] args) throws InterruptedException {
        int consumersCount = 4;
        int ordersPerConsumer = Consumer.ORDERS_PER_CONSUMER;
        int totalOrders = consumersCount * ordersPerConsumer;

        ShoeWarehouse warehouse = new ShoeWarehouse();

        Thread producer = new Thread(new Producer(warehouse, totalOrders), "Producer");
        producer.start();

        Thread[] consumers = new Thread[consumersCount];
        for (int i = 0; i < consumersCount; i++) {
            consumers[i] = new Thread(
                    new Consumer(warehouse, ordersPerConsumer),
                    "Consumer-" + (i + 1));
            consumers[i].start();
        }

        producer.join();
        for (Thread c : consumers) {
            c.join();
        }

        System.out.println("Task 2 завершён. Остаток на складе: " + warehouse.size());
    }
}