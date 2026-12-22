package com.alan.calculadora

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.GradientDrawable
import android.hardware.biometrics.BiometricPrompt
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.speech.RecognizerIntent
import android.text.InputType
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.ArrayList
import java.util.Calendar
import java.util.concurrent.Executor

class MainActivity : Activity() {
    private lateinit var engine: CalculatorEngine
    private lateinit var display: TextView
    private lateinit var expressionView: TextView
    private lateinit var grid: GridLayout
    private lateinit var scientificButton: Button
    private lateinit var preferences: SharedPreferences
    private var themeMode = 0
    private var language = "es"
    private var presentationMode = false
    private var autoTheme = false
    private var lockEnabled = false
    private var lockPin = ""
    private var accentColor = 0xFF00696D.toInt()
    private var backgroundMode = 0
    private var backgroundColor = 0xFFFFFFFF.toInt()
    private var buttonColumns = 4
    private var buttonOrderMode = 0
    private var fontSizeMode = 1
    private var spacingMode = 1
    private var soundEnabled = false
    private var hapticEnabled = false
    private var gestureLeftAction = "clear"
    private var gestureRightAction = "copy"
    private var widgetColor = 0xFF00696D.toInt()
    private var widgetShowResult = true
    private var oneHandedMode = false
    private var toneGenerator: ToneGenerator? = null
    private var biometricEnabled = false
    private var pendingCsvBackup: String? = null
    private var pendingImageBytes: ByteArray? = null
    private var lastGraphExpression = "x^2"
    private var lastGraphVariable = "x"
    private var scientificMode = false
    private val history = ArrayList<String>()
    private val variables = HashMap<String, Double>()
    private val userFunctions = HashMap<String, UserFunction>()
    private var pendingBackupJson: String? = null
    private var recordedCalculationCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        preferences = getSharedPreferences("calculadora", MODE_PRIVATE)
        themeMode = preferences.getInt("theme_mode", 0)
        language = preferences.getString("language", "es") ?: "es"
        presentationMode = preferences.getBoolean("presentation_mode", false)
        autoTheme = preferences.getBoolean("auto_theme", false)
        lockEnabled = preferences.getBoolean("lock_enabled", false)
        lockPin = preferences.getString("lock_pin", "") ?: ""
        biometricEnabled = preferences.getBoolean("biometric_enabled", false)
        accentColor = Personalization.parseHexColor(preferences.getString("accent_color", "#00696D") ?: "#00696D")
        backgroundMode = preferences.getInt("background_mode", 0)
        backgroundColor = Personalization.parseHexColor(preferences.getString("background_color", "#FFFFFF") ?: "#FFFFFF")
        buttonColumns = Personalization.columns(preferences.getInt("button_columns", 4))
        buttonOrderMode = preferences.getInt("button_order_mode", 0)
        fontSizeMode = preferences.getInt("font_size_mode", 1)
        spacingMode = preferences.getInt("spacing_mode", 1)
        soundEnabled = preferences.getBoolean("sound_enabled", false)
        hapticEnabled = preferences.getBoolean("haptic_enabled", false)
        gestureLeftAction = preferences.getString("gesture_left", "clear") ?: "clear"
        gestureRightAction = preferences.getString("gesture_right", "copy") ?: "copy"
        widgetColor = Personalization.parseHexColor(preferences.getString("widget_color", "#00696D") ?: "#00696D")
        widgetShowResult = preferences.getBoolean("widget_show_result", true)
        oneHandedMode = preferences.getBoolean("one_handed_mode", false)
        if (soundEnabled) {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        }
        if (autoTheme) {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            themeMode = if (hour >= 6 && hour < 18) 0 else 1
        }
        when (themeMode) {
            0 -> setTheme(R.style.AppTheme)
            1 -> setTheme(R.style.AppThemeDark)
            2 -> setTheme(R.style.AppThemeHighContrast)
            3 -> setTheme(R.style.AppThemeOled)
            4 -> setTheme(R.style.AppThemeDaltonism)
        }
        super.onCreate(savedInstanceState)
        engine = CalculatorEngine()
        loadHistory()

        val scrollView = ScrollView(this)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(12), dp(12), dp(12), dp(12))
        when (backgroundMode) {
            1 -> root.setBackgroundColor(backgroundColor)
            2 -> root.setBackground(GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(backgroundColor, accentColor)))
        }
        if (oneHandedMode) {
            root.gravity = Gravity.BOTTOM
        }
        scrollView.addView(root)

        val topBar = LinearLayout(this)
        topBar.orientation = LinearLayout.HORIZONTAL
        root.addView(topBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        addTopButton(topBar, t("history"), ACTION_HISTORY)
        scientificButton = addTopButton(topBar, if (scientificMode) t("basic") else t("scientific"), ACTION_SCIENTIFIC)
        addTopButton(topBar, if (themeMode == 0) t("dark") else t("light"), ACTION_THEME)
        addTopButton(topBar, t("copy"), ACTION_COPY)
        addTopButton(topBar, t("more"), ACTION_MORE)

        val fontScale = when (fontSizeMode) {
            0 -> 0.8f
            1 -> 1.0f
            2 -> 1.2f
            3 -> 1.4f
            else -> 1.0f
        }
        expressionView = TextView(this)
        expressionView.contentDescription = "Expresión actual"
        expressionView.setTextColor(accentColor)
        expressionView.textSize = (if (presentationMode) 24f else 18f) * fontScale
        expressionView.gravity = Gravity.END
        expressionView.isSingleLine = true
        expressionView.setPadding(dp(8), dp(8), dp(8), dp(8))
        root.addView(expressionView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36)))

        display = TextView(this)
        display.contentDescription = "Resultado"
        display.setTextColor(accentColor)
        display.textSize = (if (presentationMode) 56f else 42f) * fontScale
        display.gravity = Gravity.END or Gravity.BOTTOM
        display.isSingleLine = true
        display.setPadding(dp(8), dp(8), dp(8), dp(8))
        root.addView(display, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(100)))
        setupGestures(display)

        grid = GridLayout(this)
        grid.columnCount = 4
        root.addView(grid, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        buildGrid()
        updateDisplays()
        setContentView(scrollView)
        CalculatorWidgetProvider.updateWidget(this)
        if (lockEnabled) {
            if (biometricEnabled && Build.VERSION.SDK_INT >= 30) {
                showBiometricPrompt()
            } else {
                showLockDialog()
            }
        }
    }

    private fun addTopButton(bar: LinearLayout, label: String, action: Int): Button {
        val button = Button(this)
        button.text = label
        button.contentDescription = label
        button.textSize = 11f
        button.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                handleTopAction(action)
            }
        })
        val params = LinearLayout.LayoutParams(0, dp(56), 1f)
        params.setMargins(dp(2), dp(2), dp(2), dp(2))
        bar.addView(button, params)
        return button
    }

    private fun handleTopAction(action: Int) {
        when (action) {
            ACTION_HISTORY -> showHistory()
            ACTION_SCIENTIFIC -> {
                scientificMode = !scientificMode
                scientificButton.text = if (scientificMode) "Básica" else "Científica"
                buildGrid()
            }
            ACTION_THEME -> {
                themeMode = if (themeMode == 0) 1 else 0
                autoTheme = false
                preferences.edit().putInt("theme_mode", themeMode).putBoolean("auto_theme", false).apply()
                recreate()
            }
            ACTION_COPY -> copyResult()
            ACTION_MORE -> showMoreDialog()
        }
    }

    private fun buildGrid() {
        grid.removeAllViews()
        grid.columnCount = buttonColumns
        val labels = if (scientificMode) {
            listOf("C", "⌫", "%", "÷", "√", "x²", "xʸ", "π", "sin", "cos", "tan", "log", "7", "8", "9", "×", "4", "5", "6", "−", "1", "2", "3", "+", "0", ".", "=")
        } else {
            listOf("C", "⌫", "%", "÷", "7", "8", "9", "×", "4", "5", "6", "−", "1", "2", "3", "+", "0", ".", "=")
        }
        val orderedLabels = when (buttonOrderMode) {
            1 -> {
                val result = ArrayList<String>()
                val operators = listOf("C", "⌫", "%", "÷", "×", "−", "+", "=", ".")
                for (label in operators) {
                    if (labels.contains(label)) {
                        result.add(label)
                    }
                }
                for (label in labels) {
                    if (!operators.contains(label)) {
                        result.add(label)
                    }
                }
                result
            }
            2 -> {
                val result = ArrayList<String>()
                val operators = listOf("C", "⌫", "%", "÷", "×", "−", "+", "=", ".")
                for (label in labels) {
                    if (!operators.contains(label)) {
                        result.add(label)
                    }
                }
                for (label in operators) {
                    if (labels.contains(label)) {
                        result.add(label)
                    }
                }
                result
            }
            else -> labels
        }
        for (i in orderedLabels.indices) {
            val row = i / buttonColumns
            val column = i % buttonColumns
            addButton(grid, row, column, 1, orderedLabels[i])
        }
        grid.rowCount = (orderedLabels.size + buttonColumns - 1) / buttonColumns
    }

    private fun addButton(grid: GridLayout, row: Int, column: Int, span: Int, label: String) {
        val button = Button(this)
        button.text = label
        button.contentDescription = label
        val fontScale = when (fontSizeMode) {
            0 -> 0.8f
            1 -> 1.0f
            2 -> 1.2f
            3 -> 1.4f
            else -> 1.0f
        }
        button.textSize = (if (presentationMode) 32f else 24f) * fontScale
        button.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                if (soundEnabled) {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP)
                }
                if (hapticEnabled) {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }
                handleClick((view as Button).text.toString())
            }
        })

        val params = GridLayout.LayoutParams()
        params.rowSpec = GridLayout.spec(row)
        params.columnSpec = GridLayout.spec(column, span, 1f)
        params.width = 0
        params.height = if (oneHandedMode) dp(80) else dp(64)
        val spacing = when (spacingMode) {
            0 -> 2
            1 -> 4
            2 -> 8
            else -> 4
        }
        params.setMargins(dp(spacing), dp(spacing), dp(spacing), dp(spacing))
        grid.addView(button, params)
    }

    private fun handleClick(label: String) {
        when (label) {
            "C" -> engine.clear()
            "⌫" -> engine.backspace()
            "%" -> engine.percent()
            "÷" -> engine.setOperation("/")
            "×" -> engine.setOperation("*")
            "−" -> engine.setOperation("-")
            "+" -> engine.setOperation("+")
            "=" -> engine.pressEquals()
            "." -> engine.inputDot()
            "√" -> engine.applyUnary("sqrt")
            "x²" -> engine.applyUnary("square")
            "xʸ" -> engine.setOperation("^")
            "π" -> engine.inputConstant(Math.PI)
            "sin" -> engine.applyUnary("sin")
            "cos" -> engine.applyUnary("cos")
            "tan" -> engine.applyUnary("tan")
            "log" -> engine.applyUnary("log")
            else -> {
                if (label.length == 1 && label[0].isDigit()) {
                    engine.inputDigit(label[0])
                }
            }
        }
        updateDisplays()
        recordCalculation()
    }

    private fun updateDisplays() {
        display.text = engine.display
        val currentExpression = engine.expression
        expressionView.text = if (currentExpression.isEmpty()) " " else currentExpression
    }

    private fun showHistory() {
        val message = if (history.isEmpty()) {
            "Sin cálculos guardados."
        } else {
            val builder = StringBuilder()
            for (i in history.indices) {
                if (i > 0) {
                    builder.append('\n')
                }
                builder.append(history[i])
            }
            builder.toString()
        }
        AlertDialog.Builder(this)
            .setTitle("Historial")
            .setMessage(message)
            .setPositiveButton(t("close"), null)
            .setNeutralButton("Borrar", object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface?, which: Int) {
                    history.clear()
                    saveHistory()
                }
            })
            .show()
    }

    private fun copyResult() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Resultado", display.text))
        Toast.makeText(this, "Resultado copiado", Toast.LENGTH_SHORT).show()
    }

    private fun addHistory(entry: String) {
        history.add(0, entry)
        if (history.size > 50) {
            history.removeAt(history.size - 1)
        }
        saveHistory()
    }

    private fun saveHistory() {
        val builder = StringBuilder()
        for (entry in history) {
            if (builder.length > 0) {
                builder.append('\n')
            }
            builder.append(entry)
        }
        preferences.edit().putString("history", builder.toString()).apply()
    }

    private fun loadHistory() {
        val saved = preferences.getString("history", "")
        if (!saved.isNullOrEmpty()) {
            history.addAll(saved.split("\n"))
        }
    }

    private fun menuOptions(): Array<CharSequence> {
        return arrayOf(
            t("menu_expression"), t("menu_finance"), t("menu_statistics"), t("menu_permutations"),
            t("menu_converter"), t("menu_fractions"), t("menu_bases"), t("menu_complex"),
            t("menu_matrices"), t("menu_variables"), t("menu_calculus"), t("menu_graph"),
            t("menu_voice"), t("menu_export"), t("menu_import"), t("menu_language"),
            t("menu_themes"), t("menu_presentation"), t("menu_auto_theme"), t("menu_lock"),
            t("menu_customize"), t("menu_equations"), t("menu_system"), t("menu_roots"),
            t("menu_regression"), t("menu_export_csv"), t("menu_import_csv"), t("menu_export_graph")
        )
    }

    private fun showMoreDialog() {
        val options = menuOptions()
        AlertDialog.Builder(this)
            .setTitle("Más")
            .setItems(options, object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface?, which: Int) {
                    when (which) {
                        0 -> this@MainActivity.showExpressionDialog()
                        1 -> this@MainActivity.showFinancialDialog()
                        2 -> this@MainActivity.showStatisticsDialog()
                        3 -> this@MainActivity.showCombinatoricsDialog()
                        4 -> this@MainActivity.showConverterDialog()
                        5 -> this@MainActivity.showFractionsDialog()
                        6 -> this@MainActivity.showBasesDialog()
                        7 -> this@MainActivity.showComplexDialog()
                        8 -> this@MainActivity.showMatrixDialog()
                        9 -> this@MainActivity.showVariablesDialog()
                        10 -> this@MainActivity.showCalculusDialog()
                        11 -> this@MainActivity.showGraphDialog()
                        12 -> this@MainActivity.startVoiceRecognition()
                        13 -> this@MainActivity.exportBackup()
                        14 -> this@MainActivity.importBackup()
                        15 -> this@MainActivity.showLanguageDialog()
                        16 -> this@MainActivity.showThemesDialog()
                        17 -> this@MainActivity.togglePresentationMode()
                        18 -> this@MainActivity.toggleAutoTheme()
                        19 -> this@MainActivity.showLockSettingsDialog()
                        20 -> this@MainActivity.showCustomizationDialog()
                        21 -> this@MainActivity.showEquationsDialog()
                        22 -> this@MainActivity.showSystemDialog()
                        23 -> this@MainActivity.showRootsDialog()
                        24 -> this@MainActivity.showRegressionDialog()
                        25 -> this@MainActivity.exportCsvBackup()
                        26 -> this@MainActivity.importCsvBackup()
                        27 -> this@MainActivity.exportGraphImage()
                    }
                }
            })
            .show()
    }

    private fun showExpressionDialog() {
        val input = EditText(this)
        input.hint = "Ej: (2 + 3) * 4"
        input.isSingleLine = true
        input.inputType = InputType.TYPE_CLASS_TEXT
        val dialog = AlertDialog.Builder(this)
            .setTitle("Expresión completa")
            .setView(input)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                val expression = input.text.toString().trim()
                if (expression.isEmpty()) {
                    input.error = "Escribe una expresión"
                    return
                }
                engine.evaluateExpression(expression)
                this@MainActivity.updateDisplays()
                this@MainActivity.recordCalculation()
                dialog.dismiss()
            }
        })
    }

    private fun showFinancialDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Interés compuesto", "Cuota de préstamo", "IVA", "Propina")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val valueInput = EditText(this)
        valueInput.hint = "Valor base"
        valueInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        container.addView(valueInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val percentInput = EditText(this)
        percentInput.hint = "Porcentaje"
        percentInput.inputType = valueInput.inputType
        container.addView(percentInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val termInput = EditText(this)
        termInput.hint = "Años o meses"
        termInput.inputType = valueInput.inputType
        container.addView(termInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Finanzas")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val value = valueInput.text.toString().toDouble()
                    val percent = percentInput.text.toString().toDouble()
                    val result = when (spinner.selectedItemPosition) {
                        0 -> FinancialCalculator.compoundInterest(value, percent, termInput.text.toString().toDouble())
                        1 -> FinancialCalculator.loanPayment(value, percent, termInput.text.toString().toInt())
                        2 -> FinancialCalculator.vat(value, percent)
                        3 -> FinancialCalculator.tip(value, percent)
                        else -> throw IllegalArgumentException("Opción no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: ${FinancialCalculator.format(result)}", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los valores", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showStatisticsDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val valuesInput = EditText(this)
        valuesInput.hint = "Valores separados por comas"
        valuesInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(valuesInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Media", "Mediana", "Moda", "Desviación poblacional", "Desviación muestral")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Estadística")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val values = parseValues(valuesInput.text.toString())
                    val result = when (spinner.selectedItemPosition) {
                        0 -> FinancialCalculator.format(StatisticsCalculator.mean(values))
                        1 -> FinancialCalculator.format(StatisticsCalculator.median(values))
                        2 -> formatMode(StatisticsCalculator.mode(values))
                        3 -> FinancialCalculator.format(StatisticsCalculator.standardDeviation(values, false))
                        4 -> FinancialCalculator.format(StatisticsCalculator.standardDeviation(values, true))
                        else -> throw IllegalArgumentException("Operación no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los valores", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showCombinatoricsDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val nInput = EditText(this)
        nInput.hint = "n"
        nInput.inputType = InputType.TYPE_CLASS_NUMBER
        container.addView(nInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val rInput = EditText(this)
        rInput.hint = "r"
        rInput.inputType = InputType.TYPE_CLASS_NUMBER
        container.addView(rInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Permutaciones", "Combinaciones")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Permutaciones y combinaciones")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val n = nInput.text.toString().toInt()
                    val r = rInput.text.toString().toInt()
                    val result = when (spinner.selectedItemPosition) {
                        0 -> StatisticsCalculator.permutations(n, r).toString()
                        1 -> StatisticsCalculator.combinations(n, r).toString()
                        else -> throw IllegalArgumentException("Operación no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los valores", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showConverterDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val categorySpinner = Spinner(this)
        val categories = arrayOf<CharSequence>("Longitud", "Masa", "Temperatura", "Área", "Volumen", "Velocidad", "Tiempo", "Presión", "Energía", "Datos")
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = categoryAdapter
        container.addView(categorySpinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val fromSpinner = Spinner(this)
        container.addView(fromSpinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val toSpinner = Spinner(this)
        container.addView(toSpinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val valueInput = EditText(this)
        valueInput.hint = "Valor"
        valueInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        container.addView(valueInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                this@MainActivity.updateUnitSpinners(position, fromSpinner, toSpinner)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
        updateUnitSpinners(0, fromSpinner, toSpinner)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Conversor de unidades")
            .setView(container)
            .setPositiveButton("Convertir", null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val value = valueInput.text.toString().toDouble()
                    val from = fromSpinner.selectedItem.toString()
                    val to = toSpinner.selectedItem.toString()
                    val result = when (categorySpinner.selectedItemPosition) {
                        0 -> UnitConverter.convertLength(value, from, to)
                        1 -> UnitConverter.convertMass(value, from, to)
                        2 -> UnitConverter.convertTemperature(value, from, to)
                        3 -> UnitConverter.convertArea(value, from, to)
                        4 -> UnitConverter.convertVolume(value, from, to)
                        5 -> UnitConverter.convertSpeed(value, from, to)
                        6 -> UnitConverter.convertTime(value, from, to)
                        7 -> UnitConverter.convertPressure(value, from, to)
                        8 -> UnitConverter.convertEnergy(value, from, to)
                        9 -> UnitConverter.convertData(value, from, to)
                        else -> throw IllegalArgumentException("Categoría no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: ${FinancialCalculator.format(result)} $to", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los valores", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    override fun onDestroy() {
        toneGenerator?.release()
        toneGenerator = null
        super.onDestroy()
    }

    private fun addCustomizationLabel(container: LinearLayout, text: String) {
        val textView = TextView(this)
        textView.text = text
        textView.setPadding(dp(8), dp(8), dp(8), dp(0))
        container.addView(textView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    private fun addCustomizationSpinner(container: LinearLayout, options: Array<CharSequence>, selected: Int): Spinner {
        val spinner = Spinner(this)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        if (selected in options.indices) {
            spinner.setSelection(selected)
        }
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        return spinner
    }

    private fun addCustomizationCheckBox(container: LinearLayout, text: String, checked: Boolean): CheckBox {
        val checkBox = CheckBox(this)
        checkBox.text = text
        checkBox.isChecked = checked
        container.addView(checkBox, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        return checkBox
    }

    private fun addCustomizationColorInput(container: LinearLayout, hint: String, value: String): EditText {
        val input = EditText(this)
        input.hint = hint
        input.setText(value)
        input.inputType = InputType.TYPE_CLASS_TEXT
        input.isSingleLine = true
        container.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        return input
    }

    private fun gestureActionIndex(action: String): Int {
        return when (action) {
            "clear" -> 0
            "copy" -> 1
            "mode" -> 2
            "none" -> 3
            else -> 0
        }
    }

    private fun gestureActionFromIndex(index: Int): String {
        return when (index) {
            0 -> "clear"
            1 -> "copy"
            2 -> "mode"
            3 -> "none"
            else -> "clear"
        }
    }

    private fun showEquationsDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val aInput = EditText(this)
        aInput.hint = "a"
        aInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        container.addView(aInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val bInput = EditText(this)
        bInput.hint = "b"
        bInput.inputType = aInput.inputType
        container.addView(bInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val cInput = EditText(this)
        cInput.hint = "c"
        cInput.inputType = aInput.inputType
        container.addView(cInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Ecuación lineal", "Ecuación cuadrática")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Ecuaciones")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val a = aInput.text.toString().toDouble()
                    val b = bInput.text.toString().toDouble()
                    val c = cInput.text.toString().toDouble()
                    val result = when (spinner.selectedItemPosition) {
                        0 -> FinancialCalculator.format(EquationSolver.solveLinear(a, b, c))
                        1 -> formatDoubleList(EquationSolver.solveQuadratic(a, b, c))
                        else -> throw IllegalArgumentException("Operación no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los coeficientes", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showSystemDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))
        val hints = listOf("a1", "b1", "c1", "a2", "b2", "c2")
        val inputs = ArrayList<EditText>()
        for (hint in hints) {
            val input = EditText(this)
            input.hint = hint
            input.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
            container.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            inputs.add(input)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Sistema 2x2")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val a1 = inputs[0].text.toString().toDouble()
                    val b1 = inputs[1].text.toString().toDouble()
                    val c1 = inputs[2].text.toString().toDouble()
                    val a2 = inputs[3].text.toString().toDouble()
                    val b2 = inputs[4].text.toString().toDouble()
                    val c2 = inputs[5].text.toString().toDouble()
                    val solution = EquationSolver.solveSystem2(a1, b1, c1, a2, b2, c2)
                    val result = "x = ${FinancialCalculator.format(solution.first)}, y = ${FinancialCalculator.format(solution.second)}"
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los coeficientes", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showRootsDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val expressionInput = EditText(this)
        expressionInput.hint = "Expresión, ej: x^2-4"
        expressionInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(expressionInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val variableInput = EditText(this)
        variableInput.hint = "Variable"
        variableInput.setText("x")
        variableInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(variableInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val fromInput = EditText(this)
        fromInput.hint = "Desde"
        fromInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        container.addView(fromInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val toInput = EditText(this)
        toInput.hint = "Hasta"
        toInput.inputType = fromInput.inputType
        container.addView(toInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Raíces numéricas")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val expression = expressionInput.text.toString().trim()
                    val variable = variableInput.text.toString().trim()
                    val from = fromInput.text.toString().toDouble()
                    val to = toInput.text.toString().toDouble()
                    val roots = EquationSolver.numericalRoots(
                        expression,
                        variable,
                        from,
                        to,
                        1000,
                        this@MainActivity.variables,
                        this@MainActivity.userFunctions
                    )
                    val result = if (roots.isEmpty()) "Sin raíces en el rango" else formatDoubleList(roots)
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa la expresión y el rango", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showRegressionDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val xInput = EditText(this)
        xInput.hint = "x separados por comas"
        xInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(xInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val yInput = EditText(this)
        yInput.hint = "y separados por comas"
        yInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(yInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val valuesInput = EditText(this)
        valuesInput.hint = "Valores para intervalo de confianza"
        valuesInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(valuesInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Regresión lineal", "Intervalo de confianza")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Regresión")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val result = when (spinner.selectedItemPosition) {
                        0 -> {
                            val xs = parseValues(xInput.text.toString())
                            val ys = parseValues(yInput.text.toString())
                            val regression = Regression.linear(xs, ys)
                            "Pendiente: ${FinancialCalculator.format(regression.slope)}, Intercepto: ${FinancialCalculator.format(regression.intercept)}, R²: ${FinancialCalculator.format(regression.rSquared)}"
                        }
                        1 -> {
                            val values = parseValues(valuesInput.text.toString())
                            val interval = Regression.confidenceInterval(values)
                            "[${FinancialCalculator.format(interval.first)}, ${FinancialCalculator.format(interval.second)}]"
                        }
                        else -> throw IllegalArgumentException("Operación no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los valores", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun formatDoubleList(values: List<Double>): String {
        if (values.isEmpty()) {
            return "[]"
        }
        val builder = StringBuilder("[")
        for (i in values.indices) {
            if (i > 0) {
                builder.append(", ")
            }
            builder.append(FinancialCalculator.format(values[i]))
        }
        builder.append("]")
        return builder.toString()
    }

    private fun showCustomizationDialog() {
        val scroll = ScrollView(this)
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))
        scroll.addView(container)

        addCustomizationLabel(container, "Color de acento")
        val accentInput = addCustomizationColorInput(container, "#00696D", Personalization.colorToHex(accentColor))

        addCustomizationLabel(container, "Fondo")
        val backgroundModeSpinner = addCustomizationSpinner(container, arrayOf<CharSequence>("Tema predeterminado", "Color sólido", "Degradado"), backgroundMode)
        val backgroundInput = addCustomizationColorInput(container, "Color de fondo", Personalization.colorToHex(backgroundColor))

        addCustomizationLabel(container, "Columnas")
        val columnsSpinner = addCustomizationSpinner(container, arrayOf<CharSequence>("2", "3", "4"), buttonColumns - 2)

        addCustomizationLabel(container, "Orden de botones")
        val orderSpinner = addCustomizationSpinner(container, arrayOf<CharSequence>("Estándar", "Operadores primero", "Números primero"), buttonOrderMode)

        addCustomizationLabel(container, "Tamaño de fuente")
        val fontSpinner = addCustomizationSpinner(container, arrayOf<CharSequence>("Pequeña", "Normal", "Grande", "Extra grande"), fontSizeMode)

        addCustomizationLabel(container, "Espaciado")
        val spacingSpinner = addCustomizationSpinner(container, arrayOf<CharSequence>("Compacto", "Normal", "Amplio"), spacingMode)

        val soundCheck = addCustomizationCheckBox(container, "Sonido al presionar", soundEnabled)
        val hapticCheck = addCustomizationCheckBox(container, "Vibración al presionar", hapticEnabled)

        addCustomizationLabel(container, "Gestos")
        val gestureLeftSpinner = addCustomizationSpinner(container, arrayOf<CharSequence>("Borrar", "Copiar", "Cambiar modo", "Nada"), gestureActionIndex(gestureLeftAction))
        val gestureRightSpinner = addCustomizationSpinner(container, arrayOf<CharSequence>("Borrar", "Copiar", "Cambiar modo", "Nada"), gestureActionIndex(gestureRightAction))

        addCustomizationLabel(container, "Widget")
        val widgetColorInput = addCustomizationColorInput(container, "Color del widget", Personalization.colorToHex(widgetColor))
        val widgetShowCheck = addCustomizationCheckBox(container, "Mostrar resultado en el widget", widgetShowResult)
        val oneHandedCheck = addCustomizationCheckBox(container, "Modo una mano", oneHandedMode)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Personalizar")
            .setView(scroll)
            .setPositiveButton("Aplicar", null)
            .setNegativeButton("Restaurar", null)
            .setNeutralButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    accentColor = Personalization.parseHexColor(accentInput.text.toString())
                    backgroundMode = backgroundModeSpinner.selectedItemPosition
                    backgroundColor = Personalization.parseHexColor(backgroundInput.text.toString())
                    buttonColumns = Personalization.columns(columnsSpinner.selectedItemPosition + 2)
                    buttonOrderMode = orderSpinner.selectedItemPosition
                    fontSizeMode = fontSpinner.selectedItemPosition
                    spacingMode = spacingSpinner.selectedItemPosition
                    soundEnabled = soundCheck.isChecked
                    hapticEnabled = hapticCheck.isChecked
                    gestureLeftAction = gestureActionFromIndex(gestureLeftSpinner.selectedItemPosition)
                    gestureRightAction = gestureActionFromIndex(gestureRightSpinner.selectedItemPosition)
                    widgetColor = Personalization.parseHexColor(widgetColorInput.text.toString())
                    widgetShowResult = widgetShowCheck.isChecked
                    oneHandedMode = oneHandedCheck.isChecked
                    preferences.edit()
                        .putString("accent_color", Personalization.colorToHex(accentColor))
                        .putInt("background_mode", backgroundMode)
                        .putString("background_color", Personalization.colorToHex(backgroundColor))
                        .putInt("button_columns", buttonColumns)
                        .putInt("button_order_mode", buttonOrderMode)
                        .putInt("font_size_mode", fontSizeMode)
                        .putInt("spacing_mode", spacingMode)
                        .putBoolean("sound_enabled", soundEnabled)
                        .putBoolean("haptic_enabled", hapticEnabled)
                        .putString("gesture_left", gestureLeftAction)
                        .putString("gesture_right", gestureRightAction)
                        .putString("widget_color", Personalization.colorToHex(widgetColor))
                        .putBoolean("widget_show_result", widgetShowResult)
                        .putBoolean("one_handed_mode", oneHandedMode)
                        .apply()
                    dialog.dismiss()
                    recreate()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los colores", Toast.LENGTH_SHORT).show()
                }
            }
        })
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                resetCustomization()
                dialog.dismiss()
            }
        })
    }

    private fun resetCustomization() {
        val keys = listOf(
            "accent_color", "background_mode", "background_color", "button_columns", "button_order_mode",
            "font_size_mode", "spacing_mode", "sound_enabled", "haptic_enabled", "gesture_left",
            "gesture_right", "widget_color", "widget_show_result", "one_handed_mode"
        )
        for (key in keys) {
            preferences.edit().remove(key).apply()
        }
        recreate()
    }

    private fun togglePresentationMode() {
        presentationMode = !presentationMode
        preferences.edit().putBoolean("presentation_mode", presentationMode).apply()
        recreate()
    }

    private fun toggleAutoTheme() {
        autoTheme = !autoTheme
        preferences.edit().putBoolean("auto_theme", autoTheme).apply()
        recreate()
    }

    private fun showLockSettingsDialog() {
        if (lockEnabled) {
            val dialog = AlertDialog.Builder(this)
                .setTitle("Bloqueo")
                .setMessage("El bloqueo está activo")
                .setPositiveButton("Desactivar", null)
                .setNegativeButton(t("cancel"), null)
                .create()
            dialog.show()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    lockEnabled = false
                    biometricEnabled = false
                    preferences.edit().putBoolean("lock_enabled", false).putBoolean("biometric_enabled", false).apply()
                    dialog.dismiss()
                }
            })
        } else {
            val container = LinearLayout(this)
            container.orientation = LinearLayout.VERTICAL
            container.setPadding(dp(16), dp(8), dp(16), dp(8))
            val input = EditText(this)
            input.hint = "PIN de al menos 4 dígitos"
            input.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            input.isSingleLine = true
            container.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            val biometricCheck = CheckBox(this)
            biometricCheck.text = "Usar biometría (si está disponible)"
            biometricCheck.isChecked = biometricEnabled
            container.addView(biometricCheck, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            val dialog = AlertDialog.Builder(this)
                .setTitle("Activar bloqueo")
                .setView(container)
                .setPositiveButton("Guardar", null)
                .setNegativeButton(t("cancel"), null)
                .create()
            dialog.show()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    val pin = input.text.toString()
                    if (pin.length < 4) {
                        input.error = "PIN demasiado corto"
                        return
                    }
                    lockEnabled = true
                    lockPin = pin
                    biometricEnabled = biometricCheck.isChecked
                    preferences.edit()
                        .putBoolean("lock_enabled", true)
                        .putString("lock_pin", pin)
                        .putBoolean("biometric_enabled", biometricEnabled)
                        .apply()
                    dialog.dismiss()
                }
            })
        }
    }

    private fun showLockDialog() {
        val input = EditText(this)
        input.hint = "PIN"
        input.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        input.isSingleLine = true
        val dialog = AlertDialog.Builder(this)
            .setTitle("Introduce el PIN")
            .setView(input)
            .setPositiveButton("Desbloquear", null)
            .setNegativeButton("Salir", null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                if (input.text.toString() == lockPin) {
                    dialog.dismiss()
                } else {
                    input.error = "PIN incorrecto"
                    input.text.clear()
                }
            }
        })
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                finish()
            }
        })
    }

    private fun performGestureAction(action: String) {
        when (action) {
            "clear" -> {
                engine.clear()
                updateDisplays()
            }
            "copy" -> copyResult()
            "mode" -> {
                scientificMode = !scientificMode
                scientificButton.text = if (scientificMode) t("basic") else t("scientific")
                buildGrid()
            }
            "none" -> {
            }
        }
    }

    private fun setupGestures(view: View) {
        var startX = 0f
        var startY = 0f
        var startTime = 0L
        view.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.x
                        startY = event.y
                        startTime = System.currentTimeMillis()
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        val dx = event.x - startX
                        val dy = event.y - startY
                        val duration = System.currentTimeMillis() - startTime
                        if (duration < 500 && Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 100) {
                            performGestureAction(if (dx < 0) gestureLeftAction else gestureRightAction)
                            return true
                        }
                    }
                }
                return false
            }
        })
    }

    private fun showLanguageDialog() {
        val options = arrayOf<CharSequence>("Español", "English")
        AlertDialog.Builder(this)
            .setTitle("Idioma")
            .setItems(options, object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface?, which: Int) {
                    language = if (which == 0) "es" else "en"
                    preferences.edit().putString("language", language).apply()
                    recreate()
                }
            })
            .show()
    }

    private fun showThemesDialog() {
        val options = arrayOf<CharSequence>("Claro", "Oscuro", "Alto contraste", "OLED", "Daltonismo")
        AlertDialog.Builder(this)
            .setTitle("Temas")
            .setItems(options, object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface?, which: Int) {
                    themeMode = which
                    preferences.edit().putInt("theme_mode", themeMode).apply()
                    recreate()
                }
            })
            .show()
    }

    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Di una operación")
        try {
            startActivityForResult(intent, VOICE_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Reconocimiento de voz no disponible", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportBackup() {
        val input = EditText(this)
        input.hint = "Contraseña para cifrar"
        input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        input.isSingleLine = true
        val dialog = AlertDialog.Builder(this)
            .setTitle("Cifrar copia de seguridad")
            .setView(input)
            .setPositiveButton("Continuar", null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                val password = input.text.toString()
                if (password.isEmpty()) {
                    input.error = "Contraseña requerida"
                    return
                }
                val json = JSONObject()
                json.put("theme_mode", themeMode)
                val array = JSONArray()
                for (entry in history) {
                    array.put(entry)
                }
                json.put("history", array)
                val encrypted = BackupCrypto.encrypt(json.toString(), password)
                startExport(encrypted, "text/plain", EXPORT_REQUEST_CODE)
                dialog.dismiss()
            }
        })
    }

    private fun startExport(content: String, mimeType: String, requestCode: Int) {
        if (requestCode == EXPORT_CSV_REQUEST_CODE) {
            pendingCsvBackup = content
        } else {
            pendingBackupJson = content
        }
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT)
        intent.setType(mimeType)
        intent.putExtra(Intent.EXTRA_TITLE, if (requestCode == EXPORT_CSV_REQUEST_CODE) "calculadora-backup.csv" else "calculadora-backup.json")
        try {
            startActivityForResult(intent, requestCode)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No se puede exportar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportCsvBackup() {
        val content = CsvBackup.toCsv(history)
        startExport(content, "text/csv", EXPORT_CSV_REQUEST_CODE)
    }

    private fun importCsvBackup() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.setType("text/csv")
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        try {
            startActivityForResult(intent, IMPORT_CSV_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No se puede importar CSV", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportGraphImage() {
        val bitmap = Bitmap.createBitmap(600, 400, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val graphView = FunctionGraphView(this)
        graphView.setExpression(lastGraphExpression, lastGraphVariable, variables, userFunctions)
        graphView.layout(0, 0, 600, 400)
        graphView.draw(canvas)
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        pendingImageBytes = stream.toByteArray()
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT)
        intent.setType("image/png")
        intent.putExtra(Intent.EXTRA_TITLE, "grafica.png")
        try {
            startActivityForResult(intent, EXPORT_IMAGE_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No se puede exportar la gráfica", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showBiometricPrompt() {
        val executor = object : Executor {
            override fun execute(command: Runnable) {
                runOnUiThread(command)
            }
        }
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                Toast.makeText(this@MainActivity, errString, Toast.LENGTH_SHORT).show()
                showLockDialog()
            }

            override fun onAuthenticationFailed() {
                Toast.makeText(this@MainActivity, "Huella no reconocida", Toast.LENGTH_SHORT).show()
            }
        }
        val prompt = BiometricPrompt.Builder(this)
            .setTitle("Desbloquear calculadora")
            .setNegativeButton("Cancelar", executor, object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface?, which: Int) {
                    showLockDialog()
                }
            })
            .setDeviceCredentialAllowed(true)
            .build()
        prompt.authenticate(CancellationSignal(), executor, callback)
    }

    private fun showDecryptPasswordDialog(encrypted: String) {
        val input = EditText(this)
        input.hint = "Contraseña para descifrar"
        input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        input.isSingleLine = true
        val dialog = AlertDialog.Builder(this)
            .setTitle("Descifrar copia de seguridad")
            .setView(input)
            .setPositiveButton("Descifrar", null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val json = BackupCrypto.decrypt(encrypted, input.text.toString())
                    importBackupJson(json)
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Contraseña incorrecta", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun importBackup() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.setType("text/plain")
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        try {
            startActivityForResult(intent, IMPORT_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No se puede importar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun importBackupJson(json: String) {
        val obj = JSONObject(json)
        themeMode = obj.optInt("theme_mode", if (obj.optBoolean("dark_mode", false)) 1 else 0)
        history.clear()
        val array = obj.optJSONArray("history")
        if (array != null) {
            for (i in 0 until array.length()) {
                history.add(array.getString(i))
            }
        }
        preferences.edit().putInt("theme_mode", themeMode).apply()
        saveHistory()
        recreate()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) {
            return
        }
        when (requestCode) {
            VOICE_REQUEST_CODE -> {
                val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                if (!results.isNullOrEmpty()) {
                    val spoken = results[0]
                    val expression = VoiceParser.parse(spoken)
                    engine.evaluateExpression(expression, variables, userFunctions)
                    updateDisplays()
                    recordCalculation()
                    if (engine.display == "Error") {
                        Toast.makeText(this, "No entendí: $spoken", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            EXPORT_REQUEST_CODE -> {
                val uri = data?.data
                val content = pendingBackupJson
                if (uri != null && content != null) {
                    writeContent(uri, content)
                }
                pendingBackupJson = null
            }
            EXPORT_CSV_REQUEST_CODE -> {
                val uri = data?.data
                val content = pendingCsvBackup
                if (uri != null && content != null) {
                    writeContent(uri, content)
                }
                pendingCsvBackup = null
            }
            EXPORT_IMAGE_REQUEST_CODE -> {
                val uri = data?.data
                val bytes = pendingImageBytes
                if (uri != null && bytes != null) {
                    try {
                        val output = contentResolver.openOutputStream(uri)
                        if (output != null) {
                            try {
                                output.write(bytes)
                            } finally {
                                output.close()
                            }
                        }
                        Toast.makeText(this, "Gráfica exportada", Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(this, "No se pudo exportar la gráfica", Toast.LENGTH_SHORT).show()
                    }
                }
                pendingImageBytes = null
            }
            IMPORT_REQUEST_CODE -> {
                val uri = data?.data
                if (uri != null) {
                    try {
                        val input = contentResolver.openInputStream(uri)
                        if (input != null) {
                            val encrypted = try {
                                input.bufferedReader(Charsets.UTF_8).readText()
                            } finally {
                                input.close()
                            }
                            showDecryptPasswordDialog(encrypted)
                        }
                    } catch (_: Exception) {
                        Toast.makeText(this, "No se pudo importar", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            IMPORT_CSV_REQUEST_CODE -> {
                val uri = data?.data
                if (uri != null) {
                    try {
                        val input = contentResolver.openInputStream(uri)
                        if (input != null) {
                            val csv = try {
                                input.bufferedReader(Charsets.UTF_8).readText()
                            } finally {
                                input.close()
                            }
                            history.clear()
                            history.addAll(CsvBackup.fromCsv(csv))
                            saveHistory()
                            Toast.makeText(this, "Copia CSV importada", Toast.LENGTH_SHORT).show()
                            recreate()
                        }
                    } catch (_: Exception) {
                        Toast.makeText(this, "No se pudo importar CSV", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun writeContent(uri: Uri, content: String) {
        try {
            val output = contentResolver.openOutputStream(uri)
            if (output != null) {
                try {
                    output.write(content.toByteArray(Charsets.UTF_8))
                } finally {
                    output.close()
                }
            }
            Toast.makeText(this, "Copia exportada", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "No se pudo exportar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showVariablesDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val definitionInput = EditText(this)
        definitionInput.hint = "Definir: x=5 o f(x)=x^2+1"
        definitionInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(definitionInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val expressionInput = EditText(this)
        expressionInput.hint = "Expresión: f(2)+x"
        expressionInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(expressionInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Variables y funciones")
            .setView(container)
            .setPositiveButton("Ejecutar", null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val definition = definitionInput.text.toString().trim()
                    if (definition.isNotEmpty()) {
                        this@MainActivity.parseDefinition(definition)
                    }
                    val expression = expressionInput.text.toString().trim()
                    if (expression.isNotEmpty()) {
                        this@MainActivity.engine.evaluateExpression(
                            expression,
                            this@MainActivity.variables,
                            this@MainActivity.userFunctions
                        )
                        this@MainActivity.updateDisplays()
                        this@MainActivity.recordCalculation()
                    }
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa la definición o expresión", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun parseDefinition(definition: String) {
        val separator = definition.indexOf('=')
        if (separator <= 0 || separator == definition.length - 1) {
            throw IllegalArgumentException("Definición no válida")
        }
        val left = definition.substring(0, separator).trim()
        val right = definition.substring(separator + 1).trim()
        val open = left.indexOf('(')
        if (open >= 0) {
            val close = left.indexOf(')', open + 1)
            if (close < 0 || close != left.length - 1) {
                throw IllegalArgumentException("Función no válida")
            }
            val name = left.substring(0, open).trim()
            val parameter = left.substring(open + 1, close).trim()
            if (!isIdentifier(name) || !isIdentifier(parameter)) {
                throw IllegalArgumentException("Nombre de función no válido")
            }
            userFunctions[name] = UserFunction(
                parameter,
                right,
                HashMap<String, Double>(variables),
                HashMap<String, UserFunction>(userFunctions)
            )
        } else {
            if (!isIdentifier(left)) {
                throw IllegalArgumentException("Nombre de variable no válido")
            }
            val value = ExpressionParser(right, variables, userFunctions).parse()
            variables[left] = value
        }
    }

    private fun isIdentifier(text: String): Boolean {
        if (text.isEmpty()) {
            return false
        }
        if (!text[0].isLetter() && text[0] != '_') {
            return false
        }
        for (i in 1 until text.length) {
            if (!text[i].isLetterOrDigit() && text[i] != '_') {
                return false
            }
        }
        return true
    }

    private fun showCalculusDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val expressionInput = EditText(this)
        expressionInput.hint = "Expresión, ej: x^2"
        expressionInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(expressionInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val variableInput = EditText(this)
        variableInput.hint = "Variable"
        variableInput.setText("x")
        variableInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(variableInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val fromInput = EditText(this)
        fromInput.hint = "x o desde"
        fromInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        container.addView(fromInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val toInput = EditText(this)
        toInput.hint = "Hasta (integral)"
        toInput.inputType = fromInput.inputType
        container.addView(toInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Derivada en x", "Integral de a a b")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Cálculo")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val expression = expressionInput.text.toString().trim()
                    val variable = variableInput.text.toString().trim()
                    if (expression.isEmpty() || variable.isEmpty()) {
                        throw IllegalArgumentException("Expresión o variable vacía")
                    }
                    val result = when (spinner.selectedItemPosition) {
                        0 -> {
                            val x = fromInput.text.toString().toDouble()
                            FinancialCalculator.format(
                                Calculus.derivative(
                                    expression,
                                    variable,
                                    x,
                                    this@MainActivity.variables,
                                    this@MainActivity.userFunctions
                                )
                            )
                        }
                        1 -> {
                            val from = fromInput.text.toString().toDouble()
                            val to = toInput.text.toString().toDouble()
                            FinancialCalculator.format(
                                Calculus.integral(
                                    expression,
                                    variable,
                                    from,
                                    to,
                                    1000,
                                    this@MainActivity.variables,
                                    this@MainActivity.userFunctions
                                )
                            )
                        }
                        else -> throw IllegalArgumentException("Operación no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa la expresión y los valores", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showGraphDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val expressionInput = EditText(this)
        expressionInput.hint = "Gráfica, ej: x^2"
        expressionInput.setText("x^2")
        expressionInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(expressionInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val variableInput = EditText(this)
        variableInput.hint = "Variable"
        variableInput.setText("x")
        variableInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(variableInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val graphView = FunctionGraphView(this)
        container.addView(graphView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(300)))

        val drawButton = Button(this)
        drawButton.text = "Dibujar"
        drawButton.textSize = 14f
        drawButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    lastGraphExpression = expressionInput.text.toString().trim()
                    lastGraphVariable = variableInput.text.toString().trim()
                    graphView.setExpression(
                        lastGraphExpression,
                        lastGraphVariable,
                        this@MainActivity.variables,
                        this@MainActivity.userFunctions
                    )
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa la expresión", Toast.LENGTH_SHORT).show()
                }
            }
        })
        container.addView(drawButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        lastGraphExpression = "x^2"
        lastGraphVariable = "x"
        graphView.setExpression(lastGraphExpression, lastGraphVariable, variables, userFunctions)
        AlertDialog.Builder(this)
            .setTitle("Gráfica")
            .setView(container)
            .setPositiveButton(t("close"), null)
            .show()
    }

    private fun showFractionsDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val firstInput = EditText(this)
        firstInput.hint = "Primera fracción, ej: 1/2"
        firstInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(firstInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val secondInput = EditText(this)
        secondInput.hint = "Segunda fracción, ej: 1/3"
        secondInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(secondInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Suma", "Resta", "Multiplicación", "División")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Fracciones")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val first = Fraction.parse(firstInput.text.toString())
                    val second = Fraction.parse(secondInput.text.toString())
                    val result = when (spinner.selectedItemPosition) {
                        0 -> first.add(second).toString()
                        1 -> first.subtract(second).toString()
                        2 -> first.multiply(second).toString()
                        3 -> first.divide(second).toString()
                        else -> throw IllegalArgumentException("Operación no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa las fracciones", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showBasesDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val valueInput = EditText(this)
        valueInput.hint = "Valor"
        valueInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(valueInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val bases = arrayOf<CharSequence>("10", "2", "8", "16")
        val fromSpinner = Spinner(this)
        val fromAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, bases)
        fromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        fromSpinner.adapter = fromAdapter
        container.addView(fromSpinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val toSpinner = Spinner(this)
        val toAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, bases)
        toAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        toSpinner.adapter = toAdapter
        toSpinner.setSelection(1)
        container.addView(toSpinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Bases numéricas")
            .setView(container)
            .setPositiveButton("Convertir", null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val fromBase = fromSpinner.selectedItem.toString().toInt()
                    val toBase = toSpinner.selectedItem.toString().toInt()
                    val value = BaseConverter.fromBase(valueInput.text.toString(), fromBase)
                    val result = BaseConverter.toBase(value, toBase)
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa el valor y las bases", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showComplexDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val firstInput = EditText(this)
        firstInput.hint = "Primer complejo: real,imag"
        firstInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(firstInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val secondInput = EditText(this)
        secondInput.hint = "Segundo complejo: real,imag"
        secondInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(secondInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Suma", "Resta", "Multiplicación", "División", "Módulo", "Argumento")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Números complejos")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val first = ComplexNumber.parse(firstInput.text.toString())
                    val result = when (spinner.selectedItemPosition) {
                        0 -> first.add(ComplexNumber.parse(secondInput.text.toString())).toString()
                        1 -> first.subtract(ComplexNumber.parse(secondInput.text.toString())).toString()
                        2 -> first.multiply(ComplexNumber.parse(secondInput.text.toString())).toString()
                        3 -> first.divide(ComplexNumber.parse(secondInput.text.toString())).toString()
                        4 -> FinancialCalculator.format(first.modulus())
                        5 -> FinancialCalculator.format(first.argument())
                        else -> throw IllegalArgumentException("Operación no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa los números complejos", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun showMatrixDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(dp(16), dp(8), dp(16), dp(8))

        val firstInput = EditText(this)
        firstInput.hint = "Matriz: 1,2;3,4"
        firstInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(firstInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val secondInput = EditText(this)
        secondInput.hint = "Segunda matriz: 5,6;7,8"
        secondInput.inputType = InputType.TYPE_CLASS_TEXT
        container.addView(secondInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val spinner = Spinner(this)
        val options = arrayOf<CharSequence>("Suma", "Multiplicación", "Determinante", "Inversa", "Transpuesta", "Traza", "Autovalores 2x2")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        container.addView(spinner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Matrices")
            .setView(container)
            .setPositiveButton(t("calculate"), null)
            .setNegativeButton(t("cancel"), null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                try {
                    val first = Matrix.parse(firstInput.text.toString())
                    val result = when (spinner.selectedItemPosition) {
                        0 -> first.add(Matrix.parse(secondInput.text.toString())).toString()
                        1 -> first.multiply(Matrix.parse(secondInput.text.toString())).toString()
                        2 -> FinancialCalculator.format(first.determinant())
                        3 -> first.inverse().toString()
                        4 -> first.transpose().toString()
                        5 -> FinancialCalculator.format(first.trace())
                        6 -> {
                            val eigenvalues = first.eigenvalues2x2()
                            "[${FinancialCalculator.format(eigenvalues.first)}, ${FinancialCalculator.format(eigenvalues.second)}]"
                        }
                        else -> throw IllegalArgumentException("Operación no válida")
                    }
                    Toast.makeText(this@MainActivity, "Resultado: $result", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Revisa las matrices", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun updateUnitSpinners(categoryPosition: Int, fromSpinner: Spinner, toSpinner: Spinner) {
        val units = when (categoryPosition) {
            0 -> arrayOf<CharSequence>("mm", "cm", "m", "km", "in", "ft", "yd", "mi")
            1 -> arrayOf<CharSequence>("mg", "g", "kg", "t", "lb", "oz")
            2 -> arrayOf<CharSequence>("C", "F", "K")
            3 -> arrayOf<CharSequence>("mm2", "cm2", "m2", "km2", "in2", "ft2", "acre", "ha")
            4 -> arrayOf<CharSequence>("mm3", "cm3", "m3", "km3", "in3", "ft3", "l", "gal")
            5 -> arrayOf<CharSequence>("m/s", "km/h", "mph", "knot")
            6 -> arrayOf<CharSequence>("ms", "s", "min", "h", "day")
            7 -> arrayOf<CharSequence>("Pa", "kPa", "bar", "atm", "psi")
            8 -> arrayOf<CharSequence>("J", "kJ", "cal", "kcal", "Wh", "kWh")
            9 -> arrayOf<CharSequence>("B", "KB", "MB", "GB", "KiB", "MiB", "GiB")
            else -> arrayOf<CharSequence>()
        }
        val fromAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, units)
        fromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        fromSpinner.adapter = fromAdapter
        val toAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, units)
        toAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        toSpinner.adapter = toAdapter
        if (units.size > 1) {
            toSpinner.setSelection(1)
        }
    }

    private fun parseValues(text: String): List<Double> {
        val result = ArrayList<Double>()
        for (part in text.split(",")) {
            val trimmed = part.trim()
            if (trimmed.isNotEmpty()) {
                result.add(trimmed.toDouble())
            }
        }
        if (result.isEmpty()) {
            throw IllegalArgumentException("Debes ingresar valores")
        }
        return result
    }

    private fun formatMode(values: List<Double>): String {
        if (values.isEmpty()) {
            return "Sin moda"
        }
        val builder = StringBuilder("[")
        for (i in values.indices) {
            if (i > 0) {
                builder.append(", ")
            }
            builder.append(FinancialCalculator.format(values[i]))
        }
        builder.append("]")
        return builder.toString()
    }

    private fun recordCalculation() {
        if (engine.calculationCount > recordedCalculationCount) {
            recordedCalculationCount = engine.calculationCount
            addHistory(engine.lastExpression + " = " + engine.lastResult)
            preferences.edit().putString("last_result", engine.lastResult).apply()
            CalculatorWidgetProvider.updateWidget(this)
        }
    }

    private fun t(key: String): String {
        return LanguageManager.translate(language, key)
    }

    private fun dp(value: Int): Int {
        return Math.round(value * resources.displayMetrics.density).toInt()
    }

    companion object {
        private const val ACTION_HISTORY = 0
        private const val ACTION_SCIENTIFIC = 1
        private const val ACTION_THEME = 2
        private const val ACTION_COPY = 3
        private const val ACTION_MORE = 4
        private const val VOICE_REQUEST_CODE = 100
        private const val EXPORT_REQUEST_CODE = 101
        private const val IMPORT_REQUEST_CODE = 102
        private const val EXPORT_IMAGE_REQUEST_CODE = 103
        private const val EXPORT_CSV_REQUEST_CODE = 104
        private const val IMPORT_CSV_REQUEST_CODE = 105
    }
}
