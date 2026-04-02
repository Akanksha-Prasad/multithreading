package multithreading.threadpool;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ScheduledExecutorServiceExample {

    public static void main(String[] args) {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(() -> {
           System.out.println("Running every 2 seconds");
        },0,2, TimeUnit.SECONDS);

        scheduler.schedule(() -> System.out.println("Run once later"), 2, TimeUnit.SECONDS);

        scheduler.scheduleAtFixedRate(() -> System.out.println("Fixed Rate Task"),
                0, 2, TimeUnit.SECONDS);

        scheduler.scheduleWithFixedDelay(() -> System.out.println("Fixed Delay Task"),
                0, 2, TimeUnit.SECONDS);

    }
}
