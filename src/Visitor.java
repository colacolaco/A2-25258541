/**
 * A visitor of the park: the shared person details plus a ticket type and a
 * height, which the park needs to know when it decides who can ride.
 *
 * <p>A visitor is ordered by age because {@link #compareTo(Visitor)} is
 * implemented here, so {@code Collections.sort(visitors)} orders visitors
 * directly. Two visitors are the same person when their identifiers are equal:
 * that is what stops the park from counting one visitor twice, and it is what
 * {@link #equals(Object)} and {@link #hashCode()} express.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** The ticket the visitor holds, for example "Day Pass". */
    private final String ticketType;

    /** The height of the visitor in centimetres. */
    private final int heightCm;

    /**
     * Creates a visitor with every detail.
     *
     * @param id         the identifier, numbers only
     * @param name       the full name of the visitor
     * @param age        the age in years
     * @param ticketType the ticket the visitor holds
     * @param heightCm   the height in centimetres, between 0 and 250
     * @throws IllegalArgumentException when any value is not usable
     */
    public Visitor(String id, String name, int age, String ticketType, int heightCm) {
        super(id, name, age);
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("a visitor must have a ticket type");
        }
        if (heightCm < 0 || heightCm > 250) {
            throw new IllegalArgumentException("a height must be between 0 and 250 cm, but was " + heightCm);
        }
        this.ticketType = ticketType.trim();
        this.heightCm = heightCm;
    }

    /**
     * Creates a visitor with a day pass and an average child height, which is
     * the common case: the caller does not have to supply both extra details.
     *
     * @param id   the identifier, numbers only
     * @param name the full name of the visitor
     * @param age  the age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Day Pass", 120);
    }

    /**
     * Returns the ticket this visitor holds.
     *
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Returns the height of this visitor.
     *
     * @return the height in centimetres
     */
    public int getHeightCm() {
        return heightCm;
    }

    /**
     * Compares two visitors so that the younger visitor comes first. Visitors
     * of the same age are ordered by identifier, which keeps the order stable
     * and gives a total order.
     *
     * @param other the visitor to compare with
     * @return a negative number, zero or a positive number
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return getId().compareTo(other.getId());
    }

    /**
     * Two visitors are the same person when they have the same identifier. A
     * collection such as a {@code HashSet} uses this to refuse a duplicate.
     *
     * @param other the object to compare with
     * @return true when both objects are visitors with the same ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        return getId().equals(((Visitor) other).getId());
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return a hash code based on the identifier
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /**
     * Returns the full details of the visitor.
     *
     * @return the shared details followed by the ticket and the height
     */
    @Override
    public String toString() {
        return "Visitor " + super.toString() + ", ticket: " + ticketType + ", height: " + heightCm + " cm";
    }
}
