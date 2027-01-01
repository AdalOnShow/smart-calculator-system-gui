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
 * This is the main class of the Smart Calculator System. It has
 * two responsibilities:
 *
 * 1. Building the graphical user interface (GUI) with Java Swing.
 *    The window has three tabs at the top:
 *      - Calculator tab: a smart-calculator display and buttons.
 *        The big line shows the whole expression being typed,
 *        even a long chain like 1 + 2 + 3 + 4 + 5, and the faded
 *        line below previews the result before = is pressed.
 *        The keyboard also works for digits and operators.
 *      - Converter tab: inside it, two sub-tabs, Unit Converter
 *        and Number System, so more converters can be added
 *        later as new sub-tabs.
 *      - History tab: previous calculations in big text, with a
 *        Clear History button.
 *    A Dark button switches the whole window between light and
 *    dark themes.
 *
 * 2. Managing every calculation. This class does not calculate
 *    by itself. It creates one object of each operation class
 *    (BasicOperations, ScientificOperations, History and
 *    UnitConverter) and calls their methods. This separation of
 *    responsibilities is the design the project requirement asks
 *    for: the GUI manages input and display, the operation
 *    classes do the mathematics.
 *
 * How the calculator state works:
 * While the user types, the class remembers the number being
 * typed (current), the running result of the chain so far
 * (firstNumber), the pending operator (operator), and every
 * number and operator pressed (expressionParts), so the full
 * expression stays visible until = is pressed. The last result
 * is also remembered for the Ans button.
 *
 * Why Swing:
 * Swing is Java's built-in GUI library. It needs no extra
 * installation or setup, which keeps the project simple to run
 * on any computer that has Java.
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
    // Every number and operator pressed so far, in order, so the
    // whole chain (1 + 2 + 3 + 4 + 5) stays on the display
    // until = is pressed.
    private ArrayList<String> expressionParts = new ArrayList<>();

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
        tabs.setFont(new Font("Arial", Font.BOLD, 18));
        tabs.addTab("Calculator", buildCalculatorPanel());
        tabs.addTab("Converter", buildConverterPanel());
        tabs.addTab("History", buildHistoryPanel());
        add(tabs);
        applyTheme();

        setupKeyboard();
    }

    // Builds the Calculator tab: expression line, display, buttons
    private JPanel buildCalculatorPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 16));
        panel.setBorder(new EmptyBorder(20, 12, 12, 12));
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

    // Builds the Converter tab. Inside it there are sub-tabs,
    // one for each converter: Unit Converter and Number System.
    // More converters can be added here later as new sub-tabs.
    private JPanel buildConverterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(14, 8, 8, 8));
        allPanels.add(panel);
        JTabbedPane converterTabs = new JTabbedPane();
        converterTabs.setFont(new Font("Arial", Font.BOLD, 16));
        converterTabs.addTab("Unit Converter", buildUnitPanel());
        converterTabs.addTab("Number System", buildNumberPanel());
        panel.add(converterTabs, BorderLayout.CENTER);
        return panel;
    }

    // Builds the Unit Converter sub-tab, in the same style as the
    // main calculator page: big input box, orange Convert button
    // and a clear result box.
    private JPanel buildUnitPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 12, 12));
        panel.setBorder(new EmptyBorder(24, 16, 16, 16));
        allPanels.add(panel);

        JLabel title = new JLabel("Unit Converter");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(title);
        JTextField input = new JTextField();
        input.setFont(new Font("Arial", Font.BOLD, 24));
        input.setHorizontalAlignment(SwingConstants.RIGHT);
        allFields.add(input);
        panel.add(input);
        String[] choices = {
            "Celsius to Fahrenheit", "Meter to Kilometer", "KG to Gram"
        };
        JComboBox<String> combo = new JComboBox<>(choices);
        combo.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(combo);
        JLabel result = new JLabel("Result: ");
        result.setFont(new Font("Arial", Font.BOLD, 22));
        result.setOpaque(true);
        result.setBorder(new EmptyBorder(10, 12, 10, 12));
        resultLabels.add(result);
        JButton button = new JButton("Convert");
        button.setFont(new Font("Arial", Font.BOLD, 19));
        button.setFocusPainted(false);
        allButtons.add(button);
        button.addActionListener(e -> {
            try {
                double value = Double.parseDouble(input.getText());
                double converted;
                String record;
                if (combo.getSelectedIndex() == 0) {
                    converted = converter.celsiusToFahrenheit(value);
                    record = format(value) + " C = " + format(converted) + " F";
                } else if (combo.getSelectedIndex() == 1) {
                    converted = converter.meterToKilometer(value);
                    record = format(value) + " m = " + format(converted) + " km";
                } else {
                    converted = converter.kgToGram(value);
                    record = format(value) + " kg = " + format(converted) + " g";
                }
                result.setText("Result: " + format(converted));
                addHistory(record);
            } catch (NumberFormatException ex) {
                result.setText("Result: enter a number first");
            }
        });
        panel.add(button);
        panel.add(result);
        panel.add(new JLabel());
        return panel;
    }

    // Builds the Number System sub-tab. The user controls what
    // kind of number the input is (decimal, binary, octal or
    // hexadecimal) with a dropdown, and the result shows the
    // number in all four systems. Java's Integer class has ready
    // methods: parseInt(text, base) reads a number in any base,
    // and toBinaryString/toOctalString/toHexString write it back.
    private JPanel buildNumberPanel() {
        // BoxLayout stacks components vertically. Each component
        // gets its own fixed height below, so the four-line result
        // box always has enough room and is never cropped.
        JPanel panel = new JPanel();
        panel.setLayout(new javax.swing.BoxLayout(panel,
                javax.swing.BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 16, 16, 16));
        allPanels.add(panel);

        JLabel title = new JLabel("Number System Converter");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setPreferredSize(new Dimension(380, 40));
        title.setMaximumSize(new Dimension(1000, 40));
        panel.add(title);
        panel.add(javax.swing.Box.createVerticalStrut(12));
        JTextField input = new JTextField();
        input.setFont(new Font("Arial", Font.BOLD, 24));
        input.setHorizontalAlignment(SwingConstants.RIGHT);
        allFields.add(input);
        input.setPreferredSize(new Dimension(380, 55));
        input.setMaximumSize(new Dimension(1000, 55));
        panel.add(input);
        panel.add(javax.swing.Box.createVerticalStrut(12));
        // Dropdown to control the input type. The bases are
        // decimal 10, binary 2, octal 8, hexadecimal 16.
        String[] inputTypes = {
            "Input: Decimal", "Input: Binary",
            "Input: Octal", "Input: Hexadecimal"
        };
        int[] bases = {10, 2, 8, 16};
        JComboBox<String> combo = new JComboBox<>(inputTypes);
        combo.setFont(new Font("Arial", Font.BOLD, 17));
        combo.setPreferredSize(new Dimension(380, 48));
        combo.setMaximumSize(new Dimension(1000, 48));
        panel.add(combo);
        panel.add(javax.swing.Box.createVerticalStrut(12));
        JLabel hint = new JLabel("Choose the input type, then write "
                + "the number");
        hint.setFont(new Font("Arial", Font.PLAIN, 16));
        hint.setPreferredSize(new Dimension(380, 30));
        hint.setMaximumSize(new Dimension(1000, 30));
        panel.add(hint);
        panel.add(javax.swing.Box.createVerticalStrut(12));
        JLabel result = new JLabel("<html>Decimal: <br>Binary: "
                + "<br>Octal: <br>Hexadecimal: </html>");
        result.setFont(new Font("Arial", Font.BOLD, 20));
        result.setOpaque(true);
        result.setBorder(new EmptyBorder(10, 12, 10, 12));
        resultLabels.add(result);
        JButton button = new JButton("Convert");
        button.setFont(new Font("Arial", Font.BOLD, 19));
        button.setFocusPainted(false);
        allButtons.add(button);
        button.addActionListener(e -> {
            try {
                int base = bases[combo.getSelectedIndex()];
                int value = Integer.parseInt(input.getText().trim(), base);
                String binary = Integer.toBinaryString(value);
                String octal = Integer.toOctalString(value);
                String hex = Integer.toHexString(value).toUpperCase();
                result.setText("<html>Decimal: " + value
                        + "<br>Binary: " + binary
                        + "<br>Octal: " + octal
                        + "<br>Hexadecimal: " + hex + "</html>");
                addHistory(input.getText().trim() + " (base " + base
                        + ") = " + value + " in decimal");
            } catch (NumberFormatException ex) {
                result.setText("That is not a valid number "
                        + "for the chosen input type");
            }
        });
        button.setPreferredSize(new Dimension(380, 55));
        button.setMaximumSize(new Dimension(1000, 55));
        panel.add(button);
        panel.add(javax.swing.Box.createVerticalStrut(12));
        // Tall enough for all four lines: Decimal, Binary,
        // Octal and Hexadecimal, with nothing cropped.
        result.setPreferredSize(new Dimension(380, 140));
        result.setMaximumSize(new Dimension(1000, 140));
        panel.add(result);
        return panel;
    }

    // Builds the History tab: the list and a Clear History button
    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 14));
        panel.setBorder(new EmptyBorder(20, 12, 12, 12));
        allPanels.add(panel);
        historyArea.setEditable(false);
        // Same Arial bold font as the calculator buttons, but bigger
        historyArea.setFont(new Font("Arial", Font.BOLD, 20));
        historyArea.setMargin(new java.awt.Insets(10, 12, 10, 12));
        panel.add(new JScrollPane(historyArea), BorderLayout.CENTER);
        JButton clearButton = new JButton("Clear History");
        clearButton.setFont(new Font("Arial", Font.BOLD, 18));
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
                expressionParts.clear();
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
            expressionParts.clear();
            startNewNumber = true;
            display.setText("Error");
            preview.setText(" ");
        }
    }

    // Draws the display like a smart calculator. The big line
    // shows the whole expression typed so far, even a long chain
    // like 1 + 2 + 3 + 4 + 5. Nothing disappears when an operator
    // is pressed; only = clears the expression and moves the
    // result up. The faded line below previews the result.
    private void refreshDisplay() {
        StringBuilder text = new StringBuilder();
        for (String part : expressionParts) {
            text.append(part).append(" ");
        }
        if (!startNewNumber || expressionParts.isEmpty()) {
            text.append(current);
        }
        display.setText(text.toString().trim());
        if (!operator.isEmpty() && !startNewNumber) {
            try {
                double result = compute(firstNumber,
                        Double.parseDouble(current), operator);
                preview.setText("= " + format(result));
            } catch (IllegalArgumentException e) {
                preview.setText(" ");
            }
        } else {
            preview.setText(" ");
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
    // backspace removes the operator and brings back the last
    // number for editing, like a smart calculator.
    private void backspace() {
        if (startNewNumber && !operator.isEmpty()) {
            expressionParts.remove(expressionParts.size() - 1);
            current = expressionParts.remove(expressionParts.size() - 1);
            startNewNumber = false;
            if (expressionParts.isEmpty()) {
                operator = "";
                firstNumber = 0;
            } else {
                operator = expressionParts.get(expressionParts.size() - 1);
                firstNumber = runningResult();
            }
        } else if (!startNewNumber && current.length() > 1) {
            current = current.substring(0, current.length() - 1);
        } else {
            current = "0";
            startNewNumber = true;
        }
        refreshDisplay();
    }

    // Calculates the chain typed so far from left to right,
    // for example 1 + 2 + 3 gives 6. Used after backspace.
    private double runningResult() {
        double result = Double.parseDouble(expressionParts.get(0));
        for (int i = 1; i + 1 < expressionParts.size(); i += 2) {
            result = compute(result,
                    Double.parseDouble(expressionParts.get(i + 1)),
                    expressionParts.get(i));
        }
        return result;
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

    // Adds the current number and the operator to the expression
    // chain, so 1 + 2 + 3 stays fully visible on the display.
    // The running result is remembered for the preview line.
    // Pressing a different operator right after an operator
    // simply changes that operator.
    private void chooseOperator(String newOperator) {
        double value = Double.parseDouble(current);
        if (!operator.isEmpty() && startNewNumber) {
            expressionParts.set(expressionParts.size() - 1, newOperator);
        } else if (!operator.isEmpty()) {
            firstNumber = compute(firstNumber, value, operator);
            expressionParts.add(current);
            expressionParts.add(newOperator);
        } else {
            firstNumber = value;
            expressionParts.add(current);
            expressionParts.add(newOperator);
        }
        operator = newOperator;
        startNewNumber = true;
        refreshDisplay();
    }

    // The = button: the whole expression disappears and the
    // result moves up to the big display, like a smart calculator.
    // The full chain is saved in the history.
    private void calculate() {
        if (operator.isEmpty() || startNewNumber) {
            return;
        }
        double secondNumber = Double.parseDouble(current);
        double result = compute(firstNumber, secondNumber, operator);
        StringBuilder record = new StringBuilder();
        for (String part : expressionParts) {
            record.append(part).append(" ");
        }
        record.append(current).append(" = ").append(format(result));
        addHistory(record.toString());
        current = format(result);
        lastAnswer = result;
        operator = "";
        expressionParts.clear();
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
