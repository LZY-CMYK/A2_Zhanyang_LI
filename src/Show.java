/**
 * A live performance show. A show runs whether or not anyone is waiting: a
 * performance goes ahead even to an empty house, and an empty performance
 * still counts as a cycle. A show does not need a technical safety inspection.
 */
public class Show extends Attraction {

    /**
     * Constructs a show.
     *
     * @param id        numeric-only show ID
     * @param name      show name
     * @param batchSize maximum audience admitted per cycle
     */
    public Show(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    @Override
    public String getKind() {
        return "Show";
    }

    @Override
    protected boolean mayRunOnEmptyQueue() {
        // A show performs even when the queue is empty.
        return true;
    }

    @Override
    protected boolean isClosedForInspection() {
        // A show cannot be inspected, so it is never closed.
        return false;
    }
}
