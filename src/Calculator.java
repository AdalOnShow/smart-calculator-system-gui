import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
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
 * The window has three tabs at the top:
 *   - Calculator tab: expression line, display and buttons,
 *     like a real smart calculator. The keyboard also works.
 *   - Converter tab: unit conversion and number system conversion
 *     (decimal to binary, octal and hexadecimal).
 *   - History tab: previous calculations and a Clear History button.
 * A Dark button switches the whole window to a dark theme.
 */
public class Calculator extends JFrame {

    // Objects of the other classes, created once and reused
    private BasicOperations basic = new BasicOperations();
    private ScientificOperations scientific = new ScientificOperations();
    private History history = new History();
    private UnitConverter converter = new UnitConverter();

    // GUI components
    private JLabel preview = new JLabel(" ");
    private JTextField display = new JTextField("0");
    private JTextArea historyArea = new JTextArea();
    private ArrayList<JButton> allButtons = new ArrayList<>();
    private ArrayList<JPanel> allPanels = new ArrayList<>();
    private ArrayList<JTextField> allFields = new ArrayList<>();
    private ArrayList<JLabel> resultLabels = new ArrayList<>();
    private boolean darkMode = false;

    // Calculator state: the first number and the chosen operator,
    // remembered until the user presses = or another operator.
    // lastAnswer is remembered for the Ans button.
    private double firstNumber = 0;
    private String operator = "";
    private boolean startNewNumber = true;
    private double lastAnswer = 0;
    // The number being typed right now. The display shows the
    // whole expression, so the current number is kept separately.
    private String current = "0";

    public Calculator() {
        super("Smart Calculator System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Fixed calculator size: 430 wide, 640 tall, like a real
        // calculator. setResizable(false) keeps it perfect.
        setSize(430, 640);
        setResizable(false);
        setLocationRelativeTo(null); // open in the center of the screen

        // Three tabs at the top of the window
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 15));
        tabs.addTab("Calculator", buildCalculatorPanel());
        tabs.addTab("Converter", buildConverterPanel());
        tabs.addTab("History", buildHistoryPanel());
        add(tabs);
        applyTheme();

        setupKeyboard();
    }

    // Builds the Calculator tab: expression line, display, buttons
    private JPanel buildCalculatorPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        allPanels.add(panel);

        // Top part, like a smart calculator: the big display shows
        // the whole expression being typed (20 + 30), and below it
        // a faded preview shows the result (= 50) before = is pressed.
        JPanel topPanel = new JPanel(new BorderLayout());
        allPanels.add(topPanel);
        display.setEditable(false);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setFont(new Font("Arial", Font.BOLD, 36));
        display.setPreferredSize(new Dimension(0, 65));
        topPanel.add(display, BorderLayout.CENTER);
        preview.setHorizontalAlignment(SwingConstants.RIGHT);
        preview.setFont(new Font("Arial", Font.PLAIN, 20));
        preview.setForeground(Color.GRAY);
        topPanel.add(preview, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        // Buttons below the display, 7 rows and 5 columns.
        // The labels are kept in an array and a loop creates every
        // button, so we do not write the same code 35 times.
        String[] labels = {
            "C", "⌫", "%", "x!", "1/x",
            "x²", "√", "x^y", "log", "ln",
            "sin", "cos", "tan", "±", "π",
            "7", "8", "9", "/", "e",
            "4", "5", "6", "*", "Dark",
            "1", "2", "3", "-", "Ans",
            "0", "00", ".", "=", "+"
        };
        JPanel buttonPanel = new JPanel(new GridLayout(7, 5, 6, 6));
        allPanels.add(buttonPanel);
        for (String label : labels) {
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.BOLD, 15));
            button.setFocusPainted(false);
            allButtons.add(button);
            // When this button is clicked, handleButton() runs
            // with this button's label.
            button.addActionListener(e -> handleButton(label));
            buttonPanel.add(button);
        }
        panel.add(buttonPanel, BorderLayout.CENTER);
        applyTheme();
        return panel;
    }

    // Builds the Converter tab: unit conversion on top,
    // number system conversion below it. It uses the same style
    // as the main calculator page: same background, big clear
    // input boxes, orange Convert buttons and result boxes.
    private JPanel buildConverterPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        allPanels.add(panel);

        // ---- Unit conversion section ----
        JPanel unitPanel = new JPanel(new GridLayout(5, 1, 8, 8));
        allPanels.add(unitPanel);
        JLabel unitTitle = new JLabel("Unit Converter");
        unitTitle.setFont(new Font("Arial", Font.BOLD, 20));
        unitPanel.add(unitTitle);
        JTextField unitInput = new JTextField();
        unitInput.setFont(new Font("Arial", Font.BOLD, 20));
        unitInput.setHorizontalAlignment(SwingConstants.RIGHT);
        allFields.add(unitInput);
        unitPanel.add(unitInput);
        String[] unitChoices = {
            "Celsius to Fahrenheit", "Meter to Kilometer", "KG to Gram"
        };
        JComboBox<String> unitCombo = new JComboBox<>(unitChoices);
        unitCombo.setFont(new Font("Arial", Font.PLAIN, 16));
        unitPanel.add(unitCombo);
        JLabel unitResult = new JLabel("Result: ");
        unitResult.setFont(new Font("Arial", Font.BOLD, 18));
        unitResult.setOpaque(true);
        unitResult.setBorder(new EmptyBorder(8, 10, 8, 10));
        resultLabels.add(unitResult);
        JButton unitButton = new JButton("Convert");
        unitButton.setFont(new Font("Arial", Font.BOLD, 17));
        unitButton.setFocusPainted(false);
        allButtons.add(unitButton);
        unitButton.addActionListener(e -> {
            try {
                double value = Double.parseDouble(unitInput.getText());
                double result;
                String record;
                if (unitCombo.getSelectedIndex() == 0) {
                    result = converter.celsiusToFahrenheit(value);
                    record = format(value) + " C = " + format(result) + " F";
                } else if (unitCombo.getSelectedIndex() == 1) {
                    result = converter.meterToKilometer(value);
                    record = format(value) + " m = " + format(result) + " km";
                } else {
                    result = converter.kgToGram(value);
                    record = format(value) + " kg = " + format(result) + " g";
                }
                unitResult.setText("Result: " + format(result));
                addHistory(record);
            } catch (NumberFormatException ex) {
                unitResult.setText("Result: enter a number first");
            }
        });
        unitPanel.add(unitButton);
        unitPanel.add(unitResult);
        panel.add(unitPanel);

        // ---- Number system section ----
        // Decimal to binary, octal and hexadecimal. Java's
        // Integer class has ready methods for this.
        JPanel numberPanel = new JPanel(new GridLayout(5, 1, 8, 8));
        allPanels.add(numberPanel);
        JLabel numberTitle = new JLabel("Number System (from Decimal)");
        numberTitle.setFont(new Font("Arial", Font.BOLD, 20));
        numberPanel.add(numberTitle);
        JTextField numberInput = new JTextField();
        numberInput.setFont(new Font("Arial", Font.BOLD, 20));
        numberInput.setHorizontalAlignment(SwingConstants.RIGHT);
        allFields.add(numberInput);
        numberPanel.add(numberInput);
        JLabel numberHint = new JLabel("Enter a whole decimal number, "
                + "for example 10");
        numberHint.setFont(new Font("Arial", Font.PLAIN, 14));
        numberPanel.add(numberHint);
        JLabel numberResult = new JLabel("<html>Binary: <br>Octal: "
                + "<br>Hexadecimal: </html>");
        numberResult.setFont(new Font("Arial", Font.BOLD, 16));
        numberResult.setOpaque(true);
        numberResult.setBorder(new EmptyBorder(8, 10, 8, 10));
        resultLabels.add(numberResult);
        JButton numberButton = new JButton("Convert");
        numberButton.setFont(new Font("Arial", Font.BOLD, 17));
        numberButton.setFocusPainted(false);
        allButtons.add(numberButton);
        numberButton.addActionListener(e -> {
            try {
                int value = Integer.parseInt(numberInput.getText().trim());
                String binary = Integer.toBinaryString(value);
                String octal = Integer.toOctalString(value);
                String hex = Integer.toHexString(value).toUpperCase();
                numberResult.setText("<html>Binary: " + binary
                        + "<br>Octal: " + octal
                        + "<br>Hexadecimal: " + hex + "</html>");
                addHistory(value + " in binary = " + binary);
            } catch (NumberFormatException ex) {
                numberResult.setText("Enter a whole decimal number first");
            }
        });
        numberPanel.add(numberButton);
        numberPanel.add(numberResult);
        panel.add(numberPanel);
        return panel;
    }

    // Builds the History tab: the list and a Clear History button
    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        allPanels.add(panel);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Arial", Font.PLAIN, 16));
        panel.add(new JScrollPane(historyArea), BorderLayout.CENTER);
        JButton clearButton = new JButton("Clear History");
        clearButton.setFont(new Font("Arial", Font.BOLD, 15));
        clearButton.addActionListener(e -> {
            history.clearHistory();
            refreshHistory();
        });
        panel.add(clearButton, BorderLayout.SOUTH);
        return panel;
    }

    // Keyboard support: digits, +, -, *, /, Enter for =, Esc for C
    // and Backspace work from the keyboard, not only the mouse.
    private void setupKeyboard() {
        JComponent root = getRootPane();
        String keys = "0123456789.+-*/=%";
        for (char key : keys.toCharArray()) {
            String label = String.valueOf(key);
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(key), label);
            root.getActionMap().put(label, new AbstractAction() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    handleButton(label);
                }
            });
        }
        bindKey(KeyEvent.VK_ENTER, "=");
        bindKey(KeyEvent.VK_ESCAPE, "C");
        bindKey(KeyEvent.VK_BACK_SPACE, "⌫");
    }

    // Connects one special keyboard key to a calculator button
    private void bindKey(int keyCode, String label) {
        JComponent root = getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyCode, 0), label);
        root.getActionMap().put(label, new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleButton(label);
            }
        });
    }

    // Colors the whole window light or dark, like a real calculator:
    // orange for = and the operators, gray for special buttons,
    // white (or dark gray) for digits.
    private void applyTheme() {
        Color background = darkMode ? new Color(35, 35, 35)
                : new Color(245, 245, 245);
        Color digitColor = darkMode ? new Color(60, 60, 60) : Color.WHITE;
        Color specialColor = darkMode ? new Color(80, 80, 80)
                : new Color(220, 220, 220);
        Color textColor = darkMode ? Color.WHITE : Color.BLACK;
        for (JPanel panel : allPanels) {
            panel.setBackground(background);
            for (Component component : panel.getComponents()) {
                component.setForeground(textColor);
            }
        }
        display.setBackground(digitColor);
        display.setForeground(textColor);
        preview.setForeground(Color.GRAY);
        for (JTextField field : allFields) {
            field.setBackground(digitColor);
            field.setForeground(textColor);
            field.setCaretColor(textColor);
        }
        for (JLabel label : resultLabels) {
            label.setBackground(digitColor);
            label.setForeground(textColor);
        }
        historyArea.setBackground(digitColor);
        historyArea.setForeground(textColor);
        for (JButton button : allButtons) {
            String label = button.getText();
            if (label.equals("=") || label.equals("+") || label.equals("-")
                    || label.equals("*") || label.equals("/")
                    || label.equals("Convert")) {
                button.setBackground(new Color(255, 149, 0));
                button.setForeground(Color.WHITE);
            } else if (label.matches("[0-9.]|00")) {
                button.setBackground(digitColor);
                button.setForeground(textColor);
            } else {
                button.setBackground(specialColor);
                button.setForeground(textColor);
            }
        }
    }

    // Runs every time any calculator button is clicked.
    // The label tells us which button it was.
    private void handleButton(String label) {
        try {
            if (label.matches("[0-9.]|00")) {
                inputDigit(label);
            } else if (label.equals("C")) {
                current = "0";
                firstNumber = 0;
                operator = "";
                startNewNumber = true;
                refreshDisplay();
            } else if (label.equals("⌫")) {
                backspace();
            } else if (label.equals("±")) {
                negate();
            } else if (label.equals("π")) {
                current = format(Math.PI);
                startNewNumber = false;
                refreshDisplay();
            } else if (label.equals("e")) {
                current = format(Math.E);
                startNewNumber = false;
                refreshDisplay();
            } else if (label.equals("Ans")) {
                current = format(lastAnswer);
                startNewNumber = false;
                refreshDisplay();
            } else if (label.equals("Dark")) {
                darkMode = !darkMode;
                applyTheme();
            } else if (label.equals("+") || label.equals("-")
                    || label.equals("*") || label.equals("/")
                    || label.equals("x^y")) {
                chooseOperator(label.equals("x^y") ? "^" : label);
            } else if (label.equals("=")) {
                calculate();
            } else {
                // %, x!, 1/x, x², √, log, ln, sin, cos, tan:
                // these work on the single number in the display.
                applyUnary(label);
            }
        } catch (IllegalArgumentException e) {
            // Example: division by zero, square root of a negative number.
            current = "0";
            operator = "";
            startNewNumber = true;
            display.setText("Error");
            preview.setText(" ");
        }
    }

    // Draws the display like a smart calculator. The big line
    // shows the expression being typed (20, then 20 +, then
    // 20 + 30) and the faded line below previews the result
    // (= 50) before the = button is pressed.
    private void refreshDisplay() {
        if (operator.isEmpty()) {
            display.setText(current);
            preview.setText(" ");
        } else if (startNewNumber) {
            display.setText(format(firstNumber) + " " + operator);
            preview.setText(" ");
        } else {
            display.setText(format(firstNumber) + " " + operator
                    + " " + current);
            try {
                double result = compute(firstNumber,
                        Double.parseDouble(current), operator);
                preview.setText("= " + format(result));
            } catch (IllegalArgumentException e) {
                preview.setText(" ");
            }
        }
    }

    // Adds a digit (or the decimal point) to the current number
    private void inputDigit(String digit) {
        if (startNewNumber || current.equals("0")) {
            current = digit.equals(".") ? "0." : digit;
            startNewNumber = false;
        } else if (!(digit.equals(".") && current.contains("."))) {
            current = current + digit;
        }
        refreshDisplay();
    }

    // Removes the last digit. If an operator was just pressed,
    // backspace removes the operator instead, like a smart calculator.
    private void backspace() {
        if (startNewNumber && !operator.isEmpty()) {
            operator = "";
            current = format(firstNumber);
            startNewNumber = false;
        } else if (!startNewNumber && current.length() > 1) {
            current = current.substring(0, current.length() - 1);
        } else {
            current = "0";
            startNewNumber = true;
        }
        refreshDisplay();
    }

    // Changes the sign of the current number (5 becomes -5)
    private void negate() {
        if (current.startsWith("-")) {
            current = current.substring(1);
        } else if (!current.equals("0")) {
            current = "-" + current;
        }
        refreshDisplay();
    }

    // Remembers the first number and the operator. The display
    // keeps showing them (20 +) while the second number is typed.
    // If an operator was already chosen, the pending calculation
    // is finished first, so chains like 2 + 3 + 4 work.
    private void chooseOperator(String newOperator) {
        double value = Double.parseDouble(current);
        if (!operator.isEmpty() && !startNewNumber) {
            double result = compute(firstNumber, value, operator);
            addHistory(format(firstNumber) + " " + operator + " "
                    + format(value) + " = " + format(result));
            firstNumber = result;
            lastAnswer = result;
        } else if (operator.isEmpty()) {
            firstNumber = value;
        }
        operator = newOperator;
        startNewNumber = true;
        refreshDisplay();
    }

    // The = button: the expression disappears and the result
    // moves up to the big display, like a smart calculator.
    private void calculate() {
        if (operator.isEmpty() || startNewNumber) {
            return;
        }
        double secondNumber = Double.parseDouble(current);
        double result = compute(firstNumber, secondNumber, operator);
        addHistory(format(firstNumber) + " " + operator + " "
                + format(secondNumber) + " = " + format(result));
        current = format(result);
        lastAnswer = result;
        operator = "";
        startNewNumber = true;
        refreshDisplay();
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
    // percent, factorial, reciprocal, square, square root,
    // log, ln, sin, cos and tan.
    private void applyUnary(String label) {
        double value = Double.parseDouble(current);
        double result;
        String record;
        switch (label) {
            case "%":
                result = scientific.percent(value);
                record = format(value) + "% = " + format(result);
                break;
            case "x!":
                result = scientific.factorial(value);
                record = format(value) + "! = " + format(result);
                break;
            case "1/x":
                result = scientific.reciprocal(value);
                record = "1/" + format(value) + " = " + format(result);
                break;
            case "x²":
                result = scientific.square(value);
                record = "square(" + format(value) + ") = " + format(result);
                break;
            case "√":
                result = scientific.squareRoot(value);
                record = "sqrt(" + format(value) + ") = " + format(result);
                break;
            case "log":
                result = scientific.log(value);
                record = "log(" + format(value) + ") = " + format(result);
                break;
            case "ln":
                result = scientific.ln(value);
                record = "ln(" + format(value) + ") = " + format(result);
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
            default:
                return;
        }
        current = format(result);
        lastAnswer = result;
        startNewNumber = false;
        addHistory(record);
        refreshDisplay();
        if (operator.isEmpty()) {
            preview.setText(record);
        }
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
