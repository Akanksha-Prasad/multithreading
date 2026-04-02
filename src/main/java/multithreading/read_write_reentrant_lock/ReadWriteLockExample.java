package multithreading.read_write_reentrant_lock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ReadWriteLockExample {

    private final ReentrantReadWriteLock readWriteLock = new ReentrantReadWriteLock();
    private int logValue = 0;

    private void simulateWork() {
        long sum = 0;
        for (int i = 0; i < 500000; i++) {
            sum+=0;
        }
    }

    //Write operation: exclusively updates the shared logValue.
    public void writeValue(String taskName, int newValue) {
        readWriteLock.writeLock().lock();
        try {
            System.out.println(taskName + " (write): Acquired write lock.");
            simulateWork();
            logValue = newValue;
            System.out.println(taskName + "(write): Updated logValue to " + logValue);
        } finally {
            System.out.println(taskName + "(write): Released write lock.");
            readWriteLock.writeLock().unlock();
        }
    }

    //Read operation: reads the shared logValue.
    public void readValue(String taskName) {
        readWriteLock.readLock().lock();
        try {
            System.out.println(taskName + "(read): Acquired read lock. Reading logValue: " + logValue);
            simulateWork();
        } finally {
            System.out.println(taskName + "(read): Released read lock.");
            readWriteLock.readLock().unlock();
        }
    }

    public static void main(String[] args) {
        ReadWriteLockExample example = new ReadWriteLockExample();
        ExecutorService executorService = Executors.newFixedThreadPool(4);

        executorService.submit(() -> example.readValue("Reader1"));
        executorService.submit(() -> example.readValue("Reader2"));
        executorService.submit(() -> example.readValue("Reader3"));

        executorService.submit(() -> example.writeValue("Writer1", 5));

        executorService.submit(() -> example.readValue("Reader1"));
        executorService.submit(() -> example.readValue("Reader2"));

        executorService.submit(() -> example.writeValue("Writer2", 7));

        executorService.submit(() -> example.readValue("Reader3"));

        executorService.shutdown();

        try {
            if(!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                System.out.println("Timeout waiting for tasks to finish");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
