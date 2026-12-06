/**
 * The contract shared by everything in the park that staff must inspect for
 * safety: a ride and a toilet have nothing else in common, so an interface
 * rather than a superclass is what links them.
 *
 * <p>It contains only what an inspection needs: an identity so the staff member
 * can report what was inspected, the open state (closed while the inspection is
 * underway), recording the outcome, and reporting the last outcome. Anything
 * about waiting lines, visitors or cycles belongs to an attraction, not here,
 * because a toilet could never honour it.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Returns the identifier of the inspectable object.
     *
     * @return the identifier, numbers only
     */
    String getId();

    /**
     * Returns the name of the inspectable object, used in messages.
     *
     * @return the name, for example "Thunder Coaster"
     */
    String getName();

    /**
     * Reports whether the object is currently open and usable.
     *
     * @return true when the object may be used
     */
    boolean isOpen();

    /**
     * Closes the object because an inspection has started, so it cannot be used
     * until the inspection has finished.
     */
    void beginInspection();

    /**
     * Records the outcome of the inspection and opens the object again.
     *
     * @param outcome the result of the inspection, for example "brakes passed"
     */
    void completeInspection(String outcome);

    /**
     * Returns the outcome of the most recent inspection.
     *
     * @return the last outcome, or a message saying nothing has been inspected
     */
    String getLastInspection();
}
