package multithreading.rubrik_questions;

import java.util.*;
import java.util.concurrent.locks.*;

public class Bathroom {

    enum Party {
        DEMOCRAT, REPUBLICAN
    }

    static class Person implements Runnable {
        String name;
        Party party;
        Bathroom bathroom;

        public Person(String name, Party party, Bathroom bathroom) {
            this.name = name;
            this.party = party;
            this.bathroom = bathroom;
        }

        @Override
        public void run() {
            try {
                bathroom.enter(this);
                useBathroom();
                bathroom.exit(this);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        private void useBathroom() throws InterruptedException {
            int time = f(name);
            System.out.println(name + " (" + party + ") using bathroom for " + time + " sec");
            Thread.sleep(time * 1000);
        }

        private int f(String name) {
            return (name.length() % 3) + 1; // sample varying time
        }
    }

    // ---------------- CORE LOGIC ----------------

    private final int CAPACITY = 3;

    private int currentCount = 0;
    private Party currentParty = null;

    private final Queue<Person> democratsQueue = new LinkedList<>();
    private final Queue<Person> republicansQueue = new LinkedList<>();

    private final Lock lock = new ReentrantLock(true); // fair lock
    private final Condition democratsCond = lock.newCondition();
    private final Condition republicansCond = lock.newCondition();

    public void enter(Person p) throws InterruptedException {
        lock.lock();
        try {
            // Add to respective queue
            if (p.party == Party.DEMOCRAT) {
                democratsQueue.offer(p);
            } else {
                republicansQueue.offer(p);
            }

            while (!canEnter(p)) {
                if (p.party == Party.DEMOCRAT) {
                    democratsCond.await();
                } else {
                    republicansCond.await();
                }
            }

            // Remove from queue
            if (p.party == Party.DEMOCRAT) {
                democratsQueue.poll();
            } else {
                republicansQueue.poll();
            }

            // Assign party if bathroom was empty
            if (currentCount == 0) {
                currentParty = p.party;
            }

            currentCount++;
            System.out.println(p.name + " ENTERED (" + p.party + ") | count=" + currentCount);

        } finally {
            lock.unlock();
        }
    }

    public void exit(Person p) {
        lock.lock();
        try {
            currentCount--;
            System.out.println(p.name + " EXITED (" + p.party + ") | count=" + currentCount);

            // If empty → allow switch
            if (currentCount == 0) {
                currentParty = null;
            }

            signalNext();

        } finally {
            lock.unlock();
        }
    }

    // ---------------- HELPER LOGIC ----------------

    private boolean canEnter(Person p) {
        // Capacity full
        if (currentCount == CAPACITY) return false;

        // If bathroom empty → decide based on fairness
        if (currentCount == 0) {
            return isMyTurn(p);
        }

        // If not empty → only same party allowed
        return currentParty == p.party;
    }

    private boolean isMyTurn(Person p) {
        if (democratsQueue.isEmpty()) return p.party == Party.REPUBLICAN;
        if (republicansQueue.isEmpty()) return p.party == Party.DEMOCRAT;

        // Fairness: whoever came first (queue head)
        Person d = democratsQueue.peek();
        Person r = republicansQueue.peek();

        return (p.party == Party.DEMOCRAT && d == p) ||
                (p.party == Party.REPUBLICAN && r == p);
    }

    private void signalNext() {
        if (currentCount == 0) {
            // bathroom empty → decide which party to wake
            if (!democratsQueue.isEmpty() && !republicansQueue.isEmpty()) {
                // wake both → whoever wins lock & satisfies condition enters
                democratsCond.signalAll();
                republicansCond.signalAll();
            } else if (!democratsQueue.isEmpty()) {
                democratsCond.signalAll();
            } else if (!republicansQueue.isEmpty()) {
                republicansCond.signalAll();
            }
        } else {
            // still occupied → only same party continues
            if (currentParty == Party.DEMOCRAT) {
                democratsCond.signalAll();
            } else {
                republicansCond.signalAll();
            }
        }
    }

    // ---------------- TEST ----------------

    public static void main(String[] args) {
        Bathroom bathroom = new Bathroom();

        List<Thread> threads = new ArrayList<>();

        threads.add(new Thread(new Person("A", Party.DEMOCRAT, bathroom)));
        threads.add(new Thread(new Person("B", Party.REPUBLICAN, bathroom)));
        threads.add(new Thread(new Person("C", Party.DEMOCRAT, bathroom)));
        threads.add(new Thread(new Person("D", Party.REPUBLICAN, bathroom)));
        threads.add(new Thread(new Person("E", Party.DEMOCRAT, bathroom)));
        threads.add(new Thread(new Person("F", Party.REPUBLICAN, bathroom)));

        for (Thread t : threads) {
            t.start();
        }
    }
}
