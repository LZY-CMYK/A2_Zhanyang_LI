import java.util.Objects;

/**
 * A member of park staff who operates an attraction or carries out safety
 * inspections. Staff details are validated in the constructor and exposed
 * only through getters, so an object can never be left in an invalid state.
 */
public class Staff {

    /** Numeric-only staff identifier. */
    private final String id;

    /** Full name of the staff member. */
    private final String name;

    /** Age in years. */
    private final int age;

    /** Working role, e.g. "Ride Operator" or "Show Host". */
    private final String role;

    /**
     * Full constructor with validation.
     *
     * @param id   numeric-only staff ID
     * @param name full name
     * @param age  age in years
     * @param role working role
     */
    public Staff(String id, String name, int age, String role) {
        if (id == null || !isDigitsOnly(id)) {
            throw new IllegalArgumentException("Staff ID must contain digits only.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff name must not be empty.");
        }
        if (age < 16 || age > 100) {
            throw new IllegalArgumentException("Staff age must be between 16 and 100.");
        }
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff role must not be empty.");
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
        this.role = role.trim();
    }

    /**
     * Convenience constructor using a default role.
     *
     * @param id   numeric-only staff ID
     * @param name full name
     * @param age  age in years
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, "Attendant");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getRole() {
        return role;
    }

    /**
     * Carries out a safety inspection on any Inspectable item. The item is
     * closed first, the result is recorded, and then it is reopened.
     *
     * @param item   the ride, toilet or other item to inspect
     * @param result outcome of the inspection
     */
    public void performInspection(Inspectable item, String result) {
        if (item == null) {
            System.out.println("  WARNING: There is no item to inspect.");
            return;
        }
        // Close the item before inspecting it, so it cannot be used meanwhile.
        item.closeForInspection();
        System.out.println("  " + getDisplayName() + " closed for inspection: "
                + item.getDisplayName() + " (closed=" + item.isClosed() + ").");
        item.recordInspectionResult(result);
        // Inspection finished: reopen the item so it can be used again.
        item.reopenAfterInspection();
        System.out.println("  " + getDisplayName() + " inspected " + item.getDisplayName()
                + " -> " + result + " (closed=" + item.isClosed() + ").");
    }

    /**
     * Returns this staff member's display name for log messages.
     *
     * @return name plus ID
     */
    public String getDisplayName() {
        return "Staff " + name + " (" + id + ")";
    }

    @Override
    public String toString() {
        return "Staff {ID: " + id + " | Name: " + name + " | Age: " + age
                + " | Role: " + role + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Staff)) {
            return false;
        }
        Staff other = (Staff) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Checks that every character in the text is a digit, without using a
     * regular expression.
     *
     * @param text text to check
     * @return true if non-null, non-empty and all digits
     */
    private static boolean isDigitsOnly(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
