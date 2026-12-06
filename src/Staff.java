/**
 * A member of staff who operates an attraction and can inspect anything that
 * implements {@link Inspectable}.
 *
 * <p>The inspection method takes the interface rather than a ride, so the same
 * method inspects a ride or a toilet. Neither type needs to share an ancestor:
 * they only have to honour the contract.</p>
 *
 * @author 25258541
 * @version 1.0
 */
public class Staff extends Person {

    /** The job of the staff member, for example "Ride Operator". */
    private final String role;

    /**
     * Creates a member of staff.
     *
     * @param id   the identifier, numbers only
     * @param name the full name of the staff member
     * @param age  the age in years
     * @param role the job of the staff member
     * @throws IllegalArgumentException when the role is blank
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("a staff member must have a role");
        }
        this.role = role.trim();
    }

    /**
     * Returns the job of this staff member.
     *
     * @return the role, for example "Ride Operator"
     */
    public String getRole() {
        return role;
    }

    /**
     * Carries out a safety inspection on any inspectable object: the object is
     * closed while the inspection is underway, the outcome is recorded, and the
     * object is opened again afterwards.
     *
     * @param target  the ride or toilet to inspect
     * @param outcome the result of the inspection, for example "brakes passed"
     */
    public void performInspection(Inspectable target, String outcome) {
        if (target == null) {
            System.out.println(getName() + " has nothing to inspect.");
            return;
        }
        System.out.println(getName() + " (ID " + getId() + ") starts inspecting "
                + target.getName() + " (ID " + target.getId() + ").");
        target.beginInspection();
        System.out.println("    While the inspection is underway, " + target.getName()
                + " is closed (isOpen = " + target.isOpen() + ").");
        target.completeInspection(outcome);
        System.out.println("    " + target.getName() + " is open again (isOpen = " + target.isOpen()
                + "); last inspection: " + target.getLastInspection() + ".");
        System.out.println(getName() + " finished inspecting " + target.getName() + ".");
    }

    /**
     * Two staff members are equal when they have the same identifier. This is
     * what lets one object refer to the same person in every attraction.
     *
     * @param other the object to compare with
     * @return true when both objects are staff members with the same ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Staff)) {
            return false;
        }
        return getId().equals(((Staff) other).getId());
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
     * Returns the full details of the staff member.
     *
     * @return the shared details followed by the role
     */
    @Override
    public String toString() {
        return "Staff " + super.toString() + ", role: " + role;
    }
}
