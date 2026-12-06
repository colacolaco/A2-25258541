import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves a park to a plain text file and restores it again.
 *
 * <p>The file is comma separated and each line is one record, which keeps it
 * readable in any text editor. A record starts with its type:
 * <ul>
 *   <li>{@code PARK},name - the name of the park</li>
 *   <li>{@code ATTRACTION},id,name,kind,seats,cycles[,performers]</li>
 *   <li>{@code CLOSED},attractionId - a ride that was closed when the backup was taken</li>
 *   <li>{@code OPERATOR},attractionId,staffId,name,age,role</li>
 *   <li>{@code LINE},attractionId,visitorId,name,age,ticket,heightCm</li>
 *   <li>{@code HISTORY},attractionId,visitorId,name,age,ticket,heightCm</li>
 * </ul>
 * Recording each waiting visitor and each visit on its own line keeps the file
 * easy to read and means one damaged line can be skipped without losing the
 * rest of the park, which is exactly what {@link #load(String)} does: it warns
 * about the bad line and keeps going. Both directions use try with resources,
 * so the reader and the writer always close, even after an exception.</p>
 *
 * <p>Every read is validated: a line with too few fields, a number that is not
 * a number, an unknown record type or a record for an unknown attraction is
 * reported with its line number and skipped instead of ending the program.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public class ParkStorage {

    /** The number of fields needed for each record shape. */
    private static final int PARK_FIELDS = 2;
    private static final int ATTRACTION_FIELDS = 6;
    private static final int OPERATOR_FIELDS = 6;
    private static final int VISITOR_FIELDS = 7;

    /**
     * Utility class: it is never created, so there is nothing to construct.
     */
    private ParkStorage() {
    }

    /**
     * Writes every attraction of the park, its operator, its waiting line and
     * its visit history to a text file. An existing file is replaced.
     *
     * @param park     the park to save
     * @param fileName the file to write
     * @return true when the whole park was written
     */
    public static boolean save(Park park, String fileName) {
        if (park == null) {
            System.out.println("Backup failed: there is no park to save.");
            return false;
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("Backup failed: no file name was given.");
            return false;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("# Theme park backup, one record per line, comma separated.");
            writer.println("PARK," + park.getName());
            int records = 0;
            for (Attraction attraction : park.getAttractions()) {
                writer.println(attractionRecord(attraction));
                records++;
                if (attraction instanceof Ride && !((Ride) attraction).isOpen()) {
                    writer.println("CLOSED," + attraction.getId());
                    records++;
                }
                Staff operator = attraction.getOperator();
                if (operator != null) {
                    writer.println("OPERATOR," + attraction.getId() + "," + operator.getId() + ","
                            + operator.getName() + "," + operator.getAge() + "," + operator.getRole());
                    records++;
                }
                for (Visitor visitor : attraction.getWaitingLine()) {
                    writer.println("LINE," + attraction.getId() + "," + visitorRecord(visitor));
                    records++;
                }
                for (Visitor visitor : attraction.getServedHistory()) {
                    writer.println("HISTORY," + attraction.getId() + "," + visitorRecord(visitor));
                    records++;
                }
            }
            System.out.println("Backup written to " + fileName + " (" + park.getAttractions().size()
                    + " attraction(s), " + records + " record(s)).");
            return true;
        } catch (IOException exception) {
            System.out.println("Backup failed: " + fileName + " could not be written ("
                    + exception.getClass().getSimpleName() + ").");
            return false;
        }
    }

    /**
     * Reads a park from a text file. A file that is missing, unreadable or
     * damaged does not end the program: the reason is printed, every line that
     * can still be read is restored, and an empty park is returned when nothing
     * could be read.
     *
     * @param fileName the file to read
     * @return the restored park, never null
     */
    public static Park load(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("Restore failed: no file name was given. An empty park was returned.");
            return new Park("Restored Park");
        }
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (FileNotFoundException exception) {
            System.out.println("Restore failed: " + fileName
                    + " does not exist. An empty park was returned.");
            return new Park("Restored Park");
        } catch (IOException exception) {
            System.out.println("Restore failed: " + fileName + " could not be read ("
                    + exception.getClass().getSimpleName() + "). An empty park was returned.");
            return new Park("Restored Park");
        }

        Park park = new Park(parkName(lines));
        int restored = 0;
        System.out.println("Restoring " + fileName + ":");
        for (int index = 0; index < lines.size(); index++) {
            String text = lines.get(index).trim();
            if (text.isEmpty() || text.startsWith("#")) {
                continue;
            }
            try {
                restoreRecord(park, text);
                restored++;
            } catch (RuntimeException exception) {
                System.out.println("WARNING: line " + (index + 1) + " of " + fileName
                        + " could not be restored and was skipped: " + exception.getMessage());
            }
        }
        System.out.println("Restore finished from " + fileName + ": " + park.getAttractions().size()
                + " attraction(s), " + restored + " record(s) applied.");
        return park;
    }

    /**
     * Reads the park name from the first PARK record, if there is one.
     *
     * @param lines every line of the file
     * @return the recorded name, or a default when the record is missing
     */
    private static String parkName(List<String> lines) {
        for (String text : lines) {
            String trimmed = text.trim();
            if (trimmed.startsWith("PARK,")) {
                String name = trimmed.substring("PARK,".length()).trim();
                if (!name.isEmpty() && !name.contains(",")) {
                    return name;
                }
            }
        }
        System.out.println("The backup does not name its park, so \"Restored Park\" is used.");
        return "Restored Park";
    }

    /**
     * Restores one record. An exception is thrown when the record is not
     * usable, and the caller reports it with the line number.
     *
     * @param park the park being rebuilt
     * @param text the record, without its surrounding whitespace
     * @throws IllegalArgumentException when the record cannot be used
     */
    private static void restoreRecord(Park park, String text) {
        String[] parts = text.split(",", -1);
        String type = parts[0];
        switch (type) {
            case "PARK":
                needFields(parts, PARK_FIELDS);
                break;
            case "ATTRACTION":
                restoreAttraction(park, parts);
                break;
            case "CLOSED":
                needFields(parts, PARK_FIELDS);
                Attraction closedRide = attractionOf(park, parts[1]);
                if (!(closedRide instanceof Ride)) {
                    throw new IllegalArgumentException(closedRide.getName() + " is not a ride, so it cannot be closed");
                }
                ((Ride) closedRide).restoreClosed();
                break;
            case "OPERATOR":
                needFields(parts, OPERATOR_FIELDS);
                Staff operator = new Staff(parts[2], parts[3], number(parts[4]), parts[5]);
                attractionOf(park, parts[1]).restoreOperator(operator);
                break;
            case "LINE":
                needFields(parts, VISITOR_FIELDS);
                attractionOf(park, parts[1]).restoreWaitingVisitor(visitorOf(parts, 2));
                break;
            case "HISTORY":
                needFields(parts, VISITOR_FIELDS);
                attractionOf(park, parts[1]).restoreServedVisitor(visitorOf(parts, 2));
                break;
            default:
                throw new IllegalArgumentException("unknown record type \"" + type + "\"");
        }
    }

    /**
     * Rebuilds one attraction from an ATTRACTION record.
     *
     * @param park  the park being rebuilt
     * @param parts the fields of the record
     * @throws IllegalArgumentException when the record cannot be used
     */
    private static void restoreAttraction(Park park, String[] parts) {
        needFields(parts, ATTRACTION_FIELDS);
        String id = parts[1];
        String name = parts[2];
        String kind = parts[3];
        int seats = number(parts[4]);
        int cycles = number(parts[5]);
        Attraction attraction;
        if ("Ride".equals(kind)) {
            attraction = new Ride(id, name, seats);
        } else if ("Show".equals(kind)) {
            int performers = parts.length > ATTRACTION_FIELDS ? number(parts[6]) : 1;
            attraction = new Show(id, name, seats, performers);
        } else {
            throw new IllegalArgumentException("unknown attraction kind \"" + kind + "\"");
        }
        attraction.restoreCyclesRun(cycles);
        park.register(attraction);
    }

    /**
     * Returns the attraction a record refers to.
     *
     * @param park the park being rebuilt
     * @param id   the identifier written in the record
     * @return the attraction
     * @throws IllegalArgumentException when the park has no such attraction yet
     */
    private static Attraction attractionOf(Park park, String id) {
        Attraction attraction = park.find(id);
        if (attraction == null) {
            throw new IllegalArgumentException("attraction " + id + " is not in the park");
        }
        return attraction;
    }

    /**
     * Builds a visitor from the five fields that describe one.
     *
     * @param parts  the fields of the record
     * @param offset the position of the visitor ID
     * @return the visitor
     * @throws IllegalArgumentException when a field is not usable
     */
    private static Visitor visitorOf(String[] parts, int offset) {
        needFields(parts, offset + 5);
        return new Visitor(parts[offset], parts[offset + 1], number(parts[offset + 2]),
                parts[offset + 3], number(parts[offset + 4]));
    }

    /**
     * Returns the ATTRACTION record of one attraction, including the number of
     * performers when it is a show.
     *
     * @param attraction the attraction to write
     * @return the record, without a line break
     */
    private static String attractionRecord(Attraction attraction) {
        String record = "ATTRACTION," + attraction.getId() + "," + attraction.getName() + ","
                + attraction.getKind() + "," + attraction.getSeatsPerCycle() + ","
                + attraction.getCyclesRun();
        if (attraction instanceof Show) {
            record = record + "," + ((Show) attraction).getPerformers();
        }
        return record;
    }

    /**
     * Returns the five fields that describe one visitor.
     *
     * @param visitor the visitor to write
     * @return the fields, separated by commas
     */
    private static String visitorRecord(Visitor visitor) {
        return visitor.getId() + "," + visitor.getName() + "," + visitor.getAge() + ","
                + visitor.getTicketType() + "," + visitor.getHeightCm();
    }

    /**
     * Checks that a record has all the fields its type requires.
     *
     * @param parts   the fields of the record
     * @param minimum how many fields are required
     * @throws IllegalArgumentException when fields are missing
     */
    private static void needFields(String[] parts, int minimum) {
        if (parts.length < minimum) {
            throw new IllegalArgumentException("this record needs " + minimum + " fields, but had "
                    + parts.length);
        }
    }

    /**
     * Reads a whole number from a field.
     *
     * @param text the field
     * @return the number
     * @throws IllegalArgumentException when the field is not a whole number
     */
    private static int number(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("\"" + text + "\" is not a whole number");
        }
    }
}
