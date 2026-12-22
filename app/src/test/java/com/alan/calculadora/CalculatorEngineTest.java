package com.alan.calculadora;

public final class CalculatorEngineTest {
    public static void main(String[] args) {
        addition();
        subtraction();
        division();
        decimalAddition();
        chainedOperations();
        divisionByZero();
        percentage();
        backspace();
        newEntryAfterResult();
        squareRoot();
        square();
        power();
        piConstant();
        sine();
        logarithm();
        expressionAndHistory();
        System.out.println("CalculatorEngineTest: OK");
    }

    private static void addition() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('2');
        engine.setOperation("+");
        engine.inputDigit('3');
        engine.pressEquals();
        assertDisplay(engine, "5");
    }

    private static void subtraction() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('9');
        engine.setOperation("-");
        engine.inputDigit('4');
        engine.pressEquals();
        assertDisplay(engine, "5");
    }

    private static void division() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('8');
        engine.setOperation("/");
        engine.inputDigit('2');
        engine.pressEquals();
        assertDisplay(engine, "4");
    }

    private static void decimalAddition() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('0');
        engine.inputDot();
        engine.inputDigit('1');
        engine.setOperation("+");
        engine.inputDigit('0');
        engine.inputDot();
        engine.inputDigit('2');
        engine.pressEquals();
        assertDisplay(engine, "0.3");
    }

    private static void chainedOperations() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('2');
        engine.setOperation("+");
        engine.inputDigit('3');
        engine.setOperation("*");
        engine.inputDigit('4');
        engine.pressEquals();
        assertDisplay(engine, "20");
    }

    private static void divisionByZero() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('5');
        engine.setOperation("/");
        engine.inputDigit('0');
        engine.pressEquals();
        assertDisplay(engine, "Error");
        engine.clear();
        assertDisplay(engine, "0");
    }

    private static void percentage() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('5');
        engine.inputDigit('0');
        engine.setOperation("+");
        engine.inputDigit('1');
        engine.inputDigit('0');
        engine.percent();
        engine.pressEquals();
        assertDisplay(engine, "50.1");
    }

    private static void backspace() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('1');
        engine.inputDigit('2');
        engine.inputDigit('3');
        engine.backspace();
        assertDisplay(engine, "12");
    }

    private static void newEntryAfterResult() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('2');
        engine.setOperation("+");
        engine.inputDigit('3');
        engine.pressEquals();
        engine.inputDigit('7');
        assertDisplay(engine, "7");
    }

    private static void squareRoot() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('9');
        engine.applyUnary("sqrt");
        assertDisplay(engine, "3");
    }

    private static void square() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('5');
        engine.applyUnary("square");
        assertDisplay(engine, "25");
    }

    private static void power() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('2');
        engine.setOperation("^");
        engine.inputDigit('3');
        engine.pressEquals();
        assertDisplay(engine, "8");
    }

    private static void piConstant() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('2');
        engine.setOperation("*");
        engine.inputConstant(Math.PI);
        engine.pressEquals();
        assertDisplay(engine, "6.28318530718");
    }

    private static void sine() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('3');
        engine.inputDigit('0');
        engine.applyUnary("sin");
        assertDisplay(engine, "0.5");
    }

    private static void logarithm() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('1');
        engine.inputDigit('0');
        engine.inputDigit('0');
        engine.applyUnary("log");
        assertDisplay(engine, "2");
    }

    private static void expressionAndHistory() {
        CalculatorEngine engine = new CalculatorEngine();
        engine.inputDigit('2');
        engine.setOperation("+");
        engine.inputDigit('3');
        assertEquals("2 + 3", engine.getExpression());
        engine.pressEquals();
        assertEquals("2 + 3", engine.getLastExpression());
        assertEquals("5", engine.getLastResult());
        if (engine.getCalculationCount() != 1) {
            throw new AssertionError("El calculo no quedo registrado");
        }
    }

    private static void assertDisplay(CalculatorEngine engine, String expected) {
        assertEquals(expected, engine.getDisplay());
    }

    private static void assertEquals(String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Esperado " + expected + " pero fue " + actual);
        }
    }
}
