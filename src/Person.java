/**
 * The details that every person in the park has: an identifier made of numbers
 * only, a name and an age.
 *
 * <p>The class is abstract because the park never holds a "generic person"; it
 * holds staff and visitors, and both extend this class so the shared data and
 * the shared validation are written once.</p>
 *
 * <p>All fields are private and final. They are only checked in the
 * constructor, which throws {@link IllegalArgumentException} when a value is
 * impossible, so no object can ever exist in an invalid state and no setter can
 * break one later. Callers can therefore read every detail but cannot change
 * it.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public abstract class Person {

    /** The identifier of the person, numbers only. */
    private final String id;

    /** The full name of the person. */
    private final String name;

    /** The age of the person in years. */
    private final int age;

    /**
     * Creates a person and validates every value.
     *
     * @param id   the identifier, numbers only
     * @param name the full name of the person
     * @param age  the age in years, between 0 and 130
     * @throws IllegalArgumentException when any value is not usable
     */
    protected Person(String id, String name, int age) {
        if (!isDigits(id)) {
            throw new IllegalArgumentException("a person ID must contain numbers only, but was \"" + id + "\"");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("a person must have a name");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("a name cannot contain a comma, because the backup file is comma separated");
        }
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("an age must be between 0 and 130, but was " + age);
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
    }

    /**
     * Returns the identifier of this person.
     *
     * @return the identifier, which contains numbers only
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the full name of this person.
     *
     * @return the name of the person
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the age of this person.
     *
     * @return the age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns true when the text is non-empty and every character is a digit.
     * The park's other classes reuse this check for their own identifiers.
     *
     * @param text the text to check, which may be null
     * @return true when the text is numbers only
     */
    public static boolean isDigits(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character < '0' || character > '9') {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the shared details of the person in a readable form.
     *
     * @return the name, identifier and age
     */
    @Override
    public String toString() {
        return getName() + " (ID " + id + ", age " + age + ")";
    }
}
