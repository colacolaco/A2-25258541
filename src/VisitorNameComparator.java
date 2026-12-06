import java.util.Comparator;

/**
 * Orders visitors by name, and only when two names are the same by height and
 * then identifier. Age is deliberately never used, so this is an ordering
 * completely independent of the natural ordering by age.
 *
 * <p>A separate Comparator class rather than a change to {@link Visitor}: a
 * class can only have one natural order, but it may be sorted by as many
 * comparators as the program needs.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, then height, then identifier.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return a negative number, zero or a positive number
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        int byHeight = Integer.compare(first.getHeightCm(), second.getHeightCm());
        if (byHeight != 0) {
            return byHeight;
        }
        return first.getId().compareTo(second.getId());
    }
}
