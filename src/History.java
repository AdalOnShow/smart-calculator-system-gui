import java.util.ArrayList;

/**
 * History class
 * -------------
 * This class stores every calculation the user performs.
 * The records are kept in an ArrayList of Strings, for example:
 * "10 + 5 = 15". The user can view all previous calculations
 * or clear the whole history.
 */
public class History {

    // List that holds one String for each calculation
    private ArrayList<String> records = new ArrayList<>();

    // Adds one calculation record to the history
    public void addRecord(String record) {
        records.add(record);
    }

    // Shows all previous calculations, one by one with a serial number
    public void showHistory() {
        if (records.isEmpty()) {
            System.out.println("No calculations yet.");
            return;
        }
        System.out.println("----- Calculation History -----");
        for (int i = 0; i < records.size(); i++) {
            System.out.println((i + 1) + ". " + records.get(i));
        }
    }

    // Returns all records, so the GUI can show them in the history box
    public ArrayList<String> getRecords() {
        return records;
    }

    // Removes all records from the history
    public void clearHistory() {
        records.clear();
        System.out.println("History cleared.");
    }
}
