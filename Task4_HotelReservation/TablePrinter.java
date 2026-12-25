
import java.util.List;

/**
 * Prints reusable, fixed-width console tables.
 */
public class TablePrinter {

    // Prints a table with headers, column widths, and rows.
    public static void printTable(
            String[] headers, int[] widths, List<String[]> rows) {

        if (headers.length != widths.length) {
            throw new IllegalArgumentException(
                    "Each column needs a width.");
        }

        if (rows.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        printBorder(widths);
        printRow(headers, widths);
        printBorder(widths);

        for (String[] row : rows) {
            printRow(row, widths);
        }

        printBorder(widths);
    }

    // Prints a horizontal border for the supplied column widths.
    private static void printBorder(int[] widths) {
        StringBuilder border = new StringBuilder("+");

        for (int width : widths) {
            for (int i = 0; i < width + 2; i++) {
                border.append('-');
            }
            border.append('+');
        }

        System.out.println(border);
    }

    // Prints one row and clips text to keep the table aligned.
    private static void printRow(String[] values, int[] widths) {
        System.out.print("|");

        for (int i = 0; i < widths.length; i++) {
            String value = i < values.length && values[i] != null
                    ? values[i] : "";

            value = value.replace('\n', ' ').replace('\r', ' ');

            if (value.length() > widths[i]) {
                value = value.substring(0, widths[i]);
            }

            System.out.printf(" %-"+ widths[i] + "s |", value);
        }

        System.out.println();
    }
}
