package calculator;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Calculator extends JFrame implements ActionListener {
    private final JTextField display;

    private double storedOperand = 0.0;
    private String pendingOperator = null;
    private boolean shouldResetDisplayForNextDigit = false;

    public Calculator() {
        super("Calculator");

        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Segoe UI", Font.PLAIN, 24));

        JPanel buttons = new JPanel(new GridLayout(5, 4, 6, 6));

        // Row 1
        addButton(buttons, "CE");
        addButton(buttons, "C");
        addButton(buttons, "⌫");
        addButton(buttons, "/");

        // Row 2
        addButton(buttons, "7");
        addButton(buttons, "8");
        addButton(buttons, "9");
        addButton(buttons, "*");

        // Row 3
        addButton(buttons, "4");
        addButton(buttons, "5");
        addButton(buttons, "6");
        addButton(buttons, "-");

        // Row 4
        addButton(buttons, "1");
        addButton(buttons, "2");
        addButton(buttons, "3");
        addButton(buttons, "+");

        // Row 5
        addButton(buttons, "+/-");
        addButton(buttons, "0");
        addButton(buttons, ".");
        addButton(buttons, "=");

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.add(display, BorderLayout.NORTH);
        root.add(buttons, BorderLayout.CENTER);

        setContentPane(root);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(320, 420);
        setLocationRelativeTo(null);
    }

    private void addButton(JPanel panel, String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        btn.addActionListener(this);
        panel.add(btn);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = ((JButton) e.getSource()).getText();

        if (isDigit(cmd)) {
            appendDigit(cmd);
            return;
        }

        switch (cmd) {
            case ".":
                appendDot();
                break;
            case "+":
            case "-":
            case "*":
            case "/":
                applyOperator(cmd);
                break;
            case "=":
                evaluate();
                break;
            case "C":
                clearAll();
                break;
            case "CE":
                clearEntry();
                break;
            case "⌫":
                backspace();
                break;
            case "+/-":
                toggleSign();
                break;
            default:
                break;
        }
    }

    private boolean isDigit(String s) {
        return s.length() == 1 && Character.isDigit(s.charAt(0));
    }

    private void appendDigit(String digit) {
        if (shouldResetDisplayForNextDigit || display.getText().equals("0")) {
            display.setText(digit);
            shouldResetDisplayForNextDigit = false;
        } else {
            display.setText(display.getText() + digit);
        }
    }

    private void appendDot() {
        if (shouldResetDisplayForNextDigit) {
            display.setText("0.");
            shouldResetDisplayForNextDigit = false;
            return;
        }
        if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void applyOperator(String operator) {
        double current = parseDisplay();
        if (pendingOperator == null) {
            storedOperand = current;
        } else if (!shouldResetDisplayForNextDigit) {
            storedOperand = compute(pendingOperator, storedOperand, current);
            displayResult(storedOperand);
        }
        pendingOperator = operator;
        shouldResetDisplayForNextDigit = true;
    }

    private void evaluate() {
        if (pendingOperator == null) {
            return;
        }
        double current = parseDisplay();
        double result = compute(pendingOperator, storedOperand, current);
        displayResult(result);
        storedOperand = result;
        pendingOperator = null;
        shouldResetDisplayForNextDigit = true;
    }

    private void clearAll() {
        display.setText("0");
        storedOperand = 0.0;
        pendingOperator = null;
        shouldResetDisplayForNextDigit = false;
    }

    private void clearEntry() {
        display.setText("0");
        shouldResetDisplayForNextDigit = true;
    }

    private void backspace() {
        if (shouldResetDisplayForNextDigit) {
            return;
        }
        String text = display.getText();
        if (text.length() <= 1) {
            display.setText("0");
            return;
        }
        display.setText(text.substring(0, text.length() - 1));
    }

    private void toggleSign() {
        String text = display.getText();
        if (text.equals("0")) {
            return;
        }
        if (text.startsWith("-")) {
            display.setText(text.substring(1));
        } else {
            display.setText("-" + text);
        }
    }

    private double parseDisplay() {
        try {
            return Double.parseDouble(display.getText());
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private void displayResult(double value) {
        if (Double.isInfinite(value) || Double.isNaN(value)) {
            display.setText("Error");
            pendingOperator = null;
            shouldResetDisplayForNextDigit = true;
            return;
        }

        // Show integer values without trailing .0
        if (Math.rint(value) == value) {
            display.setText(String.valueOf((long) value));
        } else {
            display.setText(String.valueOf(value));
        }
    }

    private double compute(String operator, double a, double b) {
        switch (operator) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0.0) {
                    return Double.NaN;
                }
                return a / b;
            default:
                return b;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            // fallback to default
        }

        SwingUtilities.invokeLater(() -> {
            Calculator calc = new Calculator();
            calc.setVisible(true);
        });
    }
}
