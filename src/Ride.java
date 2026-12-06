/**
 * A ride, for example a roller coaster. A ride implements {@link Inspectable}
 * because it must be inspected for technical reasons, and it only runs a cycle
 * when someone is waiting and it is open.
 *
 * @author 25258541
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    /** True while the ride is open for visitors. */
    private boolean open = true;

    /** The outcome of the most recent inspection. */
    private String lastInspection = "not inspected yet";

    /**
     * Creates a ride.
     *
     * @param id            the identifier, numbers only
     * @param name          the name of the ride
     * @param seatsPerCycle how many visitors ride in one cycle
     */
    public Ride(String id, String name, int seatsPerCycle) {
        super(id, name, seatsPerCycle);
    }

    /**
     * Returns the kind of attraction.
     *
     * @return "Ride"
     */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * A ride only runs when it is open and at least one visitor is waiting.
     * Otherwise the reason is printed and nothing is served.
     *
     * @return true when the ride may run a cycle
     */
    @Override
    protected boolean isReadyToRun() {
        if (!open) {
            System.out.println(getKind() + " " + getName()
                    + " cannot run: it is closed for inspection.");
            return false;
        }
        if (getWaitingCount() == 0) {
            System.out.println(getKind() + " " + getName()
                    + " cannot run: no one is waiting.");
            return false;
        }
        return true;
    }

    /**
     * Reports whether the ride is open.
     *
     * @return true when the ride may be used
     */
    @Override
    public boolean isOpen() {
        return open;
    }

    /**
     * Closes the ride because an inspection starts.
     */
    @Override
    public void beginInspection() {
        open = false;
        System.out.println(getName() + " is CLOSED for a safety inspection.");
    }

    /**
     * Records the outcome and opens the ride again.
     *
     * @param outcome the result of the inspection
     */
    @Override
    public void completeInspection(String outcome) {
        if (outcome == null || outcome.trim().isEmpty()) {
            outcome = "outcome not recorded";
        }
        lastInspection = outcome.trim();
        open = true;
        System.out.println(getName() + " inspection recorded: " + lastInspection
                + ". The ride is open again.");
    }

    /**
     * Returns the outcome of the most recent inspection.
     *
     * @return the last inspection outcome
     */
    @Override
    public String getLastInspection() {
        return lastInspection;
    }

    /**
     * Closes the ride again after a restore, without printing a message, so a
     * ride that was closed when it was saved is not silently opened.
     */
    void restoreClosed() {
        open = false;
    }

    /**
     * Returns the details of the ride, including its inspection state.
     *
     * @return the shared details followed by the ride status
     */
    @Override
    public String toString() {
        return super.toString() + "\n    Status: " + (open ? "open" : "CLOSED for inspection")
                + ", last inspection: " + lastInspection;
    }
}
