package com.alan.calculadora;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;

public class MainActivity extends Activity {
    private static final int ACTION_HISTORY = 0;
    private static final int ACTION_SCIENTIFIC = 1;
    private static final int ACTION_THEME = 2;
    private static final int ACTION_COPY = 3;

    private CalculatorEngine engine;
    private TextView display;
    private TextView expressionView;
    private GridLayout grid;
    private Button scientificButton;
    private SharedPreferences preferences;
    private boolean darkMode;
    private boolean scientificMode;
    private final ArrayList<String> history = new ArrayList<>();
    private int recordedCalculationCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        preferences = getSharedPreferences("calculadora", MODE_PRIVATE);
        darkMode = preferences.getBoolean("dark_mode", false);
        setTheme(darkMode ? R.style.AppThemeDark : R.style.AppTheme);
        super.onCreate(savedInstanceState);
        engine = new CalculatorEngine();
        loadHistory();

        ScrollView scrollView = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));
        scrollView.addView(root);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(topBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addTopButton(topBar, "Historial", ACTION_HISTORY);
        scientificButton = addTopButton(topBar, scientificMode ? "Básica" : "Científica", ACTION_SCIENTIFIC);
        addTopButton(topBar, darkMode ? "Claro" : "Oscuro", ACTION_THEME);
        addTopButton(topBar, "Copiar", ACTION_COPY);

        expressionView = new TextView(this);
        expressionView.setTextSize(18);
        expressionView.setGravity(Gravity.END);
        expressionView.setSingleLine(true);
        expressionView.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.addView(expressionView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36)));

        display = new TextView(this);
        display.setTextSize(42);
        display.setGravity(Gravity.END | Gravity.BOTTOM);
        display.setSingleLine(true);
        display.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.addView(display, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(100)));

        grid = new GridLayout(this);
        grid.setColumnCount(4);
        root.addView(grid, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        buildGrid();
        updateDisplays();
        setContentView(scrollView);
    }

    private Button addTopButton(LinearLayout bar, String label, final int action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleTopAction(action);
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(48), 1f);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        bar.addView(button, params);
        return button;
    }

    private void handleTopAction(int action) {
        if (action == ACTION_HISTORY) {
            showHistory();
        } else if (action == ACTION_SCIENTIFIC) {
            scientificMode = !scientificMode;
            scientificButton.setText(scientificMode ? "Básica" : "Científica");
            buildGrid();
        } else if (action == ACTION_THEME) {
            darkMode = !darkMode;
            preferences.edit().putBoolean("dark_mode", darkMode).apply();
            recreate();
        } else if (action == ACTION_COPY) {
            copyResult();
        }
    }

    private void buildGrid() {
        grid.removeAllViews();
        grid.setRowCount(scientificMode ? 7 : 5);
        if (scientificMode) {
            addButton(grid, 0, 0, 1, "C");
            addButton(grid, 0, 1, 1, "⌫");
            addButton(grid, 0, 2, 1, "%");
            addButton(grid, 0, 3, 1, "÷");
            addButton(grid, 1, 0, 1, "√");
            addButton(grid, 1, 1, 1, "x²");
            addButton(grid, 1, 2, 1, "xʸ");
            addButton(grid, 1, 3, 1, "π");
            addButton(grid, 2, 0, 1, "sin");
            addButton(grid, 2, 1, 1, "cos");
            addButton(grid, 2, 2, 1, "tan");
            addButton(grid, 2, 3, 1, "log");
            addButton(grid, 3, 0, 1, "7");
            addButton(grid, 3, 1, 1, "8");
            addButton(grid, 3, 2, 1, "9");
            addButton(grid, 3, 3, 1, "×");
            addButton(grid, 4, 0, 1, "4");
            addButton(grid, 4, 1, 1, "5");
            addButton(grid, 4, 2, 1, "6");
            addButton(grid, 4, 3, 1, "−");
            addButton(grid, 5, 0, 1, "1");
            addButton(grid, 5, 1, 1, "2");
            addButton(grid, 5, 2, 1, "3");
            addButton(grid, 5, 3, 1, "+");
            addButton(grid, 6, 0, 2, "0");
            addButton(grid, 6, 2, 1, ".");
            addButton(grid, 6, 3, 1, "=");
        } else {
            addButton(grid, 0, 0, 1, "C");
            addButton(grid, 0, 1, 1, "⌫");
            addButton(grid, 0, 2, 1, "%");
            addButton(grid, 0, 3, 1, "÷");
            addButton(grid, 1, 0, 1, "7");
            addButton(grid, 1, 1, 1, "8");
            addButton(grid, 1, 2, 1, "9");
            addButton(grid, 1, 3, 1, "×");
            addButton(grid, 2, 0, 1, "4");
            addButton(grid, 2, 1, 1, "5");
            addButton(grid, 2, 2, 1, "6");
            addButton(grid, 2, 3, 1, "−");
            addButton(grid, 3, 0, 1, "1");
            addButton(grid, 3, 1, 1, "2");
            addButton(grid, 3, 2, 1, "3");
            addButton(grid, 3, 3, 1, "+");
            addButton(grid, 4, 0, 2, "0");
            addButton(grid, 4, 2, 1, ".");
            addButton(grid, 4, 3, 1, "=");
        }
    }

    private void addButton(GridLayout grid, int row, int column, int span, String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(24);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleClick(((Button) view).getText().toString());
            }
        });

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.rowSpec = GridLayout.spec(row);
        params.columnSpec = GridLayout.spec(column, span, 1f);
        params.width = 0;
        params.height = dp(64);
        params.setMargins(dp(4), dp(4), dp(4), dp(4));
        grid.addView(button, params);
    }

    private void handleClick(String label) {
        if (label.equals("C")) {
            engine.clear();
        } else if (label.equals("⌫")) {
            engine.backspace();
        } else if (label.equals("%")) {
            engine.percent();
        } else if (label.equals("÷")) {
            engine.setOperation("/");
        } else if (label.equals("×")) {
            engine.setOperation("*");
        } else if (label.equals("−")) {
            engine.setOperation("-");
        } else if (label.equals("+")) {
            engine.setOperation("+");
        } else if (label.equals("=")) {
            engine.pressEquals();
        } else if (label.equals(".")) {
            engine.inputDot();
        } else if (label.equals("√")) {
            engine.applyUnary("sqrt");
        } else if (label.equals("x²")) {
            engine.applyUnary("square");
        } else if (label.equals("xʸ")) {
            engine.setOperation("^");
        } else if (label.equals("π")) {
            engine.inputConstant(Math.PI);
        } else if (label.equals("sin")) {
            engine.applyUnary("sin");
        } else if (label.equals("cos")) {
            engine.applyUnary("cos");
        } else if (label.equals("tan")) {
            engine.applyUnary("tan");
        } else if (label.equals("log")) {
            engine.applyUnary("log");
        } else if (label.length() == 1 && Character.isDigit(label.charAt(0))) {
            engine.inputDigit(label.charAt(0));
        }
        updateDisplays();
        if (engine.getCalculationCount() > recordedCalculationCount) {
            recordedCalculationCount = engine.getCalculationCount();
            addHistory(engine.getLastExpression() + " = " + engine.getLastResult());
        }
    }

    private void updateDisplays() {
        display.setText(engine.getDisplay());
        String expression = engine.getExpression();
        expressionView.setText(expression.isEmpty() ? " " : expression);
    }

    private void showHistory() {
        String message;
        if (history.isEmpty()) {
            message = "Sin cálculos guardados.";
        } else {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < history.size(); i++) {
                if (i > 0) {
                    builder.append('\n');
                }
                builder.append(history.get(i));
            }
            message = builder.toString();
        }
        new AlertDialog.Builder(this)
                .setTitle("Historial")
                .setMessage(message)
                .setPositiveButton("Cerrar", null)
                .setNeutralButton("Borrar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        history.clear();
                        saveHistory();
                    }
                })
                .show();
    }

    private void copyResult() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Resultado", display.getText()));
        Toast.makeText(this, "Resultado copiado", Toast.LENGTH_SHORT).show();
    }

    private void addHistory(String entry) {
        history.add(0, entry);
        if (history.size() > 50) {
            history.remove(history.size() - 1);
        }
        saveHistory();
    }

    private void saveHistory() {
        StringBuilder builder = new StringBuilder();
        for (String entry : history) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(entry);
        }
        preferences.edit().putString("history", builder.toString()).apply();
    }

    private void loadHistory() {
        String saved = preferences.getString("history", "");
        if (!saved.isEmpty()) {
            history.addAll(Arrays.asList(saved.split("\n")));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
