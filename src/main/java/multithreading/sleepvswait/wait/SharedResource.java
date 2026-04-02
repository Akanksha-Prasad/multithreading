package multithreading.sleepvswait.wait;

import java.time.Instant;

public class SharedResource {
    synchronized void waitExample() {
        System.out.println(Thread.currentThread().getName() + " is waiting...");
        try {
            wait();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println(Thread.currentThread().getName() + " resumed after notify.");
    }

    synchronized void notifyExample() {
        System.out.println("Notifying a waiting thread...");
        notify();
    }
}
