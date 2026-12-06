/**
 * Runs the cycles of one attraction on its own thread, so several attractions
 * can serve visitors at the same time.
 *
 * <p>The small pause between cycles is deliberate: it gives the thread pool a
 * chance to switch between tasks, which is what makes the interleaved output of
 * the concurrency demonstration visible.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public class AttractionLoop implements Runnable {

    /** The attraction this task runs. */
    private final Attraction attraction;

    /** How many cycles the task should run. */
    private final int cycles;

    /**
     * Creates a task for one attraction.
     *
     * @param attraction the attraction to run
     * @param cycles     how many cycles to run, at least 1
     * @throws IllegalArgumentException when the values are not usable
     */
    public AttractionLoop(Attraction attraction, int cycles) {
        if (attraction == null) {
            throw new IllegalArgumentException("a task needs an attraction to run");
        }
        if (cycles < 1) {
            throw new IllegalArgumentException("a task must run at least one cycle");
        }
        this.attraction = attraction;
        this.cycles = cycles;
    }

    /**
     * Runs the cycles of the attraction. If the thread is interrupted the task
     * stops politely: the interrupt flag is set again so the caller knows, and
     * the remaining cycles are not run.
     */
    @Override
    public void run() {
        System.out.println("Thread " + Thread.currentThread().getName()
                + " starts running " + attraction.getName() + " for " + cycles + " cycle(s).");
        for (int cycle = 1; cycle <= cycles; cycle++) {
            attraction.runCycle();
            try {
                Thread.sleep(30);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                System.out.println("Thread " + Thread.currentThread().getName()
                        + " was interrupted while running " + attraction.getName() + ".");
                return;
            }
        }
        System.out.println("Thread " + Thread.currentThread().getName()
                + " finished running " + attraction.getName() + ".");
    }
}
