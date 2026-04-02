package multithreading.sleepvswait;

public class MainClass {
    public static void main(String[] args) {
        final SharedResource sharedResource = new SharedResource();
        //Two threads that will wait on the same sharedResource
        Thread t1 = new Thread(() -> sharedResource.waitExample(), "Thread-1");
        Thread t2 = new Thread(() -> sharedResource.waitExample(), "Thread-2");
        //A notifier thread that will wake them up one by one
        Thread notifier = new Thread(() -> {
            try {
                //Give t1 and t2 time to call wait() first
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            sharedResource.notifyOne();
            try {
                //wait a bit more, then notify again
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            sharedResource.notifyOne();
        },"Notifier");
        //Start all threads
        t1.start();
        t2.start();
        notifier.start();
    }
}
