package com.calculator;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class CalculatorApp extends Application {

    private Label expressionLabel;
    private Label displayLabel;

    private BigDecimal storedValue = null;
    private String pendingOperator = "";
    private boolean startNewInput = true;
    private boolean unaryResultReady = false;
    private boolean errorState = false;

    @Override
    public void start(Stage stage) {
        expressionLabel = new Label("");
        expressionLabel.setStyle("-fx-text-fill: #a6a6a6; -fx-font-size: 14px;");
        expressionLabel.setMaxWidth(Double.MAX_VALUE);
        expressionLabel.setAlignment(Pos.CENTER_RIGHT);

        displayLabel = new Label("0");
        displayLabel.setMaxWidth(Double.MAX_VALUE);
        displayLabel.setAlignment(Pos.CENTER_RIGHT);
        updateDisplay("0");

        VBox displayBox = new VBox(4, expressionLabel, displayLabel);
        displayBox.setPadding(new Insets(16, 12, 12, 12));

        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);
        VBox.setVgrow(grid, Priority.ALWAYS);

        String[][] keys = {
            {"C", "⌫", "√", "%"},
            {"7", "8", "9", "÷"},
            {"4", "5", "6", "×"},
            {"1", "2", "3", "-"},
            {"+/-", "0", ".", "+"}
        };

        for (int row = 0; row < keys.length; row++) {
            for (int col = 0; col < keys[row].length; col++) {
                String label = keys[row][col];
                Button btn = createButton(label);
                GridPane.setHgrow(btn, Priority.ALWAYS);
                GridPane.setVgrow(btn, Priority.ALWAYS);
                grid.add(btn, col, row);
            }
        }

        Button equals = createButton("=");
        GridPane.setColumnSpan(equals, 4);
        GridPane.setHgrow(equals, Priority.ALWAYS);
        GridPane.setVgrow(equals, Priority.ALWAYS);
        grid.add(equals, 0, keys.length);

        VBox root = new VBox(8, displayBox, grid);
        root.setPadding(new Insets(12));
        root.setStyle("-fx-background-color: #202020;");

        Scene scene = new Scene(root, 330, 540);
        attachKeyboardControls(scene);

        stage.setTitle("Calculator");
        var iconStream = CalculatorApp.class.getResourceAsStream("/icons/calculator.png");
        if (iconStream != null) {
            stage.getIcons().add(new Image(iconStream));
        }
        stage.setMinWidth(300);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.show();
    }

    private Button createButton(String label) {
        Button button = new Button(label);
        button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        button.setFocusTraversable(false);

        String baseColor;
        String textColor = "#ffffff";
        if (label.equals("=")) {
            baseColor = "#4cc2ff";
            textColor = "#000000";
        } else if ("0123456789.".contains(label) || label.equals("+/-")) {
            baseColor = "#3b3b3b";
        } else {
            baseColor = "#323232";
        }

        String defaultStyle = String.format(
            "-fx-background-color: %s; -fx-text-fill: %s; -fx-font-size: 18px; -fx-background-radius: 6;",
            baseColor, textColor
        );
        button.setStyle(defaultStyle);
        button.setOnAction(e -> handleAction(label));
        return button;
    }

    private void attachKeyboardControls(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleEquals();
            } else if (event.getCode() == KeyCode.BACK_SPACE) {
                handleBackspace();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                clearAll();
            }
        });

        scene.setOnKeyTyped(event -> {
            switch (event.getCharacter()) {
                case "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" -> handleDigit(event.getCharacter());
                case "." -> handleDecimal();
                case "+" -> handleOperator("+");
                case "-" -> handleOperator("-");
                case "*" -> handleOperator("×");
                case "/" -> handleOperator("÷");
                case "%" -> handlePercent();
                case "=" -> handleEquals();
                case "r", "R" -> handleSquareRoot();
                default -> { }
            }
        });
    }

    private void handleAction(String key) {
        switch (key) {
            case "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" -> handleDigit(key);
            case "." -> handleDecimal();
            case "+", "-", "×", "÷" -> handleOperator(key);
            case "=" -> handleEquals();
            case "C" -> clearAll();
            case "⌫" -> handleBackspace();
            case "+/-" -> handleToggleSign();
            case "%" -> handlePercent();
            case "√" -> handleSquareRoot();
            default -> { }
        }
    }

    private void handleDigit(String digit) {
        if (errorState) clearAll();
        unaryResultReady = false;
        if (startNewInput) {
            updateDisplay(digit);
            startNewInput = false;
        } else {
            String current = displayLabel.getText();
            if (current.equals("0")) {
                updateDisplay(digit);
            } else if (current.length() < 16) {
                updateDisplay(current + digit);
            }
        }
    }

    private void handleDecimal() {
        if (errorState) clearAll();
        unaryResultReady = false;
        if (startNewInput) {
            updateDisplay("0.");
            startNewInput = false;
        } else if (!displayLabel.getText().contains(".")) {
            updateDisplay(displayLabel.getText() + ".");
        }
    }

    private void handleOperator(String operator) {
        if (errorState) return;
        BigDecimal current = new BigDecimal(displayLabel.getText());

        if (storedValue != null && !pendingOperator.isEmpty() && (!startNewInput || unaryResultReady)) {
            storedValue = compute(storedValue, current, pendingOperator);
            if (errorState) return;
            updateDisplay(formatNumber(storedValue));
        } else {
            storedValue = current;
        }

        pendingOperator = operator;
        expressionLabel.setText(formatNumber(storedValue) + " " + operator);
        startNewInput = true;
        unaryResultReady = false;
    }

    private void handleEquals() {
        if (errorState || storedValue == null || pendingOperator.isEmpty()) return;

        BigDecimal current = new BigDecimal(displayLabel.getText());
        String leftText = formatNumber(storedValue);
        String rightText = formatNumber(current);

        BigDecimal result = compute(storedValue, current, pendingOperator);
        if (errorState) return;

        expressionLabel.setText(leftText + " " + pendingOperator + " " + rightText + " =");
        updateDisplay(formatNumber(result));
        storedValue = null;
        pendingOperator = "";
        startNewInput = true;
        unaryResultReady = false;
    }

    private BigDecimal compute(BigDecimal a, BigDecimal b, String operator) {
        return switch (operator) {
            case "+" -> a.add(b);
            case "-" -> a.subtract(b);
            case "×" -> a.multiply(b);
            case "÷" -> {
                if (b.compareTo(BigDecimal.ZERO) == 0) {
                    errorState = true;
                    updateDisplay("Cannot divide by 0");
                    expressionLabel.setText("");
                    yield BigDecimal.ZERO;
                }
                yield a.divide(b, 10, RoundingMode.HALF_UP);
            }
            default -> b;
        };
    }

    private void handleBackspace() {
        if (errorState) {
            clearAll();
            return;
        }
        if (startNewInput) return;

        unaryResultReady = false;
        String text = displayLabel.getText();
        if (text.length() <= 1 || (text.length() == 2 && text.startsWith("-"))) {
            updateDisplay("0");
            startNewInput = true;
        } else {
            updateDisplay(text.substring(0, text.length() - 1));
        }
    }

    private void handleToggleSign() {
        if (errorState) return;
        BigDecimal current = new BigDecimal(displayLabel.getText());
        if (current.compareTo(BigDecimal.ZERO) != 0) {
            updateDisplay(formatNumber(current.negate()));
        }
    }

    private void handlePercent() {
        if (errorState) return;
        BigDecimal current = new BigDecimal(displayLabel.getText());
        BigDecimal percent = current.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
        updateDisplay(formatNumber(percent));
        startNewInput = true;
        unaryResultReady = true;
    }

    private void handleSquareRoot() {
        if (errorState) return;
        BigDecimal current = new BigDecimal(displayLabel.getText());
        if (current.compareTo(BigDecimal.ZERO) < 0) {
            errorState = true;
            updateDisplay("Invalid input");
            expressionLabel.setText("");
            return;
        }

        BigDecimal result = squareRoot(current);
        if (pendingOperator.isEmpty()) {
            expressionLabel.setText("√(" + formatNumber(current) + ")");
        } else {
            expressionLabel.setText(formatNumber(storedValue) + " " + pendingOperator + " √(" + formatNumber(current) + ")");
        }
        updateDisplay(formatNumber(result));
        startNewInput = true;
        unaryResultReady = true;
    }

    private BigDecimal squareRoot(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return value.sqrt(new MathContext(15, RoundingMode.HALF_UP))
            .setScale(10, RoundingMode.HALF_UP);
    }

    private void clearAll() {
        storedValue = null;
        pendingOperator = "";
        startNewInput = true;
        unaryResultReady = false;
        errorState = false;
        updateDisplay("0");
        expressionLabel.setText("");
    }

    private void updateDisplay(String text) {
        int fontSize = text.length() > 14 ? 24 : (text.length() > 10 ? 30 : 40);
        displayLabel.setStyle(
            "-fx-text-fill: #ffffff; -fx-font-size: " + fontSize + "px; -fx-font-weight: bold;"
        );
        displayLabel.setText(text);
    }

    private String formatNumber(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        if (stripped.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return stripped.toPlainString();
    }

    public static void main(String[] args) {
        launch(args);
    }
}