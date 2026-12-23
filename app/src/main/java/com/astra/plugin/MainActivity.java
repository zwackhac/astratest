package com.astra.plugin;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int PICK_LIBRARY = 41;
    private LinearLayout root;
    private TextView libraryStatus;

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

        addStatus("App", "Running");
        addStatus("ChatGPT", "Not connected — secure backend required");
        libraryStatus = addStatus("Library tools", "Ready to inspect a .so file");

        addButton("ChatGPT settings", v -> showChatGPTInfo());
        addButton("Choose and inspect .so", v -> chooseLibrary());
        addButton("About", v -> new AlertDialog.Builder(this)
                .setTitle("AstraPlugin")
                .setMessage("Version 0.2.0\nAndroid • ARMv7\nLibrary inspector: ELF header and SHA-256 only. No files are modified.")
                .setPositiveButton("OK", null).show());

        setContentView(root);
    }

    private TextView addStatus(String label, String value) {
        TextView row = new TextView(this);
        row.setText(label + "\n" + value);
        row.setTextColor(0xFFE8ECF7);
        row.setTextSize(15);
        row.setPadding(16, 14, 16, 14);
        row.setBackgroundColor(0xFF202638);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 10;
        root.addView(row, lp);
        return row;
    }

    private void addButton(String label, android.view.View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(listener);
        root.addView(button);
    }

    private void showChatGPTInfo() {
        new AlertDialog.Builder(this)
                .setTitle("ChatGPT connection")
                .setMessage("This feature needs a secure backend server. The OpenAI API key must stay on that server and must never be placed inside the APK or GitHub repository. The app is not connected yet.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void chooseLibrary() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, PICK_LIBRARY);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_LIBRARY && resultCode == RESULT_OK && data != null) {
            inspectLibrary(data.getData());
        }
    }

    private void inspectLibrary(Uri uri) {
        try {
            String name = getDisplayName(uri);
            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null) throw new Exception("Cannot open selected file");

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] header = new byte[20];
            int headerCount = 0;
            long size = 0;
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) {
                digest.update(buffer, 0, count);
                int copy = Math.min(count, header.length - headerCount);
                if (copy > 0) {
                    System.arraycopy(buffer, 0, header, headerCount, copy);
                    headerCount += copy;
                }
                size += count;
            }
            in.close();

            String type = "Not a recognized ELF library";
            if (headerCount >= 20 && header[0] == 0x7f && header[1] == 'E'
                    && header[2] == 'L' && header[3] == 'F') {
                String bits = header[4] == 1 ? "32-bit" : (header[4] == 2 ? "64-bit" : "unknown class");
                int machine = (header[18] & 0xff) | ((header[19] & 0xff) << 8);
                String arch = machine == 40 ? "ARM" : (machine == 183 ? "AArch64" : "machine " + machine);
                type = "ELF " + bits + " • " + arch;
            }

            String report = "File: " + name + "\nSize: " + size + " bytes\nFormat: " + type
                    + "\nSHA-256: " + toHex(digest.digest())
                    + "\n\nRead-only inspection. The original file was not changed.";
            libraryStatus.setText("Library tools\nLast file: " + name + " • inspected");
            new AlertDialog.Builder(this).setTitle("Library inspection")
                    .setMessage(report).setPositiveButton("OK", null).show();
        } catch (Exception e) {
            Toast.makeText(this, "Inspection failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String getDisplayName(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            try {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (cursor.moveToFirst() && index >= 0) return cursor.getString(index);
            } finally {
                cursor.close();
            }
        }
        return uri.getLastPathSegment() == null ? "Selected file" : uri.getLastPathSegment();
    }

    private String toHex(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) out.append(String.format(Locale.US, "%02x", b & 0xff));
        return out.toString();
    }
}
