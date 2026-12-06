/**
 * A park toilet: a facility rather than an attraction, but it still must be
 * inspected for safety. It shares the {@link Inspectable} contract with rides
 * even though it has no common ancestor with them.
 */
public class Toilet implements Inspectable {

    /** Numeric-only facility identifier. */
    private final String id;

    /** Location or label, e.g. "Near Main Entrance". */
    private final String location;

    /** Whether the toilet is closed for inspection. */
    private boolean closedForInspection;

    /** Outcome of the latest inspection. */
    private String inspectionResult;

    /**
     * Constructs a toilet facility.
     *
     * @param id       numeric-only facility ID
     * @param location location label
     */
    public Toilet(String id, String location) {
        if (id == null || !isDigitsOnly(id)) {
            throw new IllegalArgumentException("Toilet ID must contain digits only.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet location must not be empty.");
        }
        this.id = id;
        this.location = location.trim();
    }

    @Override
    public void closeForInspection() {
        closedForInspection = true;
    }

    @Override
    public void reopenAfterInspection() {
        closedForInspection = false;
    }

    @Override
    public void recordInspectionResult(String result) {
        inspectionResult = result;
    }

    @Override
    public boolean isClosed() {
        return closedForInspection;
    }

    @Override
    public String getInspectionResult() {
        return inspectionResult;
    }

    @Override
    public String getDisplayName() {
        return "Toilet " + location + " (" + id + ")";
    }

    @Override
    public String toString() {
        return "Toilet {ID: " + id + " | Location: " + location
                + " | Closed: " + closedForInspection + "}";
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
