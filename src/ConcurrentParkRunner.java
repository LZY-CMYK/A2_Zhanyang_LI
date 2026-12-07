import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs several attractions at the same time using a pool of worker threads,
 * then waits for every attraction to finish before reporting the park-wide
 * total. The shared total is held in an AtomicInteger so concurrent updates
 * cannot lose a count.
 */
public class ConcurrentParkRunner {

    /** Park-wide count of visitors served across all attractions. */
    private final AtomicInteger parkTotal = new AtomicInteger(0);

    /**
     * Runs the given attractions concurrently for the requested number of
     * cycles each, and waits until all tasks finish.
     *
     * @param attractions         attractions to run
     * @param cyclesPerAttraction  cycles each attraction should run
     * @return total visitors served across the whole park
     */
    public int runConcurrently(List<Attraction> attractions, int cyclesPerAttraction) {
        parkTotal.set(0);

        int threadCount = Math.max(1, attractions.size());
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        for (Attraction attraction : attractions) {
            // Each attraction runs as its own task on a worker thread.
            pool.execute(new Runnable() {
                @Override
                public void run() {
                    int servedBefore = attraction.seatsServed();
                    for (int cycle = 0; cycle < cyclesPerAttraction; cycle++) {
                        attraction.runCycle();
                    }
                    int servedThisTask = attraction.seatsServed() - servedBefore;
                    // Atomic update prevents two threads from losing a shared count.
                    parkTotal.addAndGet(servedThisTask);
                }
            });
        }

        pool.shutdown();
        try {
            // Wait until every attraction task has finished before the total is read.
            pool.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  WARNING: Concurrent run was interrupted: " + e.getMessage());
        }

        return parkTotal.get();
    }
}
