import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Main demonstration class for the theme park attraction and visitor
 * management system. The main method builds objects and exercises their
 * behaviour in eight scripted parts, printing clear messages to the console.
 * There is no screen, menu or real user interaction.
 */
public class AssignmentTwo {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("        THEME PARK ATTRACTION & VISITOR SYSTEM");
        System.out.println("==================================================");

        // ===== Part 1: Modelling the park's people =====
        part1People();

        // ===== Part 2: Modelling the park's attractions =====
        part2Attractions();

        // ===== Part 3: The waiting line =====
        part3WaitingLine();

        // ===== Part 4: The visit history =====
        part4History();

        // ===== Part 5: Operating an attraction =====
        part5Operating();

        // ===== Part 6: Managing the park =====
        part6Park();

        // ===== Part 7: Backing up and restoring the park =====
        part7Backup();

        // ===== Part 8: Running the park concurrently =====
        part8Concurrent();
    }

    // ===== Part 1: Staff and visitors, ordered by age =====

    private static void part1People() {
        printSection("Part 1 - Modelling the park's people");

        List<Staff> staff = new ArrayList<>();
        staff.add(new Staff("101", "Anna Chen", 35, "Ride Operator"));
        staff.add(new Staff("102", "Ben Lee", 28, "Show Host"));

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor("101", "Alice Smith", 24, "Standard"));
        visitors.add(new Visitor("102", "Bob Jones", 9, "Fast Pass"));
        visitors.add(new Visitor("103", "Charlie Lee", 40, "Standard"));
        visitors.add(new Visitor("104", "Diana Wang", 17, "Standard"));

        System.out.println("  Staff members:");
        for (Staff member : staff) {
            System.out.println("    " + member);
        }

        System.out.println("  Visitors (original order):");
        for (Visitor visitor : visitors) {
            System.out.println("    " + visitor);
        }

        // Visitor implements Comparable, so the list can be sorted by age.
        Collections.sort(visitors);
        System.out.println("  Visitors sorted by age (youngest first):");
        for (Visitor visitor : visitors) {
            System.out.println("    " + visitor);
        }
    }

    // ===== Part 2: Attraction family, operator link and inspection =====

    private static void part2Attractions() {
        printSection("Part 2 - Modelling the park's attractions");

        Staff anna = new Staff("101", "Anna Chen", 35, "Ride Operator");
        Staff ben = new Staff("102", "Ben Lee", 28, "Show Host");

        Ride coaster = new Ride("201", "Twister Coaster", 2);
        Show magic = new Show("301", "Magic Show", 3);
        Toilet toilet = new Toilet("401", "Main Entrance");

        System.out.println("  Created attractions and facility:");
        System.out.println("    " + coaster);
        System.out.println("    " + magic);
        System.out.println("    " + toilet);

        // Assign then remove an operator on the ride.
        coaster.assignOperator(anna);
        coaster.removeOperator();

        // A ride and a toilet are both Inspectable; a show is not.
        anna.performInspection(coaster, "Passed: safety belt and restraint checks OK");
        ben.performInspection(toilet, "Passed: clean and stocked");
    }

    // ===== Part 3: FIFO waiting line =====

    private static void part3WaitingLine() {
        printSection("Part 3 - The waiting line");

        Ride ride = new Ride("201", "Twister Coaster", 2);
        Visitor alice = new Visitor("101", "Alice Smith", 24, "Standard");
        Visitor bob = new Visitor("102", "Bob Jones", 9, "Fast Pass");
        Visitor charlie = new Visitor("103", "Charlie Lee", 40, "Standard");

        ride.addToLine(alice);
        ride.addToLine(bob);
        ride.addToLine(charlie);
        ride.displayLine();

        System.out.println("  Removing the next visitor to be served:");
        ride.serveNext();
        ride.displayLine();
    }

    // ===== Part 4: Visit history and two orderings =====

    private static void part4History() {
        printSection("Part 4 - The visit history");

        Show show = new Show("302", "Circus Show", 2);
        Visitor alice = new Visitor("101", "Alice Smith", 24, "Standard");
        Visitor bob = new Visitor("102", "Bob Jones", 9, "Fast Pass");
        Visitor charlie = new Visitor("103", "Charlie Lee", 40, "Standard");
        Visitor diana = new Visitor("104", "Diana Wang", 17, "Standard");
        Visitor aliceBrown = new Visitor("105", "Alice Brown", 30, "Standard");

        show.recordServed(alice);
        show.recordServed(bob);
        show.recordServed(charlie);
        show.recordServed(diana);
        show.recordServed(aliceBrown);

        System.out.println("  Has Alice Smith visited before? " + show.hasVisited(alice));
        System.out.println("  Total recorded in history: " + show.historyCount());

        show.displayHistory();
        show.displayHistoryByAge();
        show.displayHistoryByNameThenAge();
    }

    // ===== Part 5: Running cycles, including refused cases =====

    private static void part5Operating() {
        printSection("Part 5 - Operating an attraction");

        Staff operator = new Staff("101", "Anna Chen", 35, "Ride Operator");
        Staff host = new Staff("102", "Ben Lee", 28, "Show Host");

        Ride ride = new Ride("201", "Twister Coaster", 2);
        Visitor alice = new Visitor("101", "Alice Smith", 24, "Standard");
        Visitor bob = new Visitor("102", "Bob Jones", 9, "Fast Pass");
        Visitor charlie = new Visitor("103", "Charlie Lee", 40, "Standard");

        ride.assignOperator(operator);
        ride.addToLine(alice);
        ride.addToLine(bob);
        ride.addToLine(charlie);

        System.out.println("  Before a cycle - waiting: " + ride.waitingCount()
                + ", served: " + ride.historyCount() + ", cycles: " + ride.getCycleCount());

        // Successful cycle: takes the first two riders.
        ride.runCycle();
        // Queue now has one rider; this cycle can still run.
        ride.runCycle();
        // Queue is now empty: the ride must refuse.
        ride.runCycle();

        // Closed for inspection: the ride must refuse even though it has an operator.
        ride.closeForInspection();
        ride.runCycle();
        ride.reopenAfterInspection();

        // A ride with no operator must refuse to run, even with a visitor waiting.
        Ride unmanned = new Ride("202", "Ghost Car", 2);
        unmanned.addToLine(new Visitor("106", "Evan Xu", 22, "Fast Pass"));
        unmanned.runCycle();

        Show show = new Show("301", "Magic Show", 3);
        show.assignOperator(host);
        // A show performs to an empty house and still counts as a cycle.
        show.runCycle();

        System.out.println("  Ride final - waiting: " + ride.waitingCount()
                + ", served: " + ride.historyCount() + ", cycles: " + ride.getCycleCount());
        System.out.println("  Show final - waiting: " + show.waitingCount()
                + ", served: " + show.historyCount() + ", cycles: " + show.getCycleCount());
    }

    // ===== Part 6: Park-wide management =====

    private static void part6Park() {
        printSection("Part 6 - Managing the park");

        ParkManager park = new ParkManager();
        Staff operator = new Staff("101", "Anna Chen", 35, "Ride Operator");
        Staff host = new Staff("102", "Ben Lee", 28, "Show Host");

        Ride ride = new Ride("201", "Twister Coaster", 2);
        ride.assignOperator(operator);
        ride.addToLine(new Visitor("101", "Alice Smith", 24, "Standard"));
        ride.addToLine(new Visitor("102", "Bob Jones", 9, "Fast Pass"));
        ride.runCycle();

        Show show = new Show("301", "Magic Show", 3);
        show.assignOperator(host);
        show.addToLine(new Visitor("103", "Charlie Lee", 40, "Standard"));
        show.addToLine(new Visitor("104", "Diana Wang", 17, "Standard"));
        show.runCycle();

        park.register(ride);
        park.register(show);

        Attraction lookedUp = park.findById("201");
        System.out.println("  Looked up by ID 201: " + (lookedUp == null ? "not found" : lookedUp));

        park.reportSeatsPerAttraction();
        System.out.println("  Distinct visitors admitted across the park: "
                + park.distinctVisitorCount());
    }

    // ===== Part 7: Backup and restore, with error handling =====

    private static void part7Backup() {
        printSection("Part 7 - Backing up and restoring the park");

        ParkManager source = new ParkManager();
        Staff operator = new Staff("101", "Anna Chen", 35, "Ride Operator");

        Ride flume = new Ride("501", "Log Flume", 2);
        flume.assignOperator(operator);
        flume.addToLine(new Visitor("101", "Alice Smith", 24, "Standard"));
        flume.addToLine(new Visitor("102", "Bob Jones", 9, "Fast Pass"));
        flume.recordServed(new Visitor("103", "Charlie Lee", 40, "Standard"));

        Show puppet = new Show("502", "Puppet Show", 2);
        puppet.addToLine(new Visitor("104", "Diana Wang", 17, "Standard"));
        puppet.recordServed(new Visitor("105", "Alice Brown", 30, "Standard"));

        source.register(flume);
        source.register(puppet);

        ParkBackup backup = new ParkBackup();
        String backupFile = "park-backup.txt";
        backup.save(source, backupFile);

        ParkManager restored = backup.load(backupFile);
        System.out.println("  Restored park contents:");
        restored.listAttractions();

        // Compare restored waiting line, history and operator against the source.
        for (Attraction original : source.getAttractions()) {
            Attraction copy = restored.findById(original.getId());
            if (copy != null) {
                String sourceOperator = original.getOperator() == null
                        ? "(none)" : original.getOperator().getDisplayName();
                String restoredOperator = copy.getOperator() == null
                        ? "(none)" : copy.getOperator().getDisplayName();
                System.out.println("  Check " + original.getId() + ": source waiting="
                        + original.waitingCount() + " restored waiting=" + copy.waitingCount()
                        + ", source served=" + original.historyCount()
                        + " restored served=" + copy.historyCount()
                        + ", source operator=" + sourceOperator
                        + " restored operator=" + restoredOperator);
            }
        }

        // Graceful handling: a missing file.
        System.out.println("  -- Trying a missing file --");
        backup.load("missing-backup.txt");

        // Graceful handling: a corrupted line in an otherwise readable file.
        System.out.println("  -- Trying a corrupted file --");
        String badFile = "bad-backup.txt";
        writeBadBackup(badFile);
        backup.load(badFile);
    }

    // ===== Part 8: Concurrent running =====

    private static void part8Concurrent() {
        printSection("Part 8 - Running the park concurrently");

        ParkManager park = new ParkManager();
        Staff operator = new Staff("101", "Anna Chen", 35, "Ride Operator");
        Staff host = new Staff("102", "Ben Lee", 28, "Show Host");

        Ride ghostTrain = new Ride("601", "Ghost Train", 3);
        ghostTrain.assignOperator(operator);
        ghostTrain.addToLine(new Visitor("101", "Alice Smith", 24, "Standard"));
        ghostTrain.addToLine(new Visitor("102", "Bob Jones", 9, "Fast Pass"));
        ghostTrain.addToLine(new Visitor("103", "Charlie Lee", 40, "Standard"));
        ghostTrain.addToLine(new Visitor("104", "Diana Wang", 17, "Standard"));

        Show cabaret = new Show("602", "Cabaret", 3);
        cabaret.assignOperator(host);
        cabaret.addToLine(new Visitor("105", "Alice Brown", 30, "Standard"));
        cabaret.addToLine(new Visitor("106", "Evan Xu", 22, "Fast Pass"));

        park.register(ghostTrain);
        park.register(cabaret);

        ConcurrentParkRunner runner = new ConcurrentParkRunner();
        int parkTotal = runner.runConcurrently(park.getAttractions(), 2);

        System.out.println("  Park-wide total served after concurrent run: " + parkTotal);
    }

    /**
     * Prints a section banner for one demonstration part.
     *
     * @param title section title
     */
    private static void printSection(String title) {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("  " + title);
        System.out.println("==================================================");
    }

    /**
     * Writes a deliberately malformed backup file to demonstrate bad-line
     * handling during restore.
     *
     * @param filePath corrupted file path
     */
    private static void writeBadBackup(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(filePath))) {
            writer.write("ATTR,Bogus,xx");
            writer.newLine();
            writer.write("SHOW,999,Broken Show,two,bad,fields");
            writer.newLine();
        } catch (IOException e) {
            System.out.println("  WARNING: Could not write bad backup: " + e.getMessage());
        }
    }
}
