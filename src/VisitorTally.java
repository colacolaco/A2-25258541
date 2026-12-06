/**
 * The number of visitors served in the whole park, shared by every attraction.
 *
 * <p>Several threads add to this total at the same time, so the methods are
 * {@code synchronized}: only one thread can be inside either method at a
 * moment, which means the read-modify-write of the counter cannot be lost.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public class VisitorTally {

    /** The number of visitors served by the whole park. */
    private int totalServed;

    /**
     * Adds the visitors served by one cycle to the park total.
     *
     * @param visitors the number of visitors served, ignored when not positive
     */
    public synchronized void addServed(int visitors) {
        if (visitors > 0) {
            totalServed = totalServed + visitors;
        }
    }

    /**
     * Returns the visitors served by the whole park so far.
     *
     * @return the park total
     */
    public synchronized int getTotalServed() {
        return totalServed;
    }
}
