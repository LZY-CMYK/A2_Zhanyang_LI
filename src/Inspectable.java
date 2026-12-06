/**
 * A contract for anything in the park that a member of staff can inspect for
 * safety. The same idea applies to unrelated types: a ride is an attraction,
 * while a toilet is a facility, but both can be closed for an inspection and
 * then reopened afterwards.
 *
 * <p>An Inspectable item is closed while the inspection is underway, so it
 * cannot be used until the inspection finishes.</p>
 */
public interface Inspectable {

    /** Closes the item so it cannot be used while an inspection is underway. */
    void closeForInspection();

    /** Reopens the item after the inspection has finished. */
    void reopenAfterInspection();

    /**
     * Records the outcome of the most recent inspection.
     *
     * @param result short description such as "Passed" or "Needs repair"
     */
    void recordInspectionResult(String result);

    /**
     * Reports whether the item is currently closed for inspection.
     *
     * @return true if the item cannot be used right now
     */
    boolean isClosed();

    /**
     * Returns the recorded result of the latest inspection.
     *
     * @return inspection result text, or null if none recorded yet
     */
    String getInspectionResult();

    /**
     * Returns a readable display name used in inspection messages.
     *
     * @return display name
     */
    String getDisplayName();
}
