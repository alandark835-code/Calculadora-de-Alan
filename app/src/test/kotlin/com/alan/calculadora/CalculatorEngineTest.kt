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
    fractionAddition()
    fractionMultiplication()
    baseConversion()
    complexOperations()
    matrixDeterminant()
    matrixMultiplication()
    matrixInverse()
    matrixSingular()
    parserVariables()
    userFunctionEvaluation()
    derivativeCalculation()
    integralCalculation()
    integralSine()
    voiceParserNumbers()
    voiceParserOperators()
    voiceParserAccents()
    languageSpanish()
    languageEnglish()
    converterArea()
    converterVolume()
    converterSpeedTime()
    converterPressureEnergyData()
    personalizationColors()
    personalizationColumns()
    personalizationInvalidColor()
    equationLinearQuadratic()
    equationSystem()
    numericalRoots()
    regressionLinear()
    confidenceInterval()
    matrixAdvanced()
    voiceExpanded()
    languageMenu()
    backupCrypto()
    csvBackup()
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

private fun fractionAddition() {
    assertEquals("5/6", Fraction.of(1, 2).add(Fraction.of(1, 3)).toString())
    assertClose(0.75, Fraction.parse("3/4").toDouble())
}

private fun fractionMultiplication() {
    assertEquals("1/2", Fraction.of(2, 3).multiply(Fraction.of(3, 4)).toString())
}

private fun baseConversion() {
    assertEquals("255", BaseConverter.fromBase("FF", 16).toString())
    assertEquals("10", BaseConverter.fromBase("1010", 2).toString())
    assertEquals("FF", BaseConverter.toBase(255, 16))
    assertEquals("12", BaseConverter.toBase(10, 8))
}

private fun complexOperations() {
    val first = ComplexNumber(1.0, 2.0)
    val second = ComplexNumber(3.0, 4.0)
    assertEquals("(4 + 6i)", first.add(second).toString())
    assertEquals("(-5 + 10i)", first.multiply(second).toString())
    assertClose(5.0, ComplexNumber(3.0, 4.0).modulus())
}

private fun matrixDeterminant() {
    assertClose(-2.0, Matrix.parse("1,2;3,4").determinant())
}

private fun matrixMultiplication() {
    val result = Matrix.parse("1,2;3,4").multiply(Matrix.parse("5,6;7,8"))
    assertEquals("19 22\n43 50", result.toString())
}

private fun matrixInverse() {
    val inverse = Matrix.parse("1,2;3,4").inverse()
    assertClose(-2.0, inverse[0, 0])
    assertClose(1.0, inverse[0, 1])
    assertClose(1.5, inverse[1, 0])
    assertClose(-0.5, inverse[1, 1])
}

private fun matrixSingular() {
    var thrown = false
    try {
        Matrix.parse("1,2;2,4").inverse()
    } catch (_: IllegalArgumentException) {
        thrown = true
    }
    if (!thrown) {
        throw AssertionError("La matriz singular no fue detectada")
    }
}

private fun parserVariables() {
    val parser = ExpressionParser("x^2+1", mapOf("x" to 2.0))
    assertClose(5.0, parser.parse())
}

private fun userFunctionEvaluation() {
    val function = UserFunction("x", "x^2+1", emptyMap(), emptyMap())
    assertClose(5.0, function.evaluate(2.0))
    val parser = ExpressionParser("f(2)", emptyMap(), mapOf("f" to function))
    assertClose(5.0, parser.parse())
}

private fun derivativeCalculation() {
    val result = Calculus.derivative("x^2", "x", 3.0, emptyMap(), emptyMap())
    assertClose(6.0, result)
}

private fun integralCalculation() {
    val result = Calculus.integral("x^2", "x", 0.0, 3.0, 1000, emptyMap(), emptyMap())
    assertClose(9.0, result)
}

private fun integralSine() {
    val result = Calculus.integral("sin(x)", "x", 0.0, 180.0, 1000, emptyMap(), emptyMap())
    assertClose(360.0 / Math.PI, result)
}

private fun voiceParserNumbers() {
    assertEquals("2 + 3", VoiceParser.parse("dos mas tres"))
    assertEquals("5 * 2", VoiceParser.parse("cinco por dos"))
}

private fun voiceParserOperators() {
    assertEquals("10 / 2", VoiceParser.parse("diez entre dos"))
    assertEquals("9 - 4", VoiceParser.parse("nueve menos cuatro"))
}

private fun voiceParserAccents() {
    assertEquals("16 + 1", VoiceParser.parse("dieciséis mas uno"))
}

private fun languageSpanish() {
    assertEquals("Historial", LanguageManager.translate("es", "history"))
    assertEquals("Calcular", LanguageManager.translate("es", "calculate"))
}

private fun languageEnglish() {
    assertEquals("History", LanguageManager.translate("en", "history"))
    assertEquals("Calculate", LanguageManager.translate("en", "calculate"))
}

private fun converterArea() {
    assertClose(10000.0, UnitConverter.convertArea(1.0, "m2", "cm2"))
}

private fun converterVolume() {
    assertClose(0.001, UnitConverter.convertVolume(1.0, "l", "m3"))
}

private fun converterSpeedTime() {
    assertClose(100.0 / 3.6, UnitConverter.convertSpeed(100.0, "km/h", "m/s"))
    assertClose(60.0, UnitConverter.convertTime(1.0, "h", "min"))
}

private fun converterPressureEnergyData() {
    assertClose(100000.0, UnitConverter.convertPressure(1.0, "bar", "Pa"))
    assertClose(3600000.0, UnitConverter.convertEnergy(1.0, "kWh", "J"))
    assertClose(1000000.0, UnitConverter.convertData(1.0, "MB", "B"))
}

private fun personalizationColors() {
    if (Personalization.parseHexColor("#00696D") != 0xFF00696D.toInt()) {
        throw AssertionError("Color de acento no válido")
    }
    assertEquals("#00696D", Personalization.colorToHex(0xFF00696D.toInt()))
    if (Personalization.parseHexColor("FFFFFF") != 0xFFFFFFFF.toInt()) {
        throw AssertionError("Color blanco no válido")
    }
}

private fun personalizationColumns() {
    if (Personalization.columns(2) != 2 || Personalization.columns(4) != 4) {
        throw AssertionError("Columnas no válidas")
    }
    var thrown = false
    try {
        Personalization.columns(1)
    } catch (_: IllegalArgumentException) {
        thrown = true
    }
    if (!thrown) {
        throw AssertionError("La validación de columnas no funciono")
    }
}

private fun personalizationInvalidColor() {
    var thrown = false
    try {
        Personalization.parseHexColor("#12")
    } catch (_: IllegalArgumentException) {
        thrown = true
    }
    if (!thrown) {
        throw AssertionError("El color inválido no fue detectado")
    }
}

private fun equationLinearQuadratic() {
    assertClose(2.0, EquationSolver.solveLinear(2.0, 3.0, 7.0))
    assertEquals("[1.0, 2.0]", EquationSolver.solveQuadratic(1.0, -3.0, 2.0).toString())
}

private fun equationSystem() {
    assertEquals("(2.0, 1.0)", EquationSolver.solveSystem2(2.0, 1.0, 5.0, 1.0, -1.0, 1.0).toString())
}

private fun numericalRoots() {
    val roots = EquationSolver.numericalRoots("x^2-4", "x", -5.0, 5.0, 1000, emptyMap(), emptyMap())
    if (roots.size != 2) {
        throw AssertionError("Se esperaban dos raíces")
    }
    assertClose(-2.0, roots[0])
    assertClose(2.0, roots[1])
}

private fun regressionLinear() {
    val result = Regression.linear(listOf(1.0, 2.0, 3.0), listOf(2.0, 4.0, 6.0))
    assertClose(2.0, result.slope)
    assertClose(0.0, result.intercept)
    assertClose(1.0, result.rSquared)
}

private fun confidenceInterval() {
    val interval = Regression.confidenceInterval(listOf(1.0, 2.0, 3.0, 4.0, 5.0))
    if (interval.first >= 3.0 || interval.second <= 3.0) {
        throw AssertionError("El intervalo de confianza no es válido")
    }
}

private fun matrixAdvanced() {
    assertEquals("1 3\n2 4", Matrix.parse("1,2;3,4").transpose().toString())
    assertClose(5.0, Matrix.parse("1,2;3,4").trace())
    assertEquals("(2.0, 3.0)", Matrix.parse("2,0;0,3").eigenvalues2x2().toString())
}

private fun voiceExpanded() {
    assertEquals("30 + 5", VoiceParser.parse("treinta mas cinco"))
    assertEquals("5 * 2", VoiceParser.parse("cinco veces dos"))
    assertEquals("1.5", VoiceParser.parse("uno punto cinco"))
}

private fun languageMenu() {
    assertEquals("Equations", LanguageManager.translate("en", "menu_equations"))
    assertEquals("Regresión", LanguageManager.translate("es", "menu_regression"))
}

private fun backupCrypto() {
    val encrypted = BackupCrypto.encrypt("hola", "secreto")
    assertEquals("hola", BackupCrypto.decrypt(encrypted, "secreto"))
    var thrown = false
    try {
        BackupCrypto.decrypt(encrypted, "incorrecta")
    } catch (_: Exception) {
        thrown = true
    }
    if (!thrown) {
        throw AssertionError("La contraseña incorrecta no fue detectada")
    }
}

private fun csvBackup() {
    val history = listOf("2 + 3 = 5", "1,2 = 3")
    val csv = CsvBackup.toCsv(history)
    if (CsvBackup.fromCsv(csv) != history) {
        throw AssertionError("El CSV no mantiene el historial")
    }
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
