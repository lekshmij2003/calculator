package com.example.calculatorapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.udojava.evalex.Expression;

public class MainActivity extends AppCompatActivity {

    private TextView display;
    private String currentExpression = "";
    private boolean isNewOp = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);
        if (display == null) {
            throw new RuntimeException("Display TextView is missing in activity_main.xml");
        }

        setNumberClickListeners();
        setOperatorClickListeners();
    }

    private void setNumberClickListeners() {
        int[] numberButtonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3,
                R.id.btn_4, R.id.btn_5, R.id.btn_6, R.id.btn_7,
                R.id.btn_8, R.id.btn_9, R.id.btn_decimal
        };

        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button button = (Button) v;
                String buttonText = button.getText().toString();

                if (isNewOp) {
                    currentExpression = buttonText.equals(".") ? "0." : buttonText;
                    isNewOp = false;
                } else {
                    currentExpression += buttonText;
                }
                display.setText(currentExpression);
            }
        };

        for (int id : numberButtonIds) {
            Button button = findViewById(id);
            if (button != null) {
                button.setOnClickListener(listener);
            }
        }
    }

    private void setOperatorClickListeners() {
        Button clearButton = findViewById(R.id.btn_clear);
        Button plusMinusButton = findViewById(R.id.btn_plusMinus);
        Button percentButton = findViewById(R.id.btn_percent);
        Button addButton = findViewById(R.id.btn_add);
        Button subtractButton = findViewById(R.id.btn_subtract);
        Button multiplyButton = findViewById(R.id.btn_multiply);
        Button divideButton = findViewById(R.id.btn_divide);
        Button equalsButton = findViewById(R.id.btn_equals);
        Button backspaceButton = findViewById(R.id.btn_backspace);

        backspaceButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!currentExpression.isEmpty()) {
                    currentExpression = currentExpression.substring(0, currentExpression.length() - 1);
                    display.setText(currentExpression.isEmpty() ? "0" : currentExpression);
                }
            }
        });


        if (clearButton != null) {
            clearButton.setOnClickListener(v -> {
                currentExpression = "";
                display.setText("0");
                isNewOp = true;
            });
        }

        if (plusMinusButton != null) {
            plusMinusButton.setOnClickListener(v -> {
                if (!currentExpression.isEmpty() && !currentExpression.equals("0")) {
                    if (currentExpression.startsWith("-")) {
                        currentExpression = currentExpression.substring(1);
                    } else {
                        currentExpression = "-" + currentExpression;
                    }
                    display.setText(currentExpression);
                }
            });
        }

        if (percentButton != null) {
            percentButton.setOnClickListener(v -> {
                try {
                    double value = Double.parseDouble(currentExpression) / 100;
                    currentExpression = String.valueOf(value);
                    display.setText(currentExpression);
                    isNewOp = true;
                } catch (Exception e) {
                    display.setText("Error");
                    currentExpression = "";
                    isNewOp = true;
                }
            });
        }

        if (addButton != null) addButton.setOnClickListener(v -> appendOperator("+"));
        if (subtractButton != null) subtractButton.setOnClickListener(v -> appendOperator("-"));
        if (multiplyButton != null) multiplyButton.setOnClickListener(v -> appendOperator("*"));
        if (divideButton != null) divideButton.setOnClickListener(v -> appendOperator("/"));
        if (equalsButton != null) equalsButton.setOnClickListener(v -> calculateResult());
    }

    private void appendOperator(String op) {
        if (!currentExpression.isEmpty() && !isOperator(currentExpression.charAt(currentExpression.length() - 1))) {
            currentExpression += op;
            display.setText(currentExpression);
            isNewOp = false;
        }
    }

    private boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' || ch == '/';
    }

    private void calculateResult() {
        try {
            Expression expression = new Expression(currentExpression);
            String result = expression.eval().toPlainString();

            display.setText(result);
            currentExpression = result;
            isNewOp = true;
        } catch (Exception e) {
            display.setText("Error");
            currentExpression = "";
            isNewOp = true;
        }
    }
}
