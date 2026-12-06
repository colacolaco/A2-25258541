/**
 * A toilet block: a park facility, not an attraction, that staff must still
 * inspect. It shares no ancestor with a ride, so it only honours the
 * {@link Inspectable} contract.
 *
 * @author 25258541
 * @version 1.0
 */
public class Toilet implements Inspectable {

    /** The identifier of the facility. */
    private final String id;

    /** The name of the facility. */
    private final String name;

    /** True while the facility is open for visitors. */
    private boolean open = true;

    /** The outcome of the most recent inspection. */
    private String lastInspection = "not inspected yet";

    /**
     * Creates a toilet block.
     *
     * @param id   the identifier, numbers only
     * @param name the name of the facility
     * @throws IllegalArgumentException when the details are not usable
     */
    public Toilet(String id, String name) {
        if (!Person.isDigits(id)) {
            throw new IllegalArgumentException("a facility ID must contain numbers only, but was \"" + id + "\"");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("a facility must have a name");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("a name cannot contain a comma, because the backup file is comma separated");
        }
        this.id = id;
        this.name = name.trim();
    }

    /**
     * Returns the identifier of the facility.
     *
     * @return the identifier, numbers only
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the name of the facility.
     *
     * @return the name
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Reports whether the facility is open.
     *
     * @return true when visitors may use it
     */
    @Override
    public boolean isOpen() {
        return open;
    }

    /**
     * Closes the facility because cleaning or an inspection starts.
     */
    @Override
    public void beginInspection() {
        open = false;
        System.out.println(name + " is CLOSED while it is inspected.");
    }

    /**
     * Records the outcome and opens the facility again.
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
        System.out.println(name + " inspection recorded: " + lastInspection + ". It is open again.");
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
     * Returns the details of the facility.
     *
     * @return the name, identifier, state and last inspection
     */
    @Override
    public String toString() {
        return "[Facility] " + name + " (ID " + id + "), "
                + (open ? "open" : "CLOSED") + ", last inspection: " + lastInspection;
    }
}
