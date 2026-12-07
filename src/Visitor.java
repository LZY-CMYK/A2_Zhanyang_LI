/**
 * A visitor who queues for and takes part in an attraction. Two visitor
 * objects refer to the same person when they share the same ID, which lets
 * the park count each person only once. Visitors can be ordered by age.
 */
public class Visitor implements Comparable<Visitor> {

    /** Numeric-only visitor identifier. */
    private final String id;

    /** Full name of the visitor. */
    private final String name;

    /** Age in years. */
    private final int age;

    /** Ticket type, e.g. "Standard" or "Fast Pass". */
    private final String ticketType;

    /**
     * Full constructor with validation.
     *
     * @param id         numeric-only visitor ID
     * @param name       full name
     * @param age        age in years
     * @param ticketType ticket type
     */
    public Visitor(String id, String name, int age, String ticketType) {
        if (id == null || !isDigitsOnly(id)) {
            throw new IllegalArgumentException("Visitor ID must contain digits only.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor name must not be empty.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Visitor age must be between 0 and 120.");
        }
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticket type must not be empty.");
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
        this.ticketType = ticketType.trim();
    }

    /**
     * Convenience constructor using a standard ticket type.
     *
     * @param id   numeric-only visitor ID
     * @param name full name
     * @param age  age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Standard");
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

    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, youngest first. This is the natural ordering
     * used when sorting the visit history by age.
     *
     * @param other visitor to compare against
     * @return negative if this visitor is younger, positive if older, 0 if same age
     */
    @Override
    public int compareTo(Visitor other) {
        // Negative if younger, positive if older, zero if the same age.
        return this.age - other.age;
    }

    @Override
    public String toString() {
        return "Visitor {ID: " + id + " | Name: " + name + " | Age: " + age
                + " | Ticket: " + ticketType + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) o;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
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
