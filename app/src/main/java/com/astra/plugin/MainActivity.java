package com.astra.plugin;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
    }

    private void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setBackgroundColor(0xFF10131C);

        TextView title = new TextView(this);
        title.setText("ASTRA PLUGIN");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Bedrock Android toolkit • ARMv7");
        subtitle.setTextColor(0xFFB8C1D9);
        subtitle.setTextSize(14);
        subtitle.setPadding(0, 6, 0, 24);
        root.addView(subtitle);

        addStatus("App scaffold", "Ready");
        addStatus("ChatGPT", "Not configured — backend required");
        addStatus("Native library tools", "Not implemented");

        addButton("ChatGPT settings", "ChatGPT backend is not connected yet.");
        addButton("Library tools", "Library inspection and safe patch workflow will be added after the target file and format are known.");
        addButton("About", "AstraPlugin 0.1.0 • Android 12+ • armeabi-v7a");
        setContentView(root);
    }

    private void addStatus(String label, String value) {
        TextView row = new TextView(this);
        row.setText(label + "\n" + value);
        row.setTextColor(0xFFE8ECF7);
        row.setTextSize(15);
        row.setPadding(16, 14, 16, 14);
        row.setBackgroundColor(0xFF202638);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 10;
        root.addView(row, lp);
    }

    private void addButton(String label, String message) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(v ->
                Toast.makeText(this, message, Toast.LENGTH_LONG).show());
        root.addView(button);
    }
}
