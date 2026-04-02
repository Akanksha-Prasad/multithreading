package multithreading.sleepvswait.wait;

import multithreading.sleepvswait.wait.SharedResource;

public class WaitNotifyExample {

    public static void main(String[] args) {
        SharedResource sharedResource = new SharedResource();
        //Thread 1 (Waits)
        Thread t1 = new Thread(() -> sharedResource.waitExample(), "Thread-1");

        //Thread 2 (Notifies after 2 seconds)
        Thread t2 = new Thread(() -> {
            try {
                Thread.sleep(2000);
                sharedResource.notifyExample();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }, "Thread-2");

        t1.start();
        t2.start();
    }
}
