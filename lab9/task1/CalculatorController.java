package calculator;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;

public class CalculatorController {

    @FXML private TextField display;
    @FXML private Label statusLabel;

    private double accumulator = 0;

    private char pendingOp = 0;

    private boolean startNewNumber = true;

    private boolean lastWasOperator = false;

    @FXML
    private void initialize() {
        display.setText("0");
        statusLabel.setText("");

        display.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            String ch = event.getCharacter();
            if (ch == null || ch.isEmpty()) return;

            char c = ch.charAt(0);
 
            if (Character.isDigit(c) || c == '.' || c == '-' || c == '+'
                    || c == '*' || c == '/') {
                return;
            }
            if (c == '\b' || c == '\r' || c == '\n') return; // backspace/enter
            event.consume(); // всё остальное — запрещаем
        });

        display.setOnAction(e -> onEquals(null));
    }

    @FXML
    private void onDigit(ActionEvent event) {
        Button b = (Button) event.getSource();
        String digit = b.getText();
        appendToDisplay(digit);
    }

    @FXML
    private void onDot(ActionEvent event) {
        appendToDisplay(".");
    }

    private void appendToDisplay(String s) {
        if (startNewNumber || display.getText().equals("0")) {
            if (s.equals(".")) {
                display.setText("0.");
            } else {
                display.setText(s);
            }
            startNewNumber = false;
            lastWasOperator = false;
            return;
        }
        // Защита от двух точек в одном числе
        if (s.equals(".") && display.getText().contains(".")) {
            return;
        }
        display.setText(display.getText() + s);
        lastWasOperator = false;
    }
   @FXML
    private void onKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case DIGIT0, DIGIT1, DIGIT2, DIGIT3, DIGIT4,
                 DIGIT5, DIGIT6, DIGIT7, DIGIT8, DIGIT9 -> {
                appendToDisplay(event.getText());
                event.consume();
            }
            case DECIMAL -> {
                appendToDisplay(".");
                event.consume();
            }
            case ADD -> { onOperator("+"); event.consume(); }
            case SUBTRACT -> { onOperator("-"); event.consume(); }
            case MULTIPLY -> { onOperator("*"); event.consume(); }
            case DIVIDE -> { onOperator("/"); event.consume(); }
            case ENTER -> { onEquals(null); event.consume(); }
            case ESCAPE -> { onClear(null); event.consume(); }
            case BACK_SPACE -> {
                String t = display.getText();
                if (t.length() > 1) display.setText(t.substring(0, t.length() - 1));
                else display.setText("0");
                event.consume();
            }
            default -> { /* игнорируем */ }
        }
    }
    @FXML
    private void onOperator(ActionEvent event) {
        Button b = (Button) event.getSource();
        onOperator(b.getText());
    }

    private void onOperator(String op) {
        if (lastWasOperator) {
            pendingOp = op.charAt(0);
            return;
        }
        try {
            double current = Double.parseDouble(display.getText());

            if (pendingOp == 0) {
                accumulator = current;
            } else {
                Double result = apply(accumulator, current, pendingOp);
                if (result == null) return; // ошибка деления на 0
                accumulator = result;
                display.setText(formatNumber(accumulator));
            }
            pendingOp = op.charAt(0);
            startNewNumber = true;
            lastWasOperator = true;
            statusLabel.setText("");
        } catch (NumberFormatException ex) {
            statusLabel.setText("Некорректное число");
        }
    }

    @FXML
    private void onEquals(ActionEvent event) {
        if (pendingOp == 0) return; // нет операции
        try {
            double current = Double.parseDouble(display.getText());
            Double result = apply(accumulator, current, pendingOp);
            if (result == null) return;

            display.setText(formatNumber(result));
            accumulator = result;
            pendingOp = 0;
            startNewNumber = true;
            lastWasOperator = false;
        } catch (NumberFormatException ex) {
            statusLabel.setText("Некорректное число");
        }
    }

    @FXML
    private void onClear(ActionEvent event) {
        display.setText("0");
        accumulator = 0;
        pendingOp = 0;
        startNewNumber = true;
        lastWasOperator = false;
        statusLabel.setText("");
    }

    @FXML
    private void onSign(ActionEvent event) {
        String t = display.getText();
        if (t.equals("0")) return;
        if (t.startsWith("-")) {
            display.setText(t.substring(1));
        } else {
            display.setText("-" + t);
        }
    }

    private Double apply(double a, double b, char op) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0.0) {
                    statusLabel.setText("Ошибка: деление на 0");
                    display.setText("0");
                    accumulator = 0;
                    pendingOp = 0;
                    startNewNumber = true;
                    lastWasOperator = false;
                    return null;
                }
                return a / b;
            default:
                statusLabel.setText("Неизвестная операция");
                return null;
        }
    }

    private String formatNumber(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v);
    }
}