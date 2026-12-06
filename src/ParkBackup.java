import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Backs up the park's data to a comma-separated text file and restores it on
 * restart. One record is stored per line. Missing, unreadable or malformed
 * records are reported gracefully instead of crashing the program. File
 * resources are closed automatically with try-with-resources.
 */
public class ParkBackup {

    /** Record type label for an attraction line. */
    private static final String ATTR = "ATTR";

    /** Record type label for a waiting visitor line. */
    private static final String QUEUE = "QUEUE";

    /** Record type label for a served visitor line. */
    private static final String HIST = "HIST";

    /**
     * Writes all attractions, their operators, waiting visitors and served
     * visitors to one text file.
     *
     * @param park     park to back up
     * @param filePath destination file path
     */
    public void save(ParkManager park, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Attraction attraction : park.getAttractions()) {
                Staff operator = attraction.getOperator();
                String opId = operator == null ? "" : operator.getId();
                String opName = operator == null ? "" : operator.getName();
                String opAge = operator == null ? "" : String.valueOf(operator.getAge());
                String opRole = operator == null ? "" : operator.getRole();

                writer.write(ATTR + "," + attraction.getKind() + "," + attraction.getId()
                        + "," + attraction.getName() + "," + attraction.getBatchSize()
                        + "," + opId + "," + opName + "," + opAge + "," + opRole);
                writer.newLine();

                for (Visitor visitor : attraction.getWaitingLine()) {
                    writeVisitorLine(writer, QUEUE, attraction.getId(), visitor);
                }
                for (Visitor visitor : attraction.getHistory()) {
                    writeVisitorLine(writer, HIST, attraction.getId(), visitor);
                }
            }
            System.out.println("  Backup saved to " + filePath + ".");
        } catch (IOException e) {
            System.out.println("  WARNING: Could not save backup: " + e.getMessage());
        }
    }

    /**
     * Loads a previously saved park from the file into a fresh ParkManager.
     * A missing file or a bad line is reported and the rest of the data is
     * still restored.
     *
     * @param filePath source backup file path
     * @return restored park (may be empty if the file could not be read)
     */
    public ParkManager load(String filePath) {
        ParkManager park = new ParkManager();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("  WARNING: Backup file not found: " + filePath + ".");
            return park;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                try {
                    if (parts[0].equals(ATTR)) {
                        restoreAttraction(parts, park);
                    } else if (parts[0].equals(QUEUE)) {
                        restoreQueue(parts, park);
                    } else if (parts[0].equals(HIST)) {
                        restoreHistory(parts, park);
                    } else {
                        System.out.println("  WARNING: Unknown record type skipped: " + parts[0]);
                    }
                } catch (RuntimeException e) {
                    System.out.println("  WARNING: Malformed line skipped: " + e.getMessage());
                }
            }
            System.out.println("  Backup restored from " + filePath + ".");
        } catch (IOException e) {
            System.out.println("  WARNING: Could not read backup: " + e.getMessage());
        }
        return park;
    }

    /**
     * Writes one visitor record (waiting or history) to the file.
     *
     * @param writer       destination writer
     * @param recordType   QUEUE or HIST
     * @param attractionId owning attraction ID
     * @param visitor      visitor to write
     * @throws IOException if writing fails
     */
    private void writeVisitorLine(BufferedWriter writer, String recordType,
                                   String attractionId, Visitor visitor) throws IOException {
        writer.write(recordType + "," + attractionId + "," + visitor.getId() + ","
                + visitor.getName() + "," + visitor.getAge() + "," + visitor.getTicketType());
        writer.newLine();
    }

    /**
     * Rebuilds an attraction from an ATTR record and registers it.
     *
     * @param parts split record fields
     * @param park  destination park
     */
    private void restoreAttraction(String[] parts, ParkManager park) {
        requireLength(parts, 9);
        String kind = parts[1];
        String id = parts[2];
        String name = parts[3];
        int batchSize = Integer.parseInt(parts[4]);

        Attraction attraction;
        if (kind.equals("Ride")) {
            attraction = new Ride(id, name, batchSize);
        } else if (kind.equals("Show")) {
            attraction = new Show(id, name, batchSize);
        } else {
            throw new IllegalArgumentException("Unknown attraction kind: " + kind);
        }
        park.register(attraction);

        String opId = parts[5];
        if (!opId.isEmpty()) {
            String opName = parts[6];
            int opAge = Integer.parseInt(parts[7]);
            String opRole = parts[8];
            attraction.restoreOperator(new Staff(opId, opName, opAge, opRole));
        }
    }

    /**
     * Rebuilds a waiting visitor from a QUEUE record.
     *
     * @param parts split record fields
     * @param park  destination park
     */
    private void restoreQueue(String[] parts, ParkManager park) {
        requireLength(parts, 6);
        Attraction attraction = park.findById(parts[1]);
        if (attraction == null) {
            throw new IllegalArgumentException("Attraction not found: " + parts[1]);
        }
        attraction.restoreToLine(buildVisitor(parts));
    }

    /**
     * Rebuilds a served visitor from a HIST record.
     *
     * @param parts split record fields
     * @param park  destination park
     */
    private void restoreHistory(String[] parts, ParkManager park) {
        requireLength(parts, 6);
        Attraction attraction = park.findById(parts[1]);
        if (attraction == null) {
            throw new IllegalArgumentException("Attraction not found: " + parts[1]);
        }
        attraction.restoreServed(buildVisitor(parts));
    }

    /**
     * Builds a visitor from visitor fields in a QUEUE/HIST record.
     *
     * @param parts split record fields
     * @return rebuilt visitor
     */
    private Visitor buildVisitor(String[] parts) {
        String id = parts[2];
        String name = parts[3];
        int age = Integer.parseInt(parts[4]);
        String ticketType = parts[5];
        return new Visitor(id, name, age, ticketType);
    }

    /**
     * Checks that a record has at least the expected number of fields.
     *
     * @param parts  split fields
     * @param expected expected field count
     */
    private void requireLength(String[] parts, int expected) {
        if (parts.length < expected) {
            throw new IllegalArgumentException("Expected " + expected + " fields, got " + parts.length);
        }
    }
}
