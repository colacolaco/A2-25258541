import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The machinery every attraction shares: an identifier, a name, the waiting
 * line, the visit history, the operator, the number of visitors served per
 * cycle and the number of cycles run.
 *
 * <p>The class is abstract so a "generic attraction" cannot be created: every
 * object in the park is a ride or a show. Both kinds inherit the same waiting
 * line and history from here, and each supplies its own rule for whether a
 * cycle may run through {@link #isReadyToRun()}.</p>
 *
 * <p>The waiting line is a {@link LinkedList} used through the {@link Queue}
 * interface, so it is first in, first out and has no fixed size. The history is
 * an {@link ArrayList}, which grows freely, allows the same visitor more than
 * once (a visitor may be served on several cycles) and is cheap to walk through
 * for an ordered display.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public abstract class Attraction {

    /** The unique identifier of the attraction. */
    private final String id;

    /** The name of the attraction. */
    private final String name;

    /** How many visitors this attraction serves in one cycle. */
    private final int seatsPerCycle;

    /** The visitors waiting for this attraction, first in first out. */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** The visitors this attraction has served, in the order they were served. */
    private final List<Visitor> served = new ArrayList<>();

    /** The staff member running this attraction, or null when there is none. */
    private Staff operator;

    /** How many cycles this attraction has run during the day. */
    private int cyclesRun;

    /** The park-wide tally updated by every cycle, or null when none is shared. */
    private VisitorTally tally;

    /**
     * Creates an attraction and validates its details.
     *
     * @param id            the identifier, numbers only
     * @param name          the name of the attraction
     * @param seatsPerCycle the number of visitors served in one cycle, at least 1
     * @throws IllegalArgumentException when any value is not usable
     */
    protected Attraction(String id, String name, int seatsPerCycle) {
        if (!Person.isDigits(id)) {
            throw new IllegalArgumentException("an attraction ID must contain numbers only, but was \"" + id + "\"");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("an attraction must have a name");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("a name cannot contain a comma, because the backup file is comma separated");
        }
        if (seatsPerCycle < 1) {
            throw new IllegalArgumentException("an attraction must serve at least one visitor per cycle");
        }
        this.id = id;
        this.name = name.trim();
        this.seatsPerCycle = seatsPerCycle;
    }

    /**
     * Returns the identifier of this attraction.
     *
     * @return the identifier, numbers only
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the name of this attraction.
     *
     * @return the name of the attraction
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the kind of attraction, used in messages and in the backup file.
     *
     * @return "Ride" or "Show"
     */
    public abstract String getKind();

    /**
     * Returns how many visitors this attraction serves in one cycle.
     *
     * @return the number of seats per cycle
     */
    public int getSeatsPerCycle() {
        return seatsPerCycle;
    }

    /**
     * Returns how many cycles this attraction has run.
     *
     * @return the number of completed cycles
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Returns the staff member operating this attraction.
     *
     * @return the operator, or null when no one is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor who wants to ride or watch
     */
    public void addToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("A missing visitor cannot join the line for " + name + ".");
            return;
        }
        waitingLine.add(visitor);
        System.out.println(visitor.getName() + " joins the line for " + name
                + " (" + waitingLine.size() + " waiting).");
    }

    /**
     * Removes and returns the visitor at the front of the line, which is the one
     * who should be served next.
     *
     * @return the next visitor, or null when no one is waiting
     */
    public Visitor serveNext() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("No visitor is waiting for " + name + ".");
        } else {
            System.out.println(next.getName() + " is the next visitor to be served by " + name + ".");
        }
        return next;
    }

    /**
     * Prints every waiting visitor in the order they joined.
     */
    public void displayLine() {
        System.out.println("Waiting line for " + getKind() + " " + name
                + " (" + waitingLine.size() + " waiting):");
        if (waitingLine.isEmpty()) {
            System.out.println("    (no one is waiting)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("    " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * Records a visitor in the visit history.
     *
     * @param visitor the visitor who has been served
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            System.out.println("A missing visitor cannot be recorded by " + name + ".");
            return;
        }
        served.add(visitor);
        System.out.println(visitor.getName() + " is recorded in the visit history of " + name
                + " (" + served.size() + " seat(s) served).");
    }

    /**
     * Reports whether a visitor already appears in the visit history. The
     * comparison uses {@link Visitor#equals(Object)}, so a different object for
     * the same person is recognised.
     *
     * @param visitor the visitor to look for
     * @return true when the history holds that visitor
     */
    public boolean historyContains(Visitor visitor) {
        return served.contains(visitor);
    }

    /**
     * Returns how many seats this attraction has served. The same visitor
     * served twice counts twice here.
     *
     * @return the size of the visit history
     */
    public int getServedCount() {
        return served.size();
    }

    /**
     * Returns how many visitors are currently waiting.
     *
     * @return the size of the waiting line
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Returns a copy of the waiting line, so a caller can read it without
     * changing it.
     *
     * @return the waiting visitors in line order
     */
    public List<Visitor> getWaitingLine() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * Returns a copy of the visit history.
     *
     * @return the served visitors in the order they were served
     */
    public List<Visitor> getServedHistory() {
        return new ArrayList<>(served);
    }

    /**
     * Prints the visit history in the order the visitors were served.
     */
    public void displayHistory() {
        System.out.println("Visit history for " + getKind() + " " + name
                + " (" + served.size() + " seat(s) served):");
        if (served.isEmpty()) {
            System.out.println("    (no visits recorded)");
            return;
        }
        for (Visitor visitor : served) {
            System.out.println("    " + visitor);
        }
    }

    /**
     * Prints the visit history ordered by age. A copy is sorted so the recorded
     * order is not changed. The order comes from {@link Visitor#compareTo}.
     */
    public void displayHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(served);
        Collections.sort(ordered);
        System.out.println("Visit history for " + name + " ordered by age:");
        for (Visitor visitor : ordered) {
            System.out.println("    " + visitor);
        }
    }

    /**
     * Prints the visit history ordered by name, then height. A copy is sorted
     * with a separate comparator, so this order is independent of age.
     */
    public void displayHistoryByName() {
        List<Visitor> ordered = new ArrayList<>(served);
        Collections.sort(ordered, new VisitorNameComparator());
        System.out.println("Visit history for " + name + " ordered by name, then height:");
        for (Visitor visitor : ordered) {
            System.out.println("    " + visitor);
        }
    }

    /**
     * Assigns the staff member who runs this attraction.
     *
     * @param staff the operator to assign
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("No staff member was given, so " + name + " keeps its operator.");
            return;
        }
        operator = staff;
        System.out.println(staff.getName() + " (ID " + staff.getId() + ") is now the operator of " + name + ".");
    }

    /**
     * Removes the operator, after which the attraction cannot serve a cycle.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println(name + " has no operator to remove.");
            return;
        }
        System.out.println(operator.getName() + " is no longer the operator of " + name + ".");
        operator = null;
    }

    /**
     * Shares a park-wide tally with this attraction, so every cycle is added to
     * one total for the whole park.
     *
     * @param tally the shared tally, or null to stop updating one
     */
    public void shareTally(VisitorTally tally) {
        this.tally = tally;
    }

    /**
     * Runs one cycle of this attraction. The shared steps live here: check that
     * an operator is assigned, ask the subclass whether it may run, take the
     * front visitors from the line, record them in the history, count the cycle
     * and update the shared tally.
     */
    public final void runCycle() {
        if (operator == null) {
            System.out.println(getKind() + " " + name + " cannot run: no operator is assigned.");
            return;
        }
        if (!isReadyToRun()) {
            return;
        }
        int taken = Math.min(seatsPerCycle, waitingLine.size());
        System.out.println(getKind() + " " + name + " starts cycle " + (cyclesRun + 1)
                + " (" + taken + " visitor(s) come forward).");
        for (int index = 0; index < taken; index++) {
            Visitor visitor = waitingLine.poll();
            served.add(visitor);
            System.out.println("    " + visitor.getName() + " (ID " + visitor.getId()
                    + ") is served by " + name + ".");
        }
        cyclesRun++;
        System.out.println(getKind() + " " + name + " finished cycle " + cyclesRun
                + " serving " + taken + " visitor(s).");
        if (tally != null) {
            tally.addServed(taken);
        }
    }

    /**
     * Reports whether this kind of attraction may run a cycle right now. Each
     * subclass supplies its own rule and prints the reason when it refuses.
     *
     * @return true when the cycle may go ahead
     */
    protected abstract boolean isReadyToRun();

    /**
     * Returns the details of the attraction in a readable form.
     *
     * @return the shared details of the attraction
     */
    @Override
    public String toString() {
        String operatorText = operator == null
                ? "none"
                : operator.getName() + " (ID " + operator.getId() + ")";
        return "[" + getKind() + "] " + name + " (ID " + id + ")"
                + "\n    Seats per cycle: " + seatsPerCycle + ", cycles run: " + cyclesRun
                + ", operator: " + operatorText
                + "\n    Waiting: " + waitingLine.size() + ", served: " + served.size();
    }

    /**
     * Restores the number of cycles from a backup. Used by
     * {@link ParkStorage} while loading.
     *
     * @param cycles the number of cycles that had already run
     */
    void restoreCyclesRun(int cycles) {
        if (cycles >= 0) {
            cyclesRun = cycles;
        }
    }

    /**
     * Restores the operator from a backup without printing a message.
     *
     * @param staff the operator read from the file
     */
    void restoreOperator(Staff staff) {
        operator = staff;
    }

    /**
     * Restores a waiting visitor from a backup without printing a message.
     *
     * @param visitor the visitor read from the file
     */
    void restoreWaitingVisitor(Visitor visitor) {
        waitingLine.add(visitor);
    }

    /**
     * Restores a served visitor from a backup without printing a message.
     *
     * @param visitor the visitor read from the file
     */
    void restoreServedVisitor(Visitor visitor) {
        served.add(visitor);
    }
}
