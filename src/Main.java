import javax.swing.SwingUtilities;

/**
 * Main class
 * ----------
 * This is the starting point of the Smart Calculator System.
 *
 * Why this class exists:
 * Every Java program needs one main() method where execution
 * begins. We keep this class as small as possible: it does not
 * contain any calculation or window-building code. Its only job
 * is to create the Calculator window and show it on the screen.
 * All the real work (the GUI, the buttons, the calculations)
 * lives in the Calculator class and the operation classes.
 *
 * How it works:
 * SwingUtilities.invokeLater() schedules the window creation on
 * the Event Dispatch Thread. This is the thread that Swing uses
 * for all GUI work, such as drawing components and responding
 * to button clicks. Creating the window on this thread is the
 * safe and recommended way to start a Swing application, because
 * it prevents threading problems with the user interface.
 */
public class Main {

    /**
     * The main method. The Java Virtual Machine calls this method
     * first when the program starts.
     *
     * Inside, a Calculator object is created. Because Calculator
     * extends JFrame, the object itself is the window. Calling
     * setVisible(true) makes the window appear on the screen.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Calculator calculator = new Calculator();
            calculator.setVisible(true);
        });
    }
}
