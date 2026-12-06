import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * Shared backbone for every park attraction. A ride and a show share the same
 * waiting line, served history, operator link and cycle machinery; only the
 * rule for whether a cycle may run differs, and that is supplied by each
 * subclass. This class cannot be instantiated directly: only a concrete
 * ride or show can be created.
 */
public abstract class Attraction {

    /** Unique numeric attraction identifier. */
    private final String id;

    /** Attraction display name. */
    private final String name;

    /** Maximum visitors served in one cycle. */
    private final int batchSize;

    /** Staff member operating this attraction, or null if none assigned. */
    private Staff operator;

    /** Visitors waiting in arrival order (FIFO). */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Visitors already served; the same visitor may appear more than once. */
    private final List<Visitor> history = new ArrayList<>();

    /** Number of cycles run during the day. */
    private int cycleCount;

    /** Whether the attraction is currently closed for inspection. */
    private boolean closedForInspection;

    /** Outcome of the latest inspection, if any. */
    private String inspectionResult;

    /**
     * Shared constructor with validation.
     *
     * @param id        numeric-only attraction ID
     * @param name      attraction name
     * @param batchSize maximum visitors served per cycle
     */
    protected Attraction(String id, String name, int batchSize) {
        if (id == null || !isDigitsOnly(id)) {
            throw new IllegalArgumentException("Attraction ID must contain digits only.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name must not be empty.");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be greater than zero.");
        }
        this.id = id;
        this.name = name.trim();
        this.batchSize = batchSize;
    }

    /**
     * Returns the kind of attraction, e.g. "Ride" or "Show".
     *
     * @return attraction kind label
     */
    public abstract String getKind();

    /**
     * Whether this kind of attraction may run a cycle when the queue is empty.
     * A show performs to an empty house; a ride does not run without riders.
     *
     * @return true if an empty queue still allows a cycle
     */
    protected abstract boolean mayRunOnEmptyQueue();

    // ----- Operator management (Part 2) -----

    /**
     * Assigns the staff member who operates this attraction.
     *
     * @param staff operator to assign
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("  WARNING: No operator assigned to " + name + ".");
            return;
        }
        this.operator = staff;
        System.out.println("  " + staff.getDisplayName() + " is now operating " + name + ".");
    }

    /** Removes the current operator, if any. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("  WARNING: " + name + " has no operator to remove.");
            return;
        }
        System.out.println("  " + operator.getDisplayName() + " has left " + name + ".");
        this.operator = null;
    }

    // ----- Waiting line (Part 3) -----

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor visitor joining the line
     */
    public void addToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("  WARNING: Cannot add a null visitor to " + name + ".");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("  " + visitor.getName() + " joined the line for " + name
                + " (waiting: " + waitingLine.size() + ").");
    }

    /**
     * Removes and returns the next visitor to be served, in arrival order.
     *
     * @return next visitor, or null if the line is empty
     */
    public Visitor serveNext() {
        Visitor visitor = waitingLine.poll();
        if (visitor == null) {
            System.out.println("  WARNING: The line for " + name + " is empty.");
            return null;
        }
        System.out.println("  " + visitor.getName() + " is next to be served at " + name + ".");
        return visitor;
    }

    /** Prints all waiting visitors in arrival order. */
    public void displayLine() {
        System.out.println("  Waiting line for " + name + " (" + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("    " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * Reports how many visitors are waiting.
     *
     * @return waiting count
     */
    public int waitingCount() {
        return waitingLine.size();
    }

    // ----- Visit history (Part 4) -----

    /**
     * Records that a visitor has been served by this attraction.
     *
     * @param visitor served visitor
     */
    public void recordServed(Visitor visitor) {
        if (visitor == null) {
            System.out.println("  WARNING: Cannot record a null visitor for " + name + ".");
            return;
        }
        history.add(visitor);
    }

    /**
     * Checks whether a visitor already appears in the history.
     *
     * @param visitor visitor to look for
     * @return true if the visitor has been served before
     */
    public boolean hasVisited(Visitor visitor) {
        return visitor != null && history.contains(visitor);
    }

    /**
     * Reports how many visitors are recorded in the history.
     *
     * @return history count
     */
    public int historyCount() {
        return history.size();
    }

    /** Prints the visit history in served order. */
    public void displayHistory() {
        System.out.println("  History for " + name + " (" + history.size() + " served):");
        if (history.isEmpty()) {
            System.out.println("    (no visitors served yet)");
            return;
        }
        for (Visitor visitor : history) {
            System.out.println("    " + visitor);
        }
    }

    /** Prints the history ordered by visitor age, youngest first. */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        System.out.println("  History for " + name + " sorted by age:");
        for (Visitor visitor : sorted) {
            System.out.println("    " + visitor);
        }
    }

    /**
     * Prints the history ordered by name, and by age for visitors with the
     * same name. This ordering is independent of the age natural ordering.
     */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Comparator<Visitor> byNameThenAge = Comparator
                .comparing(Visitor::getName)
                .thenComparingInt(Visitor::getAge);
        Collections.sort(sorted, byNameThenAge);
        System.out.println("  History for " + name + " sorted by name then age:");
        for (Visitor visitor : sorted) {
            System.out.println("    " + visitor);
        }
    }

    // ----- Operating a cycle (Part 5) -----

    /**
     * Runs one cycle if the attraction's own rule allows it. A cycle takes up
     * to batchSize visitors from the front of the line and moves them into the
     * history, then records that another cycle has run.
     *
     * @return outcome message starting with OK or WARNING
     */
    public String runCycle() {
        if (operator == null) {
            return refuse("no operator assigned");
        }
        if (closedForInspection) {
            return refuse("closed for inspection");
        }
        if (!mayRunOnEmptyQueue() && waitingLine.isEmpty()) {
            return refuse("waiting line is empty");
        }

        List<Visitor> servedThisCycle = new ArrayList<>();
        while (!waitingLine.isEmpty() && servedThisCycle.size() < batchSize) {
            Visitor visitor = waitingLine.poll();
            history.add(visitor);
            servedThisCycle.add(visitor);
        }
        cycleCount++;

        if (servedThisCycle.isEmpty()) {
            System.out.println("  " + getKind() + " " + name + " ran an empty performance (cycle "
                    + cycleCount + ").");
        } else {
            StringBuilder names = new StringBuilder();
            for (Visitor visitor : servedThisCycle) {
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(visitor.getName());
            }
            System.out.println("  " + getKind() + " " + name + " served "
                    + servedThisCycle.size() + " visitor(s): " + names
                    + " (cycle " + cycleCount + ").");
        }
        return "OK: cycle " + cycleCount + " completed for " + name;
    }

    /**
     * Records a refused cycle and prints why it could not run.
     *
     * @param reason why the cycle was refused
     * @return WARNING outcome message
     */
    private String refuse(String reason) {
        String message = "WARNING: " + getKind() + " " + name + " cannot run: " + reason + ".";
        System.out.println("  " + message);
        return message;
    }

    /**
     * Reports how many seats have been served so far. A visitor attending
     * multiple times counts as multiple seats.
     *
     * @return total seats served
     */
    public int seatsServed() {
        return history.size();
    }

    /**
     * Reports the number of cycles run today.
     *
     * @return cycle count
     */
    public int getCycleCount() {
        return cycleCount;
    }

    // ----- Shared inspection state (used by Ride, which is Inspectable) -----

    /** Marks the attraction closed for inspection. */
    protected void closeForInspectionInternal() {
        closedForInspection = true;
    }

    /** Reopens the attraction after inspection. */
    protected void reopenAfterInspectionInternal() {
        closedForInspection = false;
    }

    /**
     * Records the inspection outcome.
     *
     * @param result inspection result
     */
    protected void recordInspectionResultInternal(String result) {
        inspectionResult = result;
    }

    /**
     * Reports whether the attraction is closed for inspection.
     *
     * @return true if closed
     */
    protected boolean isClosedInternal() {
        return closedForInspection;
    }

    /**
     * Returns the latest inspection result.
     *
     * @return inspection result text
     */
    protected String getInspectionResultInternal() {
        return inspectionResult;
    }

    // ----- Getters -----

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public Staff getOperator() {
        return operator;
    }

    /**
     * Restores an operator from stored data, without printing a business log.
     *
     * @param staff operator to restore
     */
    public void restoreOperator(Staff staff) {
        this.operator = staff;
    }

    /**
     * Restores a waiting visitor from stored data, without printing a log.
     *
     * @param visitor visitor to place back in the line
     */
    public void restoreToLine(Visitor visitor) {
        waitingLine.offer(visitor);
    }

    /**
     * Restores a served visitor from stored data, without printing a log.
     *
     * @param visitor visitor to place back in the history
     */
    public void restoreServed(Visitor visitor) {
        history.add(visitor);
    }

    /**
     * Returns a copy of the waiting line so the internal queue cannot be
     * mutated from outside.
     *
     * @return copy of waiting visitors
     */
    public List<Visitor> getWaitingLine() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * Returns a copy of the served history.
     *
     * @return copy of history visitors
     */
    public List<Visitor> getHistory() {
        return new ArrayList<>(history);
    }

    @Override
    public String toString() {
        return getKind() + " {ID: " + id + " | Name: " + name + " | Batch: " + batchSize
                + " | Waiting: " + waitingLine.size() + " | Served: " + history.size()
                + " | Cycles: " + cycleCount + "}";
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
