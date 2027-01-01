import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Calculator class
 * ----------------
 * This class builds the calculator window (GUI) using Java Swing
 * and manages every calculation. It does not calculate by itself:
 * it creates objects of BasicOperations, ScientificOperations,
 * History and UnitConverter and uses their methods.
 *
 * The window has two tabs at the top:
 *   - Calculator tab: display and buttons, like a real calculator
 *   - History tab: previous calculations and a Clear History button
 * Clicking a tab shows that tab's panel.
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
        // Fixed calculator size: 430 wide, 580 tall, like a real
        // calculator. setResizable(false) keeps it perfect.
        setSize(430, 580);
        setResizable(false);
        setLocationRelativeTo(null); // open in the center of the screen

        // ---- Calculator tab ----
        JPanel calculatorPanel = new JPanel(new BorderLayout(8, 8));
        calculatorPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        calculatorPanel.setBackground(new Color(245, 245, 245));

        // Display at the top of the calculator
        display.setEditable(false);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setFont(new Font("Arial", Font.BOLD, 36));
        display.setPreferredSize(new Dimension(0, 70));
        display.setBackground(Color.WHITE);
        calculatorPanel.add(display, BorderLayout.NORTH);

        // Buttons below the display, 6 rows and 5 columns.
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
        JPanel buttonPanel = new JPanel(new GridLayout(6, 5, 6, 6));
        buttonPanel.setBackground(new Color(245, 245, 245));
        for (String label : labels) {
            if (label.isEmpty()) {
                buttonPanel.add(new JLabel());
                continue;
            }
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.BOLD, 16));
            button.setFocusPainted(false);
            // Colors like a real calculator: orange for = and the
            // operators, light gray for the other special buttons,
            // white for digits.
            if (label.equals("=") || label.equals("+") || label.equals("-")
                    || label.equals("*") || label.equals("/")) {
                button.setBackground(new Color(255, 149, 0));
                button.setForeground(Color.WHITE);
            } else if (!label.matches("[0-9.]")) {
                button.setBackground(new Color(220, 220, 220));
            } else {
                button.setBackground(Color.WHITE);
            }
            // When this button is clicked, handleButton() runs
            // with this button's label.
            button.addActionListener(e -> handleButton(label));
            buttonPanel.add(button);
        }
        calculatorPanel.add(buttonPanel, BorderLayout.CENTER);

        // ---- History tab ----
        JPanel historyPanel = new JPanel(new BorderLayout(8, 8));
        historyPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Arial", Font.PLAIN, 16));
        historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);
        JButton clearButton = new JButton("Clear History");
        clearButton.setFont(new Font("Arial", Font.BOLD, 15));
        clearButton.addActionListener(e -> {
            history.clearHistory();
            refreshHistory();
        });
        historyPanel.add(clearButton, BorderLayout.SOUTH);

        // Tab bar at the top of the window. The calculator shows
        // first; clicking History shows the history panel.
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 15));
        tabs.addTab("Calculator", calculatorPanel);
        tabs.addTab("History", historyPanel);
        add(tabs);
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
