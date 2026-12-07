/**
 * A ride such as a roller coaster or merry-go-round. A ride only runs when
 * there is someone to serve: it does nothing when its line is empty. Rides
 * must also be inspected for technical safety, so this class implements the
 * {@link Inspectable} contract.
 */
public class Ride extends Attraction implements Inspectable {

    /** Whether this ride is currently closed for inspection. */
    private boolean closedForInspection;

    /** Outcome of the latest inspection, if any. */
    private String inspectionResult;

    /**
     * Constructs a ride.
     *
     * @param id        numeric-only ride ID
     * @param name      ride name
     * @param batchSize maximum riders per cycle
     */
    public Ride(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    @Override
    public String getKind() {
        return "Ride";
    }

    @Override
    protected boolean mayRunOnEmptyQueue() {
        // A ride does not run an empty cycle.
        return false;
    }

    @Override
    protected boolean isClosedForInspection() {
        return closedForInspection;
    }

    // ----- Inspectable contract -----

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
        return "Ride " + getName() + " (" + getId() + ")";
    }
}
