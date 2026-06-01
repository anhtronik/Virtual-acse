package com.digitalizha.notifapisender;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

public class MainActivity extends Activity {
    private CheckBox enabledBox;
    private CheckBox useAuthBox;
    private CheckBox clearNotifBox;
    private CheckBox sendAllBox;
    private EditText urlInput;
    private EditText usernameInput;
    private EditText passwordInput;
    private EditText delayInput;
    private EditText onlyInput;
    private EditText blockInput;
    private EditText templateInput;
    private TextView statusText;
    private TextView selectedText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        loadPrefs();
        requestPostNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    @Override
    protected void onPause() {
        super.onPause();
        savePrefs(false);
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(28));
        scrollView.addView(root);

        TextView title = new TextView(this);
        title.setText("Notif API Sender");
        title.setTextSize(24);
        title.setTextColor(Color.rgb(21, 101, 192));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("APK pengganti MacroDroid: baca notifikasi lalu kirim HTTP POST JSON ke API.");
        subtitle.setTextSize(14);
        subtitle.setPadding(0, dp(4), 0, dp(12));
        root.addView(subtitle);

        statusText = label("Status izin notifikasi: -");
        root.addView(statusText);

        Button openAccess = button("Buka Izin Akses Notifikasi");
        openAccess.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            }
        });
        root.addView(openAccess);

        enabledBox = checkbox("Aktifkan pengiriman otomatis");
        root.addView(enabledBox);

        urlInput = input("URL API POST", "https://domain-kamu.com/api/macrodroid/TOKEN", false, 1);
        root.addView(urlInput);

        useAuthBox = checkbox("Gunakan Basic Auth");
        root.addView(useAuthBox);

        usernameInput = input("Username Basic Auth", "", false, 1);
        root.addView(usernameInput);

        passwordInput = input("Password Basic Auth", "", true, 1);
        root.addView(passwordInput);

        sendAllBox = checkbox("Kirim semua aplikasi (abaikan pilihan aplikasi)");
        root.addView(sendAllBox);

        selectedText = label("Aplikasi dipilih: 0");
        root.addView(selectedText);

        Button pickApps = button("Pilih Aplikasi yang Dipantau");
        pickApps.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AppPickerActivity.class));
            }
        });
        root.addView(pickApps);

        delayInput = input("Delay kirim, detik", "10", false, 1);
        delayInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        root.addView(delayInput);

        clearNotifBox = checkbox("Bersihkan notifikasi setelah sukses dikirim");
        root.addView(clearNotifBox);

        onlyInput = input("Filter wajib mengandung kata, pisah koma (boleh kosong)", "", false, 1);
        root.addView(onlyInput);

        blockInput = input("Blokir kalau mengandung kata, pisah koma (boleh kosong)", "", false, 1);
        root.addView(blockInput);

        TextView vars = label("Variabel: {not_app_name}, {notification}, {not_sub_text}, {not_title}, {not_text}, {not_text_lines}, {not_text_big}, {package}, {time}, {key}");
        vars.setTextSize(13);
        root.addView(vars);

        templateInput = input("Template body JSON", Prefs.DEFAULT_TEMPLATE, false, 10);
        templateInput.setTypeface(Typeface.MONOSPACE);
        templateInput.setGravity(Gravity.TOP | Gravity.START);
        root.addView(templateInput);

        Button save = button("Simpan Pengaturan");
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                savePrefs(true);
            }
        });
        root.addView(save);

        Button test = button("Tes API Sekarang");
        test.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                testApi();
            }
        });
        root.addView(test);

        Button log = button("Lihat Log Berhasil/Gagal");
        log.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, LogActivity.class));
            }
        });
        root.addView(log);

        Button battery = button("Buka Pengaturan Baterai APK");
        battery.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
        root.addView(battery);

        setContentView(scrollView);
    }

    private void loadPrefs() {
        SharedPreferences prefs = Prefs.get(this);
        enabledBox.setChecked(prefs.getBoolean(Prefs.KEY_ENABLED, true));
        urlInput.setText(prefs.getString(Prefs.KEY_URL, ""));
        useAuthBox.setChecked(prefs.getBoolean(Prefs.KEY_USE_AUTH, false));
        usernameInput.setText(prefs.getString(Prefs.KEY_USERNAME, ""));
        passwordInput.setText(prefs.getString(Prefs.KEY_PASSWORD, ""));
        delayInput.setText(prefs.getString(Prefs.KEY_DELAY_SECONDS, "10"));
        clearNotifBox.setChecked(prefs.getBoolean(Prefs.KEY_CLEAR_NOTIF, false));
        sendAllBox.setChecked(prefs.getBoolean(Prefs.KEY_SEND_ALL, false));
        onlyInput.setText(prefs.getString(Prefs.KEY_ONLY_CONTAINING, ""));
        blockInput.setText(prefs.getString(Prefs.KEY_BLOCK_CONTAINING, ""));
        templateInput.setText(prefs.getString(Prefs.KEY_JSON_TEMPLATE, Prefs.DEFAULT_TEMPLATE));
    }

    private void savePrefs(boolean showToast) {
        SharedPreferences.Editor editor = Prefs.get(this).edit();
        editor.putBoolean(Prefs.KEY_ENABLED, enabledBox.isChecked());
        editor.putString(Prefs.KEY_URL, urlInput.getText().toString().trim());
        editor.putBoolean(Prefs.KEY_USE_AUTH, useAuthBox.isChecked());
        editor.putString(Prefs.KEY_USERNAME, usernameInput.getText().toString());
        editor.putString(Prefs.KEY_PASSWORD, passwordInput.getText().toString());
        editor.putString(Prefs.KEY_DELAY_SECONDS, delayInput.getText().toString().trim());
        editor.putBoolean(Prefs.KEY_CLEAR_NOTIF, clearNotifBox.isChecked());
        editor.putBoolean(Prefs.KEY_SEND_ALL, sendAllBox.isChecked());
        editor.putString(Prefs.KEY_ONLY_CONTAINING, onlyInput.getText().toString());
        editor.putString(Prefs.KEY_BLOCK_CONTAINING, blockInput.getText().toString());
        editor.putString(Prefs.KEY_JSON_TEMPLATE, templateInput.getText().toString());
        editor.apply();
        if (showToast) Toast.makeText(this, "Pengaturan disimpan", Toast.LENGTH_SHORT).show();
        updateStatus();
    }

    private void updateStatus() {
        boolean access = isNotificationAccessEnabled();
        statusText.setText(access ? "Status izin notifikasi: AKTIF" : "Status izin notifikasi: BELUM AKTIF");
        statusText.setTextColor(access ? Color.rgb(46, 125, 50) : Color.rgb(198, 40, 40));
        selectedText.setText("Aplikasi dipilih: " + Prefs.getSelectedPackages(this).size());
    }

    private boolean isNotificationAccessEnabled() {
        String flat = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        if (flat == null) return false;
        ComponentName expected = new ComponentName(this, NotifListenerService.class);
        String[] names = flat.split(":");
        for (String name : names) {
            ComponentName cn = ComponentName.unflattenFromString(name);
            if (cn != null && cn.equals(expected)) return true;
        }
        return false;
    }

    private void testApi() {
        savePrefs(false);
        final NotificationData sample = new NotificationData(
                "com.example.test",
                "TEST APK",
                "Tes Notifikasi",
                "Ini tes kirim dari Notif API Sender",
                "Sub text",
                "Big text contoh",
                "Line 1 Line 2",
                "TEST APK Tes Notifikasi Ini tes kirim dari Notif API Sender",
                "test-key",
                System.currentTimeMillis()
        );
        final String body = TemplateEngine.render(templateInput.getText().toString(), sample);

        try {
            new JSONObject(body);
        } catch (Exception e) {
            Toast.makeText(this, "JSON tidak valid: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Mengirim tes API...", Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            @Override public void run() {
                final ApiClient.ApiResult result = ApiClient.send(MainActivity.this, body);
                Logger.log(MainActivity.this, (result.success ? "TES SUKSES" : "TES GAGAL") + " HTTP " + result.code + " | " + result.message);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        Toast.makeText(MainActivity.this, (result.success ? "Sukses" : "Gagal") + ": HTTP " + result.code + "\n" + result.message, Toast.LENGTH_LONG).show();
                    }
                });
            }
        }).start();
    }

    private void requestPostNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
        }
    }

    private EditText input(String hint, String defaultValue, boolean password, int minLines) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setText(defaultValue);
        editText.setMinLines(minLines);
        editText.setTextSize(15);
        editText.setSingleLine(minLines <= 1);
        if (password) {
            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        } else {
            editText.setInputType(InputType.TYPE_CLASS_TEXT | (minLines > 1 ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
        }
        editText.setLayoutParams(margins());
        return editText;
    }

    private TextView label(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(15);
        textView.setPadding(0, dp(8), 0, dp(4));
        return textView;
    }

    private CheckBox checkbox(String text) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(text);
        checkBox.setTextSize(15);
        checkBox.setLayoutParams(margins());
        return checkBox;
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setLayoutParams(margins());
        return button;
    }

    private ViewGroup.MarginLayoutParams margins() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        return lp;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
