/**
 * A ride such as a roller coaster or merry-go-round. A ride only runs when
 * there is someone to serve: it does nothing when its line is empty. Rides
 * must also be inspected for technical safety, so this class implements the
 * {@link Inspectable} contract.
 */
public class Ride extends Attraction implements Inspectable {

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

    // ----- Inspectable contract, delegating to the shared inspection state -----

    @Override
    public void closeForInspection() {
        closeForInspectionInternal();
    }

    @Override
    public void reopenAfterInspection() {
        reopenAfterInspectionInternal();
    }

    @Override
    public void recordInspectionResult(String result) {
        recordInspectionResultInternal(result);
    }

    @Override
    public boolean isClosed() {
        return isClosedInternal();
    }

    @Override
    public String getInspectionResult() {
        return getInspectionResultInternal();
    }

    @Override
    public String getDisplayName() {
        return "Ride " + getName() + " (" + getId() + ")";
    }
}
