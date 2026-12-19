public class Task1ThreadsDemo {

    public static void main(String[] args) throws InterruptedException {
        Thread evenThread = new EvenThread();
        Thread oddThread  = new Thread(new OddRunnable());

        evenThread.start();
        oddThread.start();

        evenThread.join();
        oddThread.join();

        System.out.println("Task 1 завершён.");
    }
}