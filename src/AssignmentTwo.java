import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PROG2004 Assessment 2 - Theme Park (student 25258541).
 *
 * <p>The program demonstrates the eight parts of the brief. {@link #main}
 * contains one commented section for each part, so every requirement can be
 * seen running on its own, and the sections use separate objects so one
 * demonstration cannot change what another one shows.</p>
 *
 * <p>Every class of the project only uses the material of the unit: inheritance,
 * abstract classes, interfaces, polymorphism, {@code Queue}, {@code List},
 * {@code Map} and {@code Set}, {@code Comparable} and {@code Comparator},
 * exceptions, file input and output, and threads with an executor service.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public class AssignmentTwo {

    /** The name of the backup file and of the damaged file used in part 7. */
    private static final String BACKUP_FILE = "park-backup.txt";
    private static final String DAMAGED_FILE = "park-backup-damaged.txt";

    /** The program is never created, so there is nothing to construct. */
    private AssignmentTwo() {
    }

    /**
     * Runs the whole demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("  PROG2004 Assessment 2 - Theme Park");
        System.out.println("  Student 25258541");
        System.out.println("==========================================================");

        // Part 1: the people of the park, built on an abstract class.
        demoPeople();

        // Part 2: attractions, inheritance, an abstract class and an interface.
        demoAttractions();

        // Part 3: the waiting line, a Queue that is first in, first out.
        demoWaitingLine();

        // Part 4: the visit history, a List with two different orders.
        demoHistory();

        // Part 5: running one cycle, a template method with two rules.
        demoOperating();

        // Part 6: the park, a Map of attractions and a Set of visitors.
        demoParkLookup();

        // Part 7: backup and restore through a text file.
        demoBackup();

        // Part 8: several attractions running at the same time.
        demoConcurrency();

        System.out.println();
        System.out.println("End of the demonstration.");
    }

    /**
     * Part 1: staff and visitors share the person details, extra details differ,
     * visitors sort by age, and an impossible person is refused.
     */
    private static void demoPeople() {
        heading("PART 1 - People: staff and visitors");

        Staff rideOperator = new Staff("5001", "Ana Ruiz", 34, "Ride Operator");
        Staff inspector = new Staff("5002", "Ben Carter", 41, "Safety Inspector");
        Visitor youngVisitor = new Visitor("7001", "Mia Chen", 8, "Child Pass", 118);
        Visitor teenager = new Visitor("7002", "Liam Patel", 15, "Teen Pass", 165);
        Visitor adult = new Visitor("7003", "Noah Kim", 31);
        Visitor senior = new Visitor("7004", "Elena Rossi", 66, "Senior Pass", 160);
        Visitor secondAdult = new Visitor("7005", "Amelia Ward", 31, "Day Pass", 172);

        System.out.println("The shared details come from Person, the extra ones from each subclass:");
        System.out.println("    " + rideOperator);
        System.out.println("    " + inspector);
        System.out.println("    " + youngVisitor);

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(youngVisitor);
        visitors.add(teenager);
        visitors.add(adult);
        visitors.add(senior);
        visitors.add(secondAdult);

        System.out.println("Visitors in the order they arrived:");
        for (Visitor visitor : visitors) {
            System.out.println("    " + visitor);
        }

        Collections.sort(visitors);
        System.out.println("Visitors sorted by age, then by ID, using Visitor.compareTo:");
        for (Visitor visitor : visitors) {
            System.out.println("    " + visitor);
        }

        System.out.println("A person cannot be changed after creation: every field is final and there is no setter.");
        try {
            new Visitor("70O1", "Wrong ID", 20);
        } catch (IllegalArgumentException exception) {
            System.out.println("A visitor with letters in the ID was rejected: " + exception.getMessage());
        }
        try {
            new Staff("5003", "Too Old", 200, "Cleaner");
        } catch (IllegalArgumentException exception) {
            System.out.println("A member of staff with an impossible age was rejected: " + exception.getMessage());
        }
    }

    /**
     * Part 2: a ride and a show extend the abstract attraction, a toilet does
     * not, and one inspection method works for both because of the interface.
     */
    private static void demoAttractions() {
        heading("PART 2 - Attractions: an abstract base class and an interface");

        Staff operator = new Staff("5001", "Ana Ruiz", 34, "Ride Operator");
        Staff inspector = new Staff("5002", "Ben Carter", 41, "Safety Inspector");

        Ride coaster = new Ride("1001", "Thunder Coaster", 2);
        Show dolphinShow = new Show("2001", "Dolphin Show", 3, 4);
        Toilet toilets = new Toilet("3001", "Main Gate Toilets");

        System.out.println("A ride, a show and a facility:");
        System.out.println(coaster);
        System.out.println(dolphinShow);
        System.out.println(toilets);

        System.out.println("The wait line, the history and the operator all come from the abstract class:");
        coaster.assignOperator(operator);
        coaster.addToLine(new Visitor("7101", "Ivy Park", 12, "Child Pass", 140));
        coaster.addToLine(new Visitor("7102", "Owen Hall", 25));
        coaster.runCycle();

        dolphinShow.assignOperator(operator);
        dolphinShow.addToLine(new Visitor("7103", "Zoe Adams", 9, "Child Pass", 125));
        dolphinShow.runCycle();

        System.out.println("A ride and a toilet have no common ancestor, so an interface is what links them:");
        Inspectable[] toInspect = {coaster, toilets};
        String[] outcomes = {"brakes and restraints passed", "cleaning and plumbing passed"};
        for (int index = 0; index < toInspect.length; index++) {
            inspector.performInspection(toInspect[index], outcomes[index]);
        }
        System.out.println("One performInspection call served a ride and a toilet: that is polymorphism through an interface.");
    }

    /**
     * Part 3: the waiting line is a queue, so it is first in, first out, and it
     * has no fixed size.
     */
    private static void demoWaitingLine() {
        heading("PART 3 - The waiting line: a Queue, first in first out");

        Ride wheel = new Ride("1002", "Ferris Wheel", 2);
        wheel.addToLine(new Visitor("7201", "Grace Lin", 22));
        wheel.addToLine(new Visitor("7202", "Hugo Meyer", 35));
        wheel.addToLine(new Visitor("7203", "Iris Novak", 28));
        wheel.addToLine(new Visitor("7204", "Jack Stone", 19));

        wheel.displayLine();
        System.out.println("The visitor at the front is served first:");
        wheel.serveNext();
        wheel.serveNext();
        wheel.displayLine();

        System.out.println("A visitor joins the back of the line; the line has no maximum size:");
        wheel.addToLine(new Visitor("7205", "Kara Ito", 41));
        wheel.displayLine();

        System.out.println("Everyone can be served until the line is empty:");
        while (wheel.getWaitingCount() > 0) {
            wheel.serveNext();
        }
        wheel.displayLine();
    }

    /**
     * Part 4: the visit history is a list of seats, so one visitor can appear
     * twice, and the same history can be shown by age or by name.
     */
    private static void demoHistory() {
        heading("PART 4 - History: a List, and two different orders");

        Show show = new Show("2002", "Stunt Show", 4, 3);
        Visitor zoe = new Visitor("7010", "Zoe Adams", 9, "Child Pass", 125);
        Visitor adam = new Visitor("7011", "Adam Brown", 40);
        Visitor mia = new Visitor("7012", "Mia Chen", 25, "Day Pass", 168);

        show.recordVisit(zoe);
        show.recordVisit(adam);
        show.recordVisit(mia);
        show.recordVisit(zoe);
        show.displayHistory();
        System.out.println("Zoe was served twice, so she is in the history twice: the history lists seats, not people.");
        System.out.println("Seats served so far: " + show.getServedCount());

        Visitor samePerson = new Visitor("7010", "A different object for Zoe", 60);
        System.out.println("historyContains(a different object with Zoe's ID): " + show.historyContains(samePerson));
        System.out.println("historyContains(a visitor who never came): "
                + show.historyContains(new Visitor("7099", "Nobody Here", 30)));

        show.displayHistoryByAge();
        show.displayHistoryByName();
        System.out.println("The age order comes from Visitor.compareTo; the name order comes from VisitorNameComparator.");
    }

    /**
     * Part 5: one template method runs the cycle, and each kind of attraction
     * supplies only its own rule for when it may run.
     */
    private static void demoOperating() {
        heading("PART 5 - Running a cycle: one template method, two rules");

        Staff operator = new Staff("5001", "Ana Ruiz", 34, "Ride Operator");
        Ride coaster = new Ride("1001", "Thunder Coaster", 2);
        Show show = new Show("2001", "Dolphin Show", 3, 4);

        System.out.println("A ride with no operator cannot run, so the shared part of the method refuses first:");
        coaster.runCycle();

        coaster.assignOperator(operator);
        System.out.println("With an operator but an empty line the ride still refuses:");
        coaster.runCycle();

        coaster.addToLine(new Visitor("7301", "Leo Tan", 17, "Teen Pass", 170));
        coaster.addToLine(new Visitor("7302", "Maya Roy", 29));
        coaster.addToLine(new Visitor("7303", "Nina Bell", 33));
        coaster.runCycle();
        coaster.runCycle();
        coaster.runCycle();
        System.out.println("The ride served " + coaster.getServedCount() + " visitor(s) in "
                + coaster.getCyclesRun() + " cycle(s), two seats per cycle.");

        System.out.println("A closed ride cannot run either; the inspection reopens it:");
        coaster.beginInspection();
        coaster.runCycle();
        coaster.completeInspection("brakes and restraints passed");
        coaster.runCycle();

        System.out.println("A show runs even to an empty house, and an empty performance is still a cycle:");
        show.assignOperator(operator);
        show.runCycle();
        show.addToLine(new Visitor("7304", "Omar Diaz", 24));
        show.addToLine(new Visitor("7305", "Pia Lund", 30));
        show.addToLine(new Visitor("7306", "Quinn Fox", 27));
        show.addToLine(new Visitor("7307", "Rosa Mao", 21));
        show.runCycle();
        System.out.println("The show ran " + show.getCyclesRun() + " cycle(s) and admitted "
                + show.getServedCount() + " visitor(s).");
        System.out.println("Both kinds share the line, the history and the counters; only isReadyToRun() differs.");
    }

    /**
     * Part 6: the park finds an attraction by identifier in one lookup, reports
     * the seats of every attraction and counts the visitors of the whole park
     * once each.
     */
    private static void demoParkLookup() {
        heading("PART 6 - The park: a Map of attractions and a Set of visitors");

        Park park = new Park("Sunny Harbour Park");
        Staff ana = new Staff("5001", "Ana Ruiz", 34, "Ride Operator");
        Staff ben = new Staff("5010", "Ben Carter", 41, "Show Manager");

        Ride coaster = new Ride("1001", "Thunder Coaster", 2);
        Ride wheel = new Ride("1002", "Ferris Wheel", 4);
        Show dolphins = new Show("2001", "Dolphin Show", 3, 4);
        coaster.assignOperator(ana);
        wheel.assignOperator(ana);
        dolphins.assignOperator(ben);

        park.register(coaster);
        park.register(wheel);
        park.register(dolphins);
        park.register(new Ride("1001", "A second coaster with the same ID", 2));

        System.out.println("One lookup finds an attraction by ID: "
                + park.find("1002").getName() + ".");
        park.find("9999");

        System.out.println("The park reports the seats of every attraction:");
        park.reportSeats();

        Visitor mia = new Visitor("7401", "Mia Chen", 12, "Child Pass", 140);
        Visitor noah = new Visitor("7402", "Noah Kim", 31);
        Visitor elena = new Visitor("7403", "Elena Rossi", 66, "Senior Pass", 160);
        for (Visitor visitor : new Visitor[] {mia, noah}) {
            coaster.addToLine(visitor);
        }
        coaster.runCycle();
        for (Visitor visitor : new Visitor[] {mia, elena}) {
            dolphins.addToLine(visitor);
        }
        dolphins.runCycle();
        wheel.addToLine(elena);
        wheel.runCycle();

        System.out.println("Distinct visitors in the whole park: " + park.getDistinctVisitors());
        System.out.println("Distinct visitor count: " + park.getDistinctVisitorCount()
                + ", although " + park.getTotalServed() + " seats were served, because Mia visited two attractions.");
    }

    /**
     * Part 7: the park is saved to a text file and read back, a missing file is
     * reported, and a damaged file loses only its damaged lines.
     */
    private static void demoBackup() {
        heading("PART 7 - Backup and restore through a text file");

        Park park = new Park("Sunny Harbour Park");
        Staff ana = new Staff("5001", "Ana Ruiz", 34, "Ride Operator");
        Staff ben = new Staff("5010", "Ben Carter", 41, "Show Manager");

        Ride coaster = new Ride("1001", "Thunder Coaster", 2);
        Ride wheel = new Ride("1002", "Ferris Wheel", 4);
        Show dolphins = new Show("2001", "Dolphin Show", 3, 4);
        coaster.assignOperator(ana);
        wheel.assignOperator(ben);
        dolphins.assignOperator(ana);
        park.register(coaster);
        park.register(wheel);
        park.register(dolphins);

        Visitor mia = new Visitor("7411", "Mia Chen", 12, "Child Pass", 140);
        Visitor noah = new Visitor("7412", "Noah Kim", 31);
        Visitor elena = new Visitor("7413", "Elena Rossi", 66, "Senior Pass", 160);
        Visitor leo = new Visitor("7414", "Leo Tan", 17, "Teen Pass", 170);
        coaster.addToLine(mia);
        coaster.addToLine(noah);
        coaster.addToLine(elena);
        coaster.runCycle();
        wheel.addToLine(noah);
        wheel.runCycle();
        dolphins.addToLine(mia);
        dolphins.addToLine(leo);
        dolphins.runCycle();

        System.out.println("The coaster is closed for an inspection when the backup is taken,"
                + " so the file records that too:");
        coaster.beginInspection();

        boolean saved = ParkStorage.save(park, BACKUP_FILE);
        System.out.println("Save succeeded: " + saved);
        Park restored = ParkStorage.load(BACKUP_FILE);
        System.out.println("The restored attractions are:");
        for (Attraction attraction : restored.getAttractions()) {
            System.out.println(attraction);
        }
        System.out.println("The coaster is still closed after the restore, so a restored ride is not silently reopened.");
        System.out.println("The restored park matches the saved park: " + sameContent(park, restored));

        System.out.println("A file that does not exist is reported and does not end the program:");
        Park missing = ParkStorage.load("no-such-backup.txt");
        System.out.println("    attractions loaded from the missing file: " + missing.getAttractionCount());

        System.out.println("A damaged file is reported line by line, and the good lines are still restored:");
        writeDamagedBackup(DAMAGED_FILE);
        Park damaged = ParkStorage.load(DAMAGED_FILE);
        List<String> damagedNames = new ArrayList<>();
        for (Attraction attraction : damaged.getAttractions()) {
            damagedNames.add(attraction.getName());
        }
        System.out.println("    attractions restored from the damaged file: " + damagedNames);
    }

    /**
     * Part 8: three attractions run at the same time on a thread pool and add
     * their visitors to one shared park total.
     */
    private static void demoConcurrency() {
        heading("PART 8 - Concurrency: several attractions at the same time");

        Park park = new Park("Concurrency Park");
        Staff ana = new Staff("5001", "Ana Ruiz", 34, "Ride Operator");
        Staff ben = new Staff("5010", "Ben Carter", 41, "Show Manager");

        Ride coaster = new Ride("1001", "Thunder Coaster", 2);
        Ride wheel = new Ride("1002", "Ferris Wheel", 3);
        Show dolphins = new Show("2001", "Dolphin Show", 4, 5);
        coaster.assignOperator(ana);
        wheel.assignOperator(ben);
        dolphins.assignOperator(ana);
        park.register(coaster);
        park.register(wheel);
        park.register(dolphins);

        Visitor[] crowd = {
            new Visitor("7501", "Ava Green", 11, "Child Pass", 135),
            new Visitor("7502", "Bo Kim", 23),
            new Visitor("7503", "Cara Diaz", 34),
            new Visitor("7504", "Dan Ito", 45),
            new Visitor("7505", "Ela Novak", 19),
            new Visitor("7506", "Finn Hall", 27)
        };
        for (int index = 0; index < 6; index++) {
            coaster.addToLine(crowd[index]);
            wheel.addToLine(crowd[index]);
        }
        for (int index = 0; index < 5; index++) {
            dolphins.addToLine(crowd[index]);
        }

        VisitorTally tally = new VisitorTally();
        for (Attraction attraction : park.getAttractions()) {
            attraction.shareTally(tally);
        }

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            pool.submit(new AttractionLoop(coaster, 3));
            pool.submit(new AttractionLoop(wheel, 2));
            pool.submit(new AttractionLoop(dolphins, 3));
        } finally {
            pool.shutdown();
        }
        boolean finished;
        try {
            finished = pool.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("The main thread was interrupted while it waited for the tasks.");
            return;
        }
        System.out.println("Every task finished within 30 seconds: " + finished);

        int counted = 0;
        for (Attraction attraction : park.getAttractions()) {
            System.out.println("    " + attraction.getKind() + " " + attraction.getName() + ": "
                    + attraction.getServedCount() + " visitor(s) in "
                    + attraction.getCyclesRun() + " cycle(s)");
            counted = counted + attraction.getServedCount();
        }
        System.out.println("Seats counted from the attractions: " + counted);
        System.out.println("Shared park total from VisitorTally: " + tally.getTotalServed());
        System.out.println("The two totals agree, so no thread lost an update: "
                + (counted == tally.getTotalServed()));
    }

    /**
     * Reports whether the restored park has the same attractions, operators,
     * waiting lines and histories as the saved one.
     *
     * @param original the park that was saved
     * @param restored the park that was read back
     * @return true when both parks have the same content
     */
    private static boolean sameContent(Park original, Park restored) {
        if (original.getAttractionCount() != restored.getAttractionCount()) {
            return false;
        }
        if (original.getTotalServed() != restored.getTotalServed()) {
            return false;
        }
        if (original.getDistinctVisitorCount() != restored.getDistinctVisitorCount()) {
            return false;
        }
        for (Attraction attraction : original.getAttractions()) {
            Attraction copy = restored.find(attraction.getId());
            if (copy == null) {
                return false;
            }
            if (!copy.getName().equals(attraction.getName())
                    || !copy.getKind().equals(attraction.getKind())
                    || copy.getSeatsPerCycle() != attraction.getSeatsPerCycle()
                    || copy.getCyclesRun() != attraction.getCyclesRun()
                    || copy.getWaitingCount() != attraction.getWaitingCount()
                    || copy.getServedCount() != attraction.getServedCount()) {
                return false;
            }
            if (!sameOperator(attraction.getOperator(), copy.getOperator())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Reports whether two operators describe the same person.
     *
     * @param first  one operator, which may be null
     * @param second the other operator, which may be null
     * @return true when both are null or both have the same ID
     */
    private static boolean sameOperator(Staff first, Staff second) {
        if (first == null || second == null) {
            return first == second;
        }
        return first.getId().equals(second.getId());
    }

    /**
     * Writes a backup file that is deliberately damaged, so part 7 can show
     * that one bad line loses only that line.
     *
     * @param fileName the file to write
     */
    private static void writeDamagedBackup(String fileName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("# A deliberately damaged backup, used to show the error handling.");
            writer.println("PARK,Damaged Park");
            writer.println("ATTRACTION,9001,Test Coaster,Ride,2,1");
            writer.println("ATTRACTION,9002,Broken Ride,Ride,two,1");
            writer.println("LINE,9001,7001");
            writer.println("OPERATOR,9999,5001,Ana Ruiz,34,Ride Operator");
            writer.println("PLANT,9001,oak");
            writer.println("ATTRACTION,9003,Test Show,Show,3,0,2");
        } catch (IOException exception) {
            System.out.println("Could not write " + fileName + " (" + exception.getMessage() + ").");
        }
    }

    /**
     * Prints a heading for one part of the demonstration.
     *
     * @param title the title of the part
     */
    private static void heading(String title) {
        System.out.println();
        System.out.println("----------------------------------------------------------");
        System.out.println(title);
        System.out.println("----------------------------------------------------------");
    }
}
