
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * Saves and loads guest records in guests.txt.
 */
public class GuestPersistence {
    private static final Path FILE_PATH = Paths.get("guests.txt");

    // Saves every guest record to the file.
    public static void saveGuests(Hotel hotel) {
        try (BufferedWriter writer = Files.newBufferedWriter(
                FILE_PATH, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            for (Guest guest : hotel.getAllGuestsSorted()) {
                String line = String.join("|",
                        guest.getGuestId(),
                        guest.getName(),
                        guest.getPhone(),
                        guest.getEmail(),
                        guest.getAddress(),
                        String.valueOf(guest.getNumberOfGuests()));

                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println(
                    "Warning: Could not save guests: "
                    + e.getMessage());
        }
    }

    // Loads guest records and skips malformed lines.
    public static void loadGuests(Hotel hotel) {
        if (!Files.exists(FILE_PATH)) {
            return;
        }

        int loaded = 0;
        int skipped = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                FILE_PATH, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    String[] fields = line.split("\\|", -1);

                    if (fields.length != 6) {
                        throw new IllegalArgumentException(
                                "Incorrect number of fields.");
                    }

                    Guest guest = new Guest(
                            fields[0],
                            fields[1],
                            fields[2],
                            fields[3],
                            fields[4],
                            Integer.parseInt(fields[5]));

                    hotel.addLoadedGuest(guest);
                    loaded++;
                } catch (RuntimeException e) {
                    skipped++;
                }
            }
        } catch (IOException e) {
            System.out.println(
                    "Warning: Could not load guests: "
                    + e.getMessage());
        }

        if (loaded > 0) {
            System.out.println("Loaded " + loaded + " guest record(s).");
        }

        if (skipped > 0) {
            System.out.println("Warning: Skipped " + skipped
                    + " invalid guest record(s).");
        }
    }
}
