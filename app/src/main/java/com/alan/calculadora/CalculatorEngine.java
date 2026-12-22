package com.alan.calculadora;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class CalculatorEngine {
    private String current = "0";
    private Double stored = null;
    private String pendingOperation = null;
    private boolean overwrite = true;
    private String lastExpression = "";
    private String lastResult = "";
    private int calculationCount = 0;

    public String getDisplay() {
        return current;
    }

    public String getExpression() {
        if (pendingOperation == null) {
            return "";
        }
        String left = stored == null ? "" : format(stored);
        String right = overwrite ? "" : current;
        return left + " " + operationSymbol(pendingOperation) + (right.isEmpty() ? "" : " " + right);
    }

    public String getLastExpression() {
        return lastExpression;
    }

    public String getLastResult() {
        return lastResult;
    }

    public int getCalculationCount() {
        return calculationCount;
    }

    public void inputDigit(char digit) {
        if (digit < '0' || digit > '9') {
            throw new IllegalArgumentException("Digito no valido");
        }
        if (current.equals("Error") || overwrite) {
            current = String.valueOf(digit);
            overwrite = false;
        } else if (current.equals("0")) {
            current = String.valueOf(digit);
        } else if (current.equals("-0")) {
            current = "-" + digit;
        } else {
            current = current + digit;
        }
    }

    public void inputDot() {
        if (current.equals("Error") || overwrite) {
            current = "0.";
            overwrite = false;
        } else if (!current.contains(".")) {
            current = current + ".";
        }
    }

    public void inputConstant(double value) {
        current = format(value);
        overwrite = pendingOperation == null;
    }

    public void applyUnary(String operation) {
        if (current.equals("Error") || (overwrite && pendingOperation != null)) {
            return;
        }
        boolean hasPendingOperation = pendingOperation != null;
        double value = Double.parseDouble(current);
        double result;
        if (operation.equals("sqrt")) {
            if (value < 0.0) {
                showError();
                return;
            }
            result = Math.sqrt(value);
        } else if (operation.equals("square")) {
            result = value * value;
        } else if (operation.equals("sin")) {
            result = Math.sin(Math.toRadians(value));
        } else if (operation.equals("cos")) {
            result = Math.cos(Math.toRadians(value));
        } else if (operation.equals("tan")) {
            result = Math.tan(Math.toRadians(value));
        } else if (operation.equals("log")) {
            if (value <= 0.0) {
                showError();
                return;
            }
            result = Math.log10(value);
        } else {
            throw new IllegalStateException("Operacion no valida");
        }
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            showError();
            return;
        }
        current = format(result);
        overwrite = !hasPendingOperation;
    }

    public void backspace() {
        if (current.equals("Error") || overwrite) {
            return;
        }
        if (current.length() == 1 || (current.length() == 2 && current.startsWith("-"))) {
            current = "0";
        } else {
            current = current.substring(0, current.length() - 1);
        }
    }

    public void clear() {
        current = "0";
        stored = null;
        pendingOperation = null;
        overwrite = true;
    }

    public void percent() {
        if (current.equals("Error") || (overwrite && pendingOperation != null)) {
            return;
        }
        boolean hasPendingOperation = pendingOperation != null;
        current = format(Double.parseDouble(current) / 100.0);
        overwrite = !hasPendingOperation;
    }

    public void setOperation(String operation) {
        if (current.equals("Error")) {
            return;
        }
        if (pendingOperation != null && !overwrite) {
            if (!evaluate()) {
                return;
            }
        } else if (pendingOperation == null || stored == null) {
            stored = Double.parseDouble(current);
        }
        pendingOperation = operation;
        overwrite = true;
    }

    public void pressEquals() {
        if (current.equals("Error") || pendingOperation == null || overwrite) {
            return;
        }
        String expression = getExpression();
        if (evaluate()) {
            lastExpression = expression;
            lastResult = current;
            calculationCount++;
            pendingOperation = null;
            stored = null;
            overwrite = true;
        }
    }

    private boolean evaluate() {
        double right = Double.parseDouble(current);
        double left = stored == null ? right : stored;
        double result;
        if (pendingOperation.equals("+")) {
            result = left + right;
        } else if (pendingOperation.equals("-")) {
            result = left - right;
        } else if (pendingOperation.equals("*")) {
            result = left * right;
        } else if (pendingOperation.equals("/")) {
            if (right == 0.0) {
                showError();
                return false;
            }
            result = left / right;
        } else if (pendingOperation.equals("^")) {
            result = Math.pow(left, right);
        } else {
            throw new IllegalStateException("Operacion no valida");
        }
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            showError();
            return false;
        }
        current = format(result);
        stored = result;
        overwrite = true;
        return true;
    }

    private void showError() {
        current = "Error";
        stored = null;
        pendingOperation = null;
        overwrite = true;
    }

    private static String operationSymbol(String operation) {
        if (operation.equals("*")) {
            return "×";
        }
        if (operation.equals("/")) {
            return "÷";
        }
        if (operation.equals("-")) {
            return "−";
        }
        if (operation.equals("^")) {
            return "xʸ";
        }
        return operation;
    }

    private static String format(double value) {
        if (value == 0.0) {
            return "0";
        }
        return new BigDecimal(value, new MathContext(12, RoundingMode.HALF_UP))
                .stripTrailingZeros()
                .toPlainString();
    }
}
