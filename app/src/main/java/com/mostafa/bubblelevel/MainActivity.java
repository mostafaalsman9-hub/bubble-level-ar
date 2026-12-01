package com.mostafa.bubblelevel;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    SensorManager sm;
    Sensor acc;
    LevelView view;
    TextView angles;
    float ax, ay, az;
    float offX = 0, offY = 0;
    boolean have = false;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    class LevelView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float bx = 0, by = 0; // -1..1
        LevelView(Context c) { super(c); }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            float cx = w / 2, cy = h / 2;
            float R = Math.min(w, h) / 2 - dp(16);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.parseColor("#E0F7FA"));
            c.drawCircle(cx, cy, R, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));
            p.setColor(Color.parseColor("#00838F"));
            c.drawCircle(cx, cy, R, p);
            c.drawCircle(cx, cy, R / 2, p);
            c.drawLine(cx - R, cy, cx + R, cy, p);
            c.drawLine(cx, cy - R, cx, cy + R, p);
            float r = R * 0.12f;
            float x = cx + bx * (R - r), y = cy + by * (R - r);
            boolean flat = Math.abs(bx) < 0.04f && Math.abs(by) < 0.04f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(flat ? Color.parseColor("#2E7D32") : Color.parseColor("#F57C00"));
            c.drawCircle(x, y, r, p);
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Bubble Level", "ميزان مائي"));
        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        acc = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setKeepScreenOn(true);
        view = new LevelView(this);
        root.addView(view, new LinearLayout.LayoutParams(-1, 0, 1));
        angles = new TextView(this);
        angles.setTextSize(22);
        angles.setGravity(Gravity.CENTER);
        angles.setPadding(0, dp(8), 0, dp(8));
        root.addView(angles);
        Button cal = new Button(this);
        cal.setText(t("Calibrate (set zero)", "معايرة (تصفير)"));
        cal.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { offX = ax; offY = ay; }
        });
        root.addView(cal);
        Button reset = new Button(this);
        reset.setText(t("Clear calibration", "إلغاء المعايرة"));
        reset.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { offX = 0; offY = 0; }
        });
        root.addView(reset);
        setContentView(root);
        if (acc == null) angles.setText(t("No accelerometer on this device", "الجهاز مفيهوش حساس حركة"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (acc != null) sm.registerListener(this, acc, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        sm.unregisterListener(this);
        super.onPause();
    }

    public void onAccuracyChanged(Sensor s, int a) { }

    public void onSensorChanged(SensorEvent e) {
        ax = e.values[0]; ay = e.values[1]; az = e.values[2];
        float g = 9.80665f;
        float x = clamp((ax - offX) / g), y = clamp((ay - offY) / g);
        // bubble moves toward the high side: opposite to gravity component
        view.bx = -x;
        view.by = y;
        view.invalidate();
        double angX = Math.toDegrees(Math.asin(x));
        double angY = Math.toDegrees(Math.asin(y));
        angles.setText(String.format(Locale.US, "X: %.1f\u00B0    Y: %.1f\u00B0", angX, angY));
    }

    float clamp(float v) { return Math.max(-1f, Math.min(1f, v)); }
}
