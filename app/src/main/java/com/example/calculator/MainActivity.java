//app/src/main/java/com/example/calculator/MainActivity.java
package com.example.calculator;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;


import java.math.BigDecimal;
import java.math.RoundingMode;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvExpr, tvDisplay;

    // Trạng thái máy tính
    private String current = "0";    // số đang nhập
    private BigDecimal acc = null;   // tích lũy (toán hạng trái)
    private String op = null;        // toán tử đang chờ: + - × ÷
    private boolean justEvaluated = false; // vừa bấm =

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpr = findViewById(R.id.tvExpr);
        tvDisplay = findViewById(R.id.tvDisplay);

        int[] ids = new int[] {
                R.id.btnAC, R.id.btnC, R.id.btnPercent, R.id.btnDiv,
                R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnMul,
                R.id.btn4, R.id.btn5, R.id.btn6, R.id.btnMin,
                R.id.btn1, R.id.btn2, R.id.btn3, R.id.btnPlus,
                R.id.btn0, R.id.btnDot, R.id.btnEq
        };
        for (int id : ids) findViewById(id).setOnClickListener(this);

        render();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnAC) {            // All Clear
            acc = null; op = null; current = "0"; justEvaluated = false;
        } else if (id == R.id.btnC) {      // Clear entry
            current = "0"; justEvaluated = false;
        } else if (id == R.id.btnPercent) {
            applyPercent();
        } else if (id == R.id.btnDiv) {
            pressOperator("÷");
        } else if (id == R.id.btnMul) {
            pressOperator("×");
        } else if (id == R.id.btnMin) {
            pressOperator("−");
        } else if (id == R.id.btnPlus) {
            pressOperator("+");
        } else if (id == R.id.btnEq) {
            evaluate();
        } else if (id == R.id.btnDot) {
            pressDot();
        } else {
            // số 0-9
            String digit = ((Button) v).getText().toString();
            pressDigit(digit);
        }
        render();
    }

    /* ======= Nhập liệu ======= */
    private void pressDigit(String d) {
        if (justEvaluated) { // bấm số sau khi =
            current = "0";
            justEvaluated = false;
        }
        if (current.equals("0")) current = d;
        else current += d;
    }

    private void pressDot() {
        if (justEvaluated) {
            current = "0";
            justEvaluated = false;
        }
        if (!current.contains(".")) current += ".";
    }

    /* ======= Toán tử ======= */
    private void pressOperator(String nextOp) {
        BigDecimal x = toDecimalSafe(current);
        if (acc == null) {
            acc = x;
        } else if (op != null && !justEvaluated) {
            acc = calc(acc, x, op); // tính dồn
        }
        op = nextOp;
        current = "0";
        justEvaluated = false;
    }

    private void evaluate() {
        if (op == null || acc == null) {
            justEvaluated = true;
            return;
        }
        BigDecimal x = toDecimalSafe(current);
        acc = calc(acc, x, op);
        current = stripZeros(acc);
        op = null;
        justEvaluated = true;
    }

    private void applyPercent() {
        // % của số đang nhập (ví dụ 12 × 50% => 12 × 0.5)
        BigDecimal x = toDecimalSafe(current);
        BigDecimal p = x.divide(BigDecimal.valueOf(100), 12, RoundingMode.HALF_UP);
        current = stripZeros(p);
        justEvaluated = false;
    }

    /* ======= Tính toán ======= */
    private BigDecimal calc(BigDecimal a, BigDecimal b, String operator) {
        switch (operator) {
            case "+":  return a.add(b);
            case "−":  return a.subtract(b);
            case "×":  return a.multiply(b);
            case "÷":
                if (b.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO; // tránh crash, bạn có thể show lỗi
                return a.divide(b, 12, RoundingMode.HALF_UP);
            default:   return b;
        }
    }

    /* ======= Hiển thị ======= */
    private void render() {
        // dòng nhỏ: "12 ×" hoặc "" nếu không có toán tử
        String expr = "";
        if (acc != null) {
            expr = stripZeros(acc);
            if (op != null) expr += " " + op;
        }
        tvExpr.setText(expr);

        // dòng lớn: giá trị đang nhập
        tvDisplay.setText(current);
    }

    /* ======= Helpers ======= */
    private BigDecimal toDecimalSafe(String s) {
        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private String stripZeros(BigDecimal v) {
        return v.stripTrailingZeros().toPlainString();
    }
}
