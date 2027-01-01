import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Calculator class
 * ----------------
 * This class builds the calculator window (GUI) using Java Swing
 * and manages every calculation. It does not calculate by itself:
 * it creates objects of BasicOperations, ScientificOperations,
 * History and UnitConverter and uses their methods.
 *
 * The window has three parts:
 *   - a display at the top, showing the number and the result
 *   - buttons in the middle, like a real calculator
 *   - a history box on the right, showing previous calculations
 */
public class Calculator extends JFrame {

    // Objects of the other classes, created once and reused
    private BasicOperations basic = new BasicOperations();
    private ScientificOperations scientific = new ScientificOperations();
    private History history = new History();
    private UnitConverter converter = new UnitConverter();

    // GUI components
    private JTextField display = new JTextField("0");
    private JTextArea historyArea = new JTextArea();

    // Calculator state: the first number and the chosen operator,
    // remembered until the user presses = or another operator.
    private double firstNumber = 0;
    private String operator = "";
    private boolean startNewNumber = true;

    public Calculator() {
        super("Smart Calculator System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 460);
        setLocationRelativeTo(null); // open in the center of the screen
        setLayout(new BorderLayout(10, 10));

        // Display at the top
        display.setEditable(false);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setFont(new Font("Arial", Font.BOLD, 28));
        add(display, BorderLayout.NORTH);

        // Buttons in the middle, arranged in 6 rows and 5 columns.
        // The labels are kept in an array and a loop creates every
        // button, so we do not write the same code 30 times.
        String[] labels = {
            "C", "⌫", "x²", "√", "x^y",
            "sin", "cos", "tan", "°C→°F", "m→km",
            "7", "8", "9", "/", "kg→g",
            "4", "5", "6", "*", "±",
            "1", "2", "3", "-", "π",
            "0", ".", "=", "+", ""
        };
        JPanel buttonPanel = new JPanel(new GridLayout(6, 5, 5, 5));
        for (String label : labels) {
            if (label.isEmpty()) {
                buttonPanel.add(new JLabel());
                continue;
            }
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.PLAIN, 16));
            // When this button is clicked, handleButton() runs
            // with this button's label.
            button.addActionListener(e -> handleButton(label));
            buttonPanel.add(button);
        }
        add(buttonPanel, BorderLayout.CENTER);

        // History box on the right side of the same window
        JPanel historyPanel = new JPanel(new BorderLayout(5, 5));
        historyPanel.add(new JLabel("History"), BorderLayout.NORTH);
        historyArea.setEditable(false);
        historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);
        JButton clearButton = new JButton("Clear History");
        clearButton.addActionListener(e -> {
            history.clearHistory();
            refreshHistory();
        });
        historyPanel.add(clearButton, BorderLayout.SOUTH);
        add(historyPanel, BorderLayout.EAST);
    }

    // Runs every time any calculator button is clicked.
    // The label tells us which button it was.
    private void handleButton(String label) {
        try {
            if (label.matches("[0-9.]")) {
                inputDigit(label);
            } else if (label.equals("C")) {
                display.setText("0");
                firstNumber = 0;
                operator = "";
                startNewNumber = true;
            } else if (label.equals("⌫")) {
                backspace();
            } else if (label.equals("±")) {
                negate();
            } else if (label.equals("π")) {
                display.setText(format(Math.PI));
                startNewNumber = true;
            } else if (label.equals("+") || label.equals("-")
                    || label.equals("*") || label.equals("/")
                    || label.equals("x^y")) {
                chooseOperator(label.equals("x^y") ? "^" : label);
            } else if (label.equals("=")) {
                calculate();
            } else {
                // x², √, sin, cos, tan and the unit converters:
                // these work on the single number in the display.
                applyUnary(label);
            }
        } catch (IllegalArgumentException e) {
            // Example: division by zero, square root of a negative number.
            display.setText("Error");
            operator = "";
            startNewNumber = true;
        }
    }

    // Adds a digit (or the decimal point) to the display
    private void inputDigit(String digit) {
        String text = display.getText();
        if (startNewNumber || text.equals("0") || text.equals("Error")) {
            display.setText(digit.equals(".") ? "0." : digit);
            startNewNumber = false;
        } else if (!(digit.equals(".") && text.contains("."))) {
            display.setText(text + digit);
        }
    }

    // Removes the last digit from the display
    private void backspace() {
        String text = display.getText();
        if (!startNewNumber && text.length() > 1) {
            display.setText(text.substring(0, text.length() - 1));
        } else {
            display.setText("0");
            startNewNumber = true;
        }
    }

    // Changes the sign of the number in the display (5 becomes -5)
    private void negate() {
        String text = display.getText();
        if (text.startsWith("-")) {
            display.setText(text.substring(1));
        } else if (!text.equals("0") && !text.equals("Error")) {
            display.setText("-" + text);
        }
    }

    // Remembers the first number and the operator.
    // If an operator was already chosen, the pending calculation
    // is finished first, so chains like 2 + 3 + 4 work.
    private void chooseOperator(String newOperator) {
        double current = Double.parseDouble(display.getText());
        if (!operator.isEmpty() && !startNewNumber) {
            double result = compute(firstNumber, current, operator);
            addHistory(format(firstNumber) + " " + operator + " "
                    + format(current) + " = " + format(result));
            firstNumber = result;
            display.setText(format(result));
        } else {
            firstNumber = current;
        }
        operator = newOperator;
        startNewNumber = true;
    }

    // The = button: finishes the pending calculation
    private void calculate() {
        if (operator.isEmpty()) {
            return;
        }
        double secondNumber = Double.parseDouble(display.getText());
        double result = compute(firstNumber, secondNumber, operator);
        addHistory(format(firstNumber) + " " + operator + " "
                + format(secondNumber) + " = " + format(result));
        display.setText(format(result));
        operator = "";
        startNewNumber = true;
    }

    // Calls the correct operation class for a two-number calculation
    private double compute(double a, double b, String op) {
        switch (op) {
            case "+":
                return basic.add(a, b);
            case "-":
                return basic.subtract(a, b);
            case "*":
                return basic.multiply(a, b);
            case "/":
                return basic.divide(a, b);
            case "^":
                return scientific.power(a, b);
            default:
                return b;
        }
    }

    // Operations that need only the number in the display:
    // square, square root, sin, cos, tan and unit conversions.
    private void applyUnary(String label) {
        double value = Double.parseDouble(display.getText());
        double result;
        String record;
        switch (label) {
            case "x²":
                result = scientific.square(value);
                record = "square(" + format(value) + ") = " + format(result);
                break;
            case "√":
                result = scientific.squareRoot(value);
                record = "sqrt(" + format(value) + ") = " + format(result);
                break;
            case "sin":
                result = scientific.sin(value);
                record = "sin(" + format(value) + ") = " + format(result);
                break;
            case "cos":
                result = scientific.cos(value);
                record = "cos(" + format(value) + ") = " + format(result);
                break;
            case "tan":
                result = scientific.tan(value);
                record = "tan(" + format(value) + ") = " + format(result);
                break;
            case "°C→°F":
                result = converter.celsiusToFahrenheit(value);
                record = format(value) + " C = " + format(result) + " F";
                break;
            case "m→km":
                result = converter.meterToKilometer(value);
                record = format(value) + " m = " + format(result) + " km";
                break;
            case "kg→g":
                result = converter.kgToGram(value);
                record = format(value) + " kg = " + format(result) + " g";
                break;
            default:
                return;
        }
        display.setText(format(result));
        startNewNumber = true;
        addHistory(record);
    }

    // Saves one calculation in the history and refreshes the box
    private void addHistory(String record) {
        history.addRecord(record);
        refreshHistory();
    }

    // Shows all history records in the history box, with serial numbers
    private void refreshHistory() {
        StringBuilder text = new StringBuilder();
        int serial = 1;
        for (String record : history.getRecords()) {
            text.append(serial++).append(". ").append(record).append("\n");
        }
        historyArea.setText(text.toString());
    }

    // Shows whole numbers without a decimal point (15 instead of 15.0)
    // and other numbers with up to 4 decimal places (0.5, 3.3333).
    private String format(double number) {
        if (number == Math.rint(number)) {
            return String.format("%.0f", number);
        }
        String text = String.format("%.4f", number);
        while (text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
        }
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }
}
