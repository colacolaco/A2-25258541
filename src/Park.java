import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The park itself: a collection of attractions that can be found by identifier.
 *
 * <p>The attractions are held in a {@link LinkedHashMap} keyed by identifier.
 * It is a {@link java.util.HashMap}, so finding an attraction by identifier is
 * one hash lookup instead of a walk through a list, and it also keeps the order
 * in which the attractions were registered, which makes the demonstration
 * output repeatable. The park can also report the seats of every attraction and
 * count the visitors who came to the park, using a {@link HashSet} so a visitor
 * who rides three attractions is still counted once.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public class Park {

    /** The name of the park. */
    private final String name;

    /** The attractions of the park, keyed by identifier. */
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();

    /**
     * Creates a park.
     *
     * @param name the name of the park
     * @throws IllegalArgumentException when the name is blank or contains a comma
     */
    public Park(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("a park must have a name");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("a name cannot contain a comma, because the backup file is comma separated");
        }
        this.name = name.trim();
    }

    /**
     * Returns the name of the park.
     *
     * @return the name of the park
     */
    public String getName() {
        return name;
    }

    /**
     * Adds an attraction to the park. An identifier that is already in the park
     * is refused, so two attractions can never answer to the same identifier.
     *
     * @param attraction the attraction to add
     */
    public void register(Attraction attraction) {
        if (attraction == null) {
            System.out.println("A missing attraction cannot be registered.");
            return;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("Attraction ID " + attraction.getId()
                    + " is already used in " + name + ", so it was not registered again.");
            return;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println(attraction.getKind() + " " + attraction.getName()
                + " (ID " + attraction.getId() + ") is now part of " + name + ".");
    }

    /**
     * Finds an attraction by identifier. One lookup is enough because the
     * attractions are stored in a hash based map.
     *
     * @param id the identifier to look for
     * @return the attraction, or null when the park has no attraction with that ID
     */
    public Attraction find(String id) {
        Attraction attraction = attractions.get(id);
        if (attraction == null) {
            System.out.println("There is no attraction with ID " + id + " in " + name + ".");
        }
        return attraction;
    }

    /**
     * Returns a copy of the attractions, in no particular order.
     *
     * @return the attractions of the park
     */
    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Returns how many attractions the park has.
     *
     * @return the number of attractions
     */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Prints how many visitors each attraction serves in one cycle.
     */
    public void reportSeats() {
        System.out.println("Seats per cycle in " + name + ":");
        if (attractions.isEmpty()) {
            System.out.println("    (the park has no attractions)");
            return;
        }
        for (Attraction attraction : attractions.values()) {
            System.out.println("    " + attraction.getKind() + " " + attraction.getName()
                    + " (ID " + attraction.getId() + "): " + attraction.getSeatsPerCycle()
                    + " seat(s) per cycle");
        }
    }

    /**
     * Returns every visitor who appears in the history of any attraction. A
     * visitor who visited several attractions appears once, because the set
     * compares visitors by identifier.
     *
     * @return the distinct visitors of the park
     */
    public Set<Visitor> getDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getServedHistory());
        }
        return distinct;
    }

    /**
     * Returns how many different visitors the park has served.
     *
     * @return the number of distinct visitors
     */
    public int getDistinctVisitorCount() {
        return getDistinctVisitors().size();
    }

    /**
     * Returns how many seats all attractions together have served.
     *
     * @return the total number of visits
     */
    public int getTotalServed() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total = total + attraction.getServedCount();
        }
        return total;
    }

    /**
     * Returns a readable summary of the park.
     *
     * @return the name, attraction count and total visits
     */
    @Override
    public String toString() {
        return "Park " + name + " with " + attractions.size() + " attraction(s) and "
                + getTotalServed() + " visit(s) recorded";
    }
}
