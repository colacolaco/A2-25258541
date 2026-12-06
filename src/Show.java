/**
 * A show, for example a live performance. A show is not inspected (it is only
 * performers on a stage), and it runs whether or not anyone is waiting: an empty
 * performance still counts as a cycle.
 *
 * @author 25258541
 * @version 1.0
 */
public class Show extends Attraction {

    /** How many performers appear in one performance. */
    private final int performers;

    /**
     * Creates a show.
     *
     * @param id            the identifier, numbers only
     * @param name          the name of the show
     * @param seatsPerCycle how many visitors are admitted to one performance
     * @param performers    how many performers take part, at least 1
     */
    public Show(String id, String name, int seatsPerCycle, int performers) {
        super(id, name, seatsPerCycle);
        if (performers < 1) {
            throw new IllegalArgumentException("a show must have at least one performer");
        }
        this.performers = performers;
    }

    /**
     * Returns the kind of attraction.
     *
     * @return "Show"
     */
    @Override
    public String getKind() {
        return "Show";
    }

    /**
     * Returns how many performers appear in one performance.
     *
     * @return the number of performers
     */
    public int getPerformers() {
        return performers;
    }

    /**
     * A show runs a cycle whenever it has an operator, even to an empty house.
     * The operator is checked by {@link Attraction#runCycle()}, so there is no
     * further condition here.
     *
     * @return true always
     */
    @Override
    protected boolean isReadyToRun() {
        return true;
    }

    /**
     * Returns the details of the show.
     *
     * @return the shared details followed by the number of performers
     */
    @Override
    public String toString() {
        return super.toString() + "\n    Performers: " + performers;
    }
}
