package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private TextView tvOperation;
    private ConstraintLayout mainLayout;
    private Switch switchTheme;

    private String currentNumber = "0";
    private String operator = "";
    private double firstNumber = 0;
    private boolean isNewOperation = true;
    private boolean isDarkMode = true;
    private String displayOperation = "";
    private boolean resultDisplayed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);
        tvOperation = findViewById(R.id.tvOperation);
        mainLayout = findViewById(R.id.mainLayout);
        switchTheme = findViewById(R.id.switchTheme);

        setupThemeSwitch();
        setupButtons();
        updateDisplay();
    }

    private void setupButtons() {
        // Setup number buttons
        ((TextView) findViewById(R.id.btn0)).setText("0");
        ((TextView) findViewById(R.id.btn1)).setText("1");
        ((TextView) findViewById(R.id.btn2)).setText("2");
        ((TextView) findViewById(R.id.btn3)).setText("3");
        ((TextView) findViewById(R.id.btn4)).setText("4");
        ((TextView) findViewById(R.id.btn5)).setText("5");
        ((TextView) findViewById(R.id.btn6)).setText("6");
        ((TextView) findViewById(R.id.btn7)).setText("7");
        ((TextView) findViewById(R.id.btn8)).setText("8");
        ((TextView) findViewById(R.id.btn9)).setText("9");
        ((TextView) findViewById(R.id.btnDecimal)).setText(".");

        // Setup operator buttons with onClick listeners
        TextView btnPlus = findViewById(R.id.btnPlus);
        btnPlus.setText("+");
        btnPlus.setOnClickListener(this::onOperatorClick);

        TextView btnMinus = findViewById(R.id.btnMinus);
        btnMinus.setText("−");
        btnMinus.setOnClickListener(this::onOperatorClick);

        TextView btnMultiply = findViewById(R.id.btnMultiply);
        btnMultiply.setText("×");
        btnMultiply.setOnClickListener(this::onOperatorClick);

        TextView btnDivide = findViewById(R.id.btnDivide);
        btnDivide.setText("÷");
        btnDivide.setOnClickListener(this::onOperatorClick);

        TextView btnEquals = findViewById(R.id.btnEquals);
        btnEquals.setText("=");
        btnEquals.setOnClickListener(this::onEqualsClick);

        // Setup function buttons
        TextView btnClear = findViewById(R.id.btnClear);
        btnClear.setText("AC");
        btnClear.setOnClickListener(this::onClearClick);

        TextView btnBackspace = findViewById(R.id.btnBackspace);
        btnBackspace.setText("⌫");
        btnBackspace.setOnClickListener(this::onBackspaceClick);

        TextView btnPercent = findViewById(R.id.btnPercent);
        btnPercent.setText("%");
        btnPercent.setOnClickListener(this::onPercentClick);

        // Setup decimal button
        findViewById(R.id.btnDecimal).setOnClickListener(this::onDecimalClick);
    }

    private void setupThemeSwitch() {
        switchTheme.setChecked(isDarkMode);
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isDarkMode = isChecked;
            applyTheme();
        });
        applyTheme();
    }

    private void applyTheme() {
        TextView btn0 = findViewById(R.id.btn0);
        TextView btnPlus = findViewById(R.id.btnPlus);
        TextView btnMinus = findViewById(R.id.btnMinus);
        TextView btnMultiply = findViewById(R.id.btnMultiply);
        TextView btnDivide = findViewById(R.id.btnDivide);
        TextView btnEquals = findViewById(R.id.btnEquals);

        if (isDarkMode) {
            mainLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.dark_background));
            tvDisplay.setTextColor(ContextCompat.getColor(this, R.color.white));
            tvOperation.setTextColor(ContextCompat.getColor(this, R.color.white));
            btn0.setBackgroundResource(R.drawable.button_number_wide_bg);
            btn0.setTextColor(ContextCompat.getColor(this, R.color.white));
            switchTheme.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else {
            mainLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.light_background));
            tvDisplay.setTextColor(ContextCompat.getColor(this, R.color.black));
            tvOperation.setTextColor(ContextCompat.getColor(this, R.color.black));
            btn0.setBackgroundResource(R.drawable.button_number_wide_bg_light);
            btn0.setTextColor(ContextCompat.getColor(this, R.color.black));
            switchTheme.setTextColor(ContextCompat.getColor(this, R.color.black));
        }
    }

    public void onNumberClick(View view) {
        TextView button = (TextView) view;
        String number = button.getText().toString();

        // If result was just displayed, start new calculation
        if (resultDisplayed) {
            currentNumber = number;
            displayOperation = "";
            resultDisplayed = false;
            isNewOperation = false;
        } else if (isNewOperation) {
            currentNumber = number;
            isNewOperation = false;
        } else {
            if (currentNumber.equals("0") && !number.equals(".")) {
                currentNumber = number;
            } else {
                if (currentNumber.length() < 15) {
                    currentNumber += number;
                }
            }
        }
        updateDisplay();
    }

    public void onOperatorClick(View view) {
        TextView button = (TextView) view;
        String newOperator = button.getText().toString();

        if (currentNumber.equals("Error")) {
            return;
        }

        // If there's a pending operation, calculate it first
        if (!operator.isEmpty() && !isNewOperation) {
            calculate();
        }

        try {
            firstNumber = Double.parseDouble(currentNumber);
            operator = newOperator;
            displayOperation = formatNumber(firstNumber) + " " + operator;
            isNewOperation = true;
            resultDisplayed = false;
        } catch (NumberFormatException e) {
            currentNumber = "Error";
        }

        updateDisplay();
    }

    public void onEqualsClick(View view) {
        if (!operator.isEmpty() && !isNewOperation) {
            displayOperation = formatNumber(firstNumber) + " " + operator + " " + currentNumber + " =";
            calculate();
            operator = "";
            isNewOperation = true;
            resultDisplayed = true;
            updateDisplay();
        }
    }

    private void calculate() {
        if (operator.isEmpty()) return;

        try {
            double secondNumber = Double.parseDouble(currentNumber);
            double result = 0;

            switch (operator) {
                case "+":
                    result = firstNumber + secondNumber;
                    break;
                case "−":
                    result = firstNumber - secondNumber;
                    break;
                case "×":
                    result = firstNumber * secondNumber;
                    break;
                case "÷":
                    if (secondNumber != 0) {
                        result = firstNumber / secondNumber;
                    } else {
                        currentNumber = "Error";
                        displayOperation = "Cannot divide by 0";
                        updateDisplay();
                        return;
                    }
                    break;
            }

            // Check for infinity or NaN
            if (Double.isInfinite(result) || Double.isNaN(result)) {
                currentNumber = "Error";
                displayOperation = "Math Error";
            } else {
                currentNumber = formatNumber(result);
            }

        } catch (NumberFormatException e) {
            currentNumber = "Error";
            displayOperation = "Invalid Input";
        }

        updateDisplay();
    }

    public void onClearClick(View view) {
        currentNumber = "0";
        operator = "";
        firstNumber = 0;
        displayOperation = "";
        isNewOperation = true;
        resultDisplayed = false;
        updateDisplay();
    }

    public void onBackspaceClick(View view) {
        if (currentNumber.equals("Error") || resultDisplayed) {
            currentNumber = "0";
            displayOperation = "";
            resultDisplayed = false;
            isNewOperation = true;
        } else if (currentNumber.length() > 1) {
            currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
        } else {
            currentNumber = "0";
        }
        updateDisplay();
    }

    public void onPercentClick(View view) {
        if (currentNumber.equals("Error")) return;

        try {
            double num = Double.parseDouble(currentNumber);

            // If we have a pending operation, treat percent differently
            if (!operator.isEmpty() && isNewOperation == false) {
                // For multiplication/division: convert to decimal
                // For addition/subtraction: calculate percentage of first number
                if (operator.equals("+") || operator.equals("−")) {
                    num = (firstNumber * num) / 100;
                } else {
                    num = num / 100;
                }
            } else {
                // Just convert to percentage
                num = num / 100;
            }

            currentNumber = formatNumber(num);
        } catch (NumberFormatException e) {
            currentNumber = "Error";
        }

        updateDisplay();
    }

    public void onDecimalClick(View view) {
        if (resultDisplayed) {
            currentNumber = "0.";
            displayOperation = "";
            resultDisplayed = false;
            isNewOperation = false;
        } else if (isNewOperation) {
            currentNumber = "0.";
            isNewOperation = false;
        } else if (!currentNumber.contains(".")) {
            currentNumber += ".";
        }
        updateDisplay();
    }

    private String formatNumber(double number) {
        // Check for very large or very small numbers
        if (Math.abs(number) >= 1e10 || (Math.abs(number) < 1e-6 && number != 0)) {
            return String.format("%.6e", number);
        }

        if (number == (long) number) {
            return String.valueOf((long) number);
        } else {
            String result = String.valueOf(number);
            // Limit decimal places to avoid overflow
            if (result.length() > 12) {
                result = String.format("%.8f", number);
                // Remove trailing zeros
                result = result.replaceAll("0*$", "").replaceAll("\\.$", "");
            }
            return result;
        }
    }

    private void updateDisplay() {
        // Update operation display
        tvOperation.setText(displayOperation);

        // Update main display
        String displayText = currentNumber;
        if (displayText.length() > 15) {
            displayText = displayText.substring(0, 15);
        }
        tvDisplay.setText(displayText);

        // Update AC/C button text
        TextView btnClear = findViewById(R.id.btnClear);
        if (currentNumber.equals("0") && operator.isEmpty()) {
            btnClear.setText("AC");
        } else {
            btnClear.setText("C");
        }
    }
}