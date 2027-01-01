import java.util.ArrayList;

/**
 * History class
 * -------------
 * This class stores the previous calculations of the calculator,
 * so the user can see them in the History tab and clear them
 * when needed.
 *
 * Why ArrayList is used:
 * We do not know in advance how many calculations the user will
 * do. A normal array has a fixed size, but an ArrayList grows
 * automatically every time a new record is added. That makes it
 * the right choice for a history that can hold any number of
 * calculations.
 *
 * Each record is stored as one String, for example
 * "20 + 30 = 50". Storing the finished text keeps this class
 * simple: it does not need to know how the calculation was done,
 * it only remembers and returns the records.
 */
public class History {

    // The list that holds every calculation record, in order.
    private ArrayList<String> records = new ArrayList<>();

    /**
     * Adds one calculation record to the history.
     * The Calculator class calls this after every calculation,
     * conversion and number-system conversion.
     */
    public void addRecord(String record) {
        records.add(record);
    }

    /**
     * Returns all the records. The GUI uses this list to show
     * the history in the History tab with serial numbers.
     */
    public ArrayList<String> getRecords() {
        return records;
    }

    /**
     * Prints all the records in the console with serial numbers,
     * or a message if the history is empty. This is useful for
     * testing the class without the GUI.
     */
    public void showHistory() {
        if (records.isEmpty()) {
            System.out.println("No calculations yet.");
            return;
        }
        int serial = 1;
        for (String record : records) {
            System.out.println(serial++ + ". " + record);
        }
    }

    /**
     * Removes every record from the history. The Clear History
     * button in the History tab calls this method.
     */
    public void clearHistory() {
        records.clear();
    }
}
