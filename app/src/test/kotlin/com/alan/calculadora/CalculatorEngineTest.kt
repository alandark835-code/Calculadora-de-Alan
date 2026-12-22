package com.alan.calculadora

fun main() {
    addition()
    subtraction()
    division()
    decimalAddition()
    chainedOperations()
    divisionByZero()
    percentage()
    backspace()
    newEntryAfterResult()
    squareRoot()
    square()
    power()
    piConstant()
    sine()
    logarithm()
    expressionAndHistory()
    parserPrecedence()
    parserParentheses()
    parserPower()
    parserUnary()
    parserFunctions()
    parserPi()
    parserError()
    financialCompoundInterest()
    financialLoanPayment()
    financialVatAndTip()
    financialInvalidInput()
    statisticsMeanMedian()
    statisticsMode()
    statisticsStandardDeviation()
    permutations()
    combinations()
    converterLength()
    converterMass()
    converterTemperature()
    println("CalculatorEngineTest: OK")
}

private fun addition() {
    val engine = CalculatorEngine()
    engine.inputDigit('2')
    engine.setOperation("+")
    engine.inputDigit('3')
    engine.pressEquals()
    assertDisplay(engine, "5")
}

private fun subtraction() {
    val engine = CalculatorEngine()
    engine.inputDigit('9')
    engine.setOperation("-")
    engine.inputDigit('4')
    engine.pressEquals()
    assertDisplay(engine, "5")
}

private fun division() {
    val engine = CalculatorEngine()
    engine.inputDigit('8')
    engine.setOperation("/")
    engine.inputDigit('2')
    engine.pressEquals()
    assertDisplay(engine, "4")
}

private fun decimalAddition() {
    val engine = CalculatorEngine()
    engine.inputDigit('0')
    engine.inputDot()
    engine.inputDigit('1')
    engine.setOperation("+")
    engine.inputDigit('0')
    engine.inputDot()
    engine.inputDigit('2')
    engine.pressEquals()
    assertDisplay(engine, "0.3")
}

private fun chainedOperations() {
    val engine = CalculatorEngine()
    engine.inputDigit('2')
    engine.setOperation("+")
    engine.inputDigit('3')
    engine.setOperation("*")
    engine.inputDigit('4')
    engine.pressEquals()
    assertDisplay(engine, "20")
}

private fun divisionByZero() {
    val engine = CalculatorEngine()
    engine.inputDigit('5')
    engine.setOperation("/")
    engine.inputDigit('0')
    engine.pressEquals()
    assertDisplay(engine, "Error")
    engine.clear()
    assertDisplay(engine, "0")
}

private fun percentage() {
    val engine = CalculatorEngine()
    engine.inputDigit('5')
    engine.inputDigit('0')
    engine.setOperation("+")
    engine.inputDigit('1')
    engine.inputDigit('0')
    engine.percent()
    engine.pressEquals()
    assertDisplay(engine, "50.1")
}

private fun backspace() {
    val engine = CalculatorEngine()
    engine.inputDigit('1')
    engine.inputDigit('2')
    engine.inputDigit('3')
    engine.backspace()
    assertDisplay(engine, "12")
}

private fun newEntryAfterResult() {
    val engine = CalculatorEngine()
    engine.inputDigit('2')
    engine.setOperation("+")
    engine.inputDigit('3')
    engine.pressEquals()
    engine.inputDigit('7')
    assertDisplay(engine, "7")
}

private fun squareRoot() {
    val engine = CalculatorEngine()
    engine.inputDigit('9')
    engine.applyUnary("sqrt")
    assertDisplay(engine, "3")
}

private fun square() {
    val engine = CalculatorEngine()
    engine.inputDigit('5')
    engine.applyUnary("square")
    assertDisplay(engine, "25")
}

private fun power() {
    val engine = CalculatorEngine()
    engine.inputDigit('2')
    engine.setOperation("^")
    engine.inputDigit('3')
    engine.pressEquals()
    assertDisplay(engine, "8")
}

private fun piConstant() {
    val engine = CalculatorEngine()
    engine.inputDigit('2')
    engine.setOperation("*")
    engine.inputConstant(Math.PI)
    engine.pressEquals()
    assertDisplay(engine, "6.28318530718")
}

private fun sine() {
    val engine = CalculatorEngine()
    engine.inputDigit('3')
    engine.inputDigit('0')
    engine.applyUnary("sin")
    assertDisplay(engine, "0.5")
}

private fun logarithm() {
    val engine = CalculatorEngine()
    engine.inputDigit('1')
    engine.inputDigit('0')
    engine.inputDigit('0')
    engine.applyUnary("log")
    assertDisplay(engine, "2")
}

private fun expressionAndHistory() {
    val engine = CalculatorEngine()
    engine.inputDigit('2')
    engine.setOperation("+")
    engine.inputDigit('3')
    assertEquals("2 + 3", engine.expression)
    engine.pressEquals()
    assertEquals("2 + 3", engine.lastExpression)
    assertEquals("5", engine.lastResult)
    if (engine.calculationCount != 1) {
        throw AssertionError("El calculo no quedo registrado")
    }
}

private fun parserPrecedence() {
    val engine = CalculatorEngine()
    assertEquals("14", engine.evaluateExpression("2 + 3 * 4"))
    assertEquals("2 + 3 * 4", engine.lastExpression)
    if (engine.calculationCount != 1) {
        throw AssertionError("El parser no registro el calculo")
    }
}

private fun parserParentheses() {
    val engine = CalculatorEngine()
    assertEquals("20", engine.evaluateExpression("(2 + 3) * 4"))
}

private fun parserPower() {
    val engine = CalculatorEngine()
    assertEquals("512", engine.evaluateExpression("2 ^ 3 ^ 2"))
}

private fun parserUnary() {
    val engine = CalculatorEngine()
    assertEquals("-5", engine.evaluateExpression("-(2 + 3)"))
}

private fun parserFunctions() {
    val engine = CalculatorEngine()
    assertEquals("3.5", engine.evaluateExpression("sqrt(9) + sin(30)"))
}

private fun parserPi() {
    val engine = CalculatorEngine()
    assertEquals("6.28318530718", engine.evaluateExpression("2 * pi"))
}

private fun parserError() {
    val engine = CalculatorEngine()
    assertEquals("Error", engine.evaluateExpression("5 / 0"))
    engine.clear()
    assertDisplay(engine, "0")
}

private fun financialCompoundInterest() {
    assertClose(1210.0, FinancialCalculator.compoundInterest(1000.0, 10.0, 2.0))
}

private fun financialLoanPayment() {
    assertClose(88.8487886783416, FinancialCalculator.loanPayment(1000.0, 12.0, 12))
}

private fun financialVatAndTip() {
    assertClose(121.0, FinancialCalculator.vat(100.0, 21.0))
    assertClose(10.0, FinancialCalculator.tip(100.0, 10.0))
}

private fun financialInvalidInput() {
    var thrown = false
    try {
        FinancialCalculator.loanPayment(1000.0, 12.0, 0)
    } catch (_: IllegalArgumentException) {
        thrown = true
    }
    if (!thrown) {
        throw AssertionError("La validacion no funciono")
    }
}

private fun statisticsMeanMedian() {
    val values = listOf(1.0, 2.0, 3.0, 4.0)
    assertClose(2.5, StatisticsCalculator.mean(values))
    assertClose(2.5, StatisticsCalculator.median(values))
}

private fun statisticsMode() {
    assertEquals("[2.0]", StatisticsCalculator.mode(listOf(1.0, 2.0, 2.0, 3.0)).toString())
    assertEquals("[]", StatisticsCalculator.mode(listOf(1.0, 2.0, 3.0)).toString())
}

private fun statisticsStandardDeviation() {
    val values = listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0)
    assertClose(2.0, StatisticsCalculator.standardDeviation(values, false))
    assertClose(2.138089935299395, StatisticsCalculator.standardDeviation(values, true))
}

private fun permutations() {
    assertEquals("20", StatisticsCalculator.permutations(5, 2).toString())
}

private fun combinations() {
    assertEquals("10", StatisticsCalculator.combinations(5, 2).toString())
}

private fun converterLength() {
    assertClose(1000.0, UnitConverter.convertLength(1.0, "km", "m"))
    assertClose(1.609344, UnitConverter.convertLength(1.0, "mi", "km"))
}

private fun converterMass() {
    assertClose(0.45359237, UnitConverter.convertMass(1.0, "lb", "kg"))
    assertClose(1.0, UnitConverter.convertMass(1000.0, "g", "kg"))
}

private fun converterTemperature() {
    assertClose(32.0, UnitConverter.convertTemperature(0.0, "C", "F"))
    assertClose(0.0, UnitConverter.convertTemperature(32.0, "F", "C"))
    assertClose(273.15, UnitConverter.convertTemperature(0.0, "C", "K"))
}

private fun assertClose(expected: Double, actual: Double) {
    if (Math.abs(expected - actual) > 0.0001) {
        throw AssertionError("Esperado $expected pero fue $actual")
    }
}

private fun assertDisplay(engine: CalculatorEngine, expected: String) {
    assertEquals(expected, engine.display)
}

private fun assertEquals(expected: String, actual: String) {
    if (expected != actual) {
        throw AssertionError("Esperado $expected pero fue $actual")
    }
}
