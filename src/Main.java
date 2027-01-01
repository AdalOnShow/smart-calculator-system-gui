import javax.swing.SwingUtilities;

/**
 * Main class
 * ----------
 * Starting point of the Smart Calculator System.
 * It only opens the calculator window. All the work is done
 * by the Calculator class.
 */
public class Main {

    public static void main(String[] args) {
        // Swing windows should be created on the Event Dispatch Thread,
        // so we use invokeLater() to open the window safely.
        SwingUtilities.invokeLater(() -> {
            Calculator calculator = new Calculator();
            calculator.setVisible(true);
        });
    }
}
