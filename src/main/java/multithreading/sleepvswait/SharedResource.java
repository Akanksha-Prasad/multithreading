package multithreading.sleepvswait;

public class SharedResource {

    public synchronized void waitExample() {
        System.out.println(Thread.currentThread().getName() + ": Entering waitExample...");
        try {
            System.out.println(Thread.currentThread().getName() + ": Calling wait()..");
            wait();
            System.out.println(Thread.currentThread().getName() + ": Resumed after notify.");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public synchronized void notifyOne() {
        System.out.println(Thread.currentThread().getName()+": Calling notify()..");
        notify();
    }
}
