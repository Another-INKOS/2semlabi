
public class EvenThread extends Thread {

    @Override
    public void run() {
        for (int i = 0, value = 0; i < 5; i++, value += 2) {
            System.out.println("[EvenThread] чётное: " + value);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}