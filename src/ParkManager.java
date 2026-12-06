import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole collection of park attractions. Attractions are stored in
 * a HashMap so any one can be looked up directly by its identifier in a single
 * step. A HashSet is used to count distinct visitors across the day, so the
 * same person attending several attractions counts only once.
 */
public class ParkManager {

    /** Attraction ID to attraction mapping for fast lookup. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /**
     * Registers an attraction in the park.
     *
     * @param attraction attraction to add
     */
    public void register(Attraction attraction) {
        if (attraction == null) {
            System.out.println("  WARNING: Cannot register a null attraction.");
            return;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("  WARNING: Attraction " + attraction.getId()
                    + " is already registered.");
            return;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("  Registered " + attraction.getKind() + " "
                + attraction.getName() + " (" + attraction.getId() + ").");
    }

    /**
     * Looks up an attraction directly by its identifier.
     *
     * @param id attraction ID
     * @return matching attraction, or null if none matches
     */
    public Attraction findById(String id) {
        if (id == null) {
            return null;
        }
        return attractions.get(id);
    }

    /**
     * Returns a copy of all registered attractions.
     *
     * @return list of attractions
     */
    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Reports how many seats each attraction has served so far. A visitor
     * served multiple times counts as multiple seats.
     */
    public void reportSeatsPerAttraction() {
        System.out.println("  Seats served per attraction:");
        if (attractions.isEmpty()) {
            System.out.println("    (no attractions registered)");
            return;
        }
        for (Attraction attraction : attractions.values()) {
            System.out.println("    " + attraction.getKind() + " " + attraction.getName()
                    + " (" + attraction.getId() + "): " + attraction.seatsServed() + " seats");
        }
    }

    /**
     * Counts how many distinct visitors the park admitted today. The same
     * visitor attending more than once is counted only once, relying on
     * Visitor equals/hashCode matching by ID.
     *
     * @return number of distinct visitors
     */
    public int distinctVisitorCount() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getHistory());
        }
        return distinct.size();
    }

    /**
     * Prints every registered attraction with its details.
     */
    public void listAttractions() {
        System.out.println("  Registered attractions (" + attractions.size() + "):");
        for (Attraction attraction : attractions.values()) {
            System.out.println("    " + attraction);
        }
    }
}
