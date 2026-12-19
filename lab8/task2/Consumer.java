public class Consumer implements Runnable {

    public static final int ORDERS_PER_CONSUMER = 5;

    private final ShoeWarehouse warehouse;
    private final int count;

    public Consumer(ShoeWarehouse warehouse, int count) {
        this.warehouse = warehouse;
        this.count = count;
    }

    @Override
    public void run() {
        for (int i = 0; i < count; i++) {
            Order order = warehouse.fulfillOrder();
            if (order == null) {
                return;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        System.out.println("[" + Thread.currentThread().getName() + "] обработано заказов: " + count);
    }
}