
public class OddRunnable implements Runnable {

    @Override
    public void run() {
        for (int i = 0, value = 1; i < 5; i++, value += 2) {
            System.out.println("[OddRunnable] нечётное: " + value);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}