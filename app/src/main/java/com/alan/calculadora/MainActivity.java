package com.alan.calculadora;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private CalculatorEngine engine;
    private TextView display;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        engine = new CalculatorEngine();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));

        display = new TextView(this);
        display.setTextSize(42);
        display.setGravity(Gravity.END | Gravity.BOTTOM);
        display.setSingleLine(true);
        display.setPadding(dp(8), dp(8), dp(8), dp(8));
        display.setText(engine.getDisplay());
        root.addView(display, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(110)));

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setRowCount(5);
        root.addView(grid, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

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

        setContentView(root);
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
        } else if (label.length() == 1 && Character.isDigit(label.charAt(0))) {
            engine.inputDigit(label.charAt(0));
        }
        display.setText(engine.getDisplay());
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
