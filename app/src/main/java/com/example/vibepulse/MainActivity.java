package com.example.vibepulse;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private Vibrator vibrator;
    private EditText onInput, offInput;
    private SeekBar amplitudeBar;
    private TextView amplitudeLabel, hardwareLabel, statusLabel;
    private int dutyPercent = 50;
    private boolean amplitudeSupported = false;
    private boolean isVibrating = false;

    private final int bg = Color.rgb(15, 18, 26);
    private final int panel = Color.rgb(28, 33, 45);
    private final int accent = Color.rgb(120, 150, 255);
    private final int white = Color.rgb(240, 243, 250);
    private final int muted = Color.rgb(165, 174, 194);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        amplitudeSupported = vibrator != null && vibrator.hasAmplitudeControl();
        buildUi();
        updateHardwareLabel();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(18));
        root.setBackgroundColor(bg);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("VibePulse");
        title.setTextColor(white);
        title.setTextSize(29);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("A simple vibration controller");
        subtitle.setTextColor(muted);
        subtitle.setTextSize(14);
        addGap(root, 4);
        root.addView(subtitle);
        addGap(root, 22);

        addSection(root, "DUTY CYCLE PRESETS");
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        int[] values = {20, 40, 60};
        for (int v : values) {
            Button b = makeButton(v + "%");
            b.setOnClickListener(view -> {
                dutyPercent = v;
                onInput.setText(String.valueOf(Math.max(1, 100 * v / 100)));
                offInput.setText(String.valueOf(100 - v));
                statusLabel.setText(v + "% duty cycle selected");
            });
            row1.addView(b, weightedParams());
        }
        root.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        int[] values2 = {80, 100};
        for (int v : values2) {
            Button b = makeButton(v + "%");
            b.setOnClickListener(view -> {
                dutyPercent = v;
                onInput.setText(String.valueOf(v));
                offInput.setText(String.valueOf(100 - v));
                statusLabel.setText(v + "% duty cycle selected");
            });
            row2.addView(b, weightedParams());
        }
        root.addView(row2);
        addGap(root, 20);

        addSection(root, "CUSTOM TIMING");
        TextView hint = makeText("Set the vibration ON and OFF time in milliseconds.", 13, muted);
        root.addView(hint);
        addGap(root, 8);

        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.HORIZONTAL);
        onInput = makeNumberInput("ON ms", "50");
        offInput = makeNumberInput("OFF ms", "50");
        fields.addView(onInput, weightedParams());
        fields.addView(offInput, weightedParams());
        root.addView(fields);
        addGap(root, 18);

        addSection(root, "AMPLITUDE");
        amplitudeLabel = makeText("Amplitude: 180 / 255", 14, white);
        root.addView(amplitudeLabel);
        amplitudeBar = new SeekBar(this);
        amplitudeBar.setMax(255);
        amplitudeBar.setProgress(180);
        amplitudeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int value = Math.max(1, progress);
                amplitudeLabel.setText("Amplitude: " + progress + " / 255");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        root.addView(amplitudeBar);
        addGap(root, 4);
        hardwareLabel = makeText("", 12, muted);
        root.addView(hardwareLabel);
        addGap(root, 20);

        addSection(root, "CONTROL");
        Button hold = makeButton("HOLD TO VIBRATE");
        hold.setTextSize(16);
        hold.setMinHeight(dp(62));
        hold.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                startVibration();
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_UP ||
                       event.getAction() == MotionEvent.ACTION_CANCEL) {
                stopVibration();
                return true;
            }
            return true;
        });
        root.addView(hold, fullParams());
        addGap(root, 10);

        Button stop = makeButton("EMERGENCY STOP");
        stop.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(170, 55, 70)));
        stop.setOnClickListener(v -> stopVibration());
        root.addView(stop, fullParams());
        addGap(root, 12);

        statusLabel = makeText("Ready", 13, muted);
        statusLabel.setGravity(Gravity.CENTER);
        root.addView(statusLabel);
        setContentView(scroll);
    }

    private void startVibration() {
        if (vibrator == null || !vibrator.hasVibrator()) {
            statusLabel.setText("This device has no vibrator.");
            return;
        }
        int onMs = readValue(onInput, 50, 1, 60000);
        int offMs = readValue(offInput, 50, 0, 60000);
        int amp = amplitudeBar.getProgress();
        if (amp <= 0) amp = 1;

        try {
            VibrationEffect effect;
            if (offMs == 0) {
                effect = VibrationEffect.createWaveform(
                    new long[]{0, onMs},
                    new int[]{0, amplitudeSupported ? amp : VibrationEffect.DEFAULT_AMPLITUDE},
                    1
                );
            } else {
                effect = VibrationEffect.createWaveform(
                    new long[]{0, onMs, offMs},
                    new int[]{0, amplitudeSupported ? amp : VibrationEffect.DEFAULT_AMPLITUDE, 0},
                    1
                );
            }
            vibrator.vibrate(effect);
            isVibrating = true;
            statusLabel.setText("Vibrating — release to stop");
        } catch (Exception e) {
            statusLabel.setText("Couldn't start vibration: " + e.getMessage());
        }
    }

    private void stopVibration() {
        if (vibrator != null) vibrator.cancel();
        isVibrating = false;
        if (statusLabel != null) statusLabel.setText("Stopped");
    }

    private int readValue(EditText field, int fallback, int min, int max) {
        try {
            int n = Integer.parseInt(field.getText().toString().trim());
            return Math.max(min, Math.min(max, n));
        } catch (Exception e) {
            return fallback;
        }
    }

    private void updateHardwareLabel() {
        if (amplitudeSupported) {
            hardwareLabel.setText("This phone reports amplitude control support.");
            amplitudeBar.setEnabled(true);
        } else {
            hardwareLabel.setText("This phone does not report amplitude control. The slider may have no effect.");
            amplitudeBar.setEnabled(false);
        }
    }

    private void addSection(LinearLayout root, String text) {
        TextView t = makeText(text, 12, accent);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(t);
        addGap(root, 8);
    }

    private TextView makeText(String text, int size, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(white);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));
        return b;
    }

    private EditText makeNumberInput(String label, String value) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        e.setHint(label);
        e.setText(value);
        e.setTextColor(white);
        e.setHintTextColor(muted);
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        return e;
    }

    private LinearLayout.LayoutParams weightedParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(52), 1f);
        p.setMargins(dp(3), dp(3), dp(3), dp(3));
        return p;
    }

    private LinearLayout.LayoutParams fullParams() {
        return new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
    }

    private void addGap(LinearLayout root, int dp) {
        View gap = new View(this);
        root.addView(gap, new LinearLayout.LayoutParams(1, dp(dp)));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onStop() {
        stopVibration();
        super.onStop();
    }
}
