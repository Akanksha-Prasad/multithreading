package multithreading.invokeall;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;

public class InvokeAllExample {
    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(2);
        Collection<Callable<String>> allTasks = Arrays.asList(() -> "Task 1", () -> "Task 2");
        try {
            //Process results
            List<Future<String>> results = executorService.invokeAll(allTasks);
            //Process timeout results
            List<Future<String>> timeoutResults = executorService.invokeAll(allTasks, 1, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }
}
