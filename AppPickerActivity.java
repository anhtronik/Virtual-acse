package com.digitalizha.notifapisender;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AppPickerActivity extends Activity {
    private final List<AppItem> allApps = new ArrayList<>();
    private final List<AppItem> shownApps = new ArrayList<>();
    private final Set<String> selected = new LinkedHashSet<>();
    private ArrayAdapter<String> adapter;
    private ListView listView;
    private TextView countText;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        selected.addAll(Prefs.getSelectedPackages(this));
        loadApps();
        buildUi();
        filter("");
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));

        TextView title = new TextView(this);
        title.setText("Pilih Aplikasi Dipantau");
        title.setTextSize(22);
        root.addView(title);

        countText = new TextView(this);
        countText.setTextSize(14);
        root.addView(countText);

        searchInput = new EditText(this);
        searchInput.setHint("Cari aplikasi, contoh: DANA, Shopee, ShopeePay");
        root.addView(searchInput, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        listView = new ListView(this);
        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, new ArrayList<String>());
        listView.setAdapter(adapter);
        root.addView(listView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            AppItem item = shownApps.get(position);
            if (selected.contains(item.packageName)) selected.remove(item.packageName);
            else selected.add(item.packageName);
            updateChecks();
        });

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        Button selectVisible = new Button(this);
        selectVisible.setText("Pilih tampil");
        selectVisible.setAllCaps(false);
        selectVisible.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                for (AppItem item : shownApps) selected.add(item.packageName);
                updateChecks();
            }
        });
        actions.addView(selectVisible, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button clearVisible = new Button(this);
        clearVisible.setText("Hapus tampil");
        clearVisible.setAllCaps(false);
        clearVisible.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                for (AppItem item : shownApps) selected.remove(item.packageName);
                updateChecks();
            }
        });
        actions.addView(clearVisible, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        root.addView(actions);

        Button save = new Button(this);
        save.setText("Simpan Pilihan");
        save.setAllCaps(false);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                SharedPreferences.Editor editor = Prefs.get(AppPickerActivity.this).edit();
                editor.putStringSet(Prefs.KEY_SELECTED_PACKAGES, selected);
                editor.apply();
                Toast.makeText(AppPickerActivity.this, "Pilihan aplikasi disimpan", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        root.addView(save);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        setContentView(root);
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo app : apps) {
            if (app.packageName.equals(getPackageName())) continue;
            String label;
            try {
                CharSequence appLabel = pm.getApplicationLabel(app);
                label = appLabel == null ? app.packageName : appLabel.toString();
            } catch (Exception e) {
                label = app.packageName;
            }
            allApps.add(new AppItem(label, app.packageName));
        }
        Collections.sort(allApps, new Comparator<AppItem>() {
            @Override public int compare(AppItem a, AppItem b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });
    }

    private void filter(String query) {
        String q = query == null ? "" : query.toLowerCase();
        shownApps.clear();
        for (AppItem item : allApps) {
            if (q.isEmpty() || item.label.toLowerCase().contains(q) || item.packageName.toLowerCase().contains(q)) {
                shownApps.add(item);
            }
        }
        adapter.clear();
        for (AppItem item : shownApps) {
            adapter.add(item.label + "\n" + item.packageName);
        }
        adapter.notifyDataSetChanged();
        updateChecks();
    }

    private void updateChecks() {
        if (listView == null) return;
        for (int i = 0; i < shownApps.size(); i++) {
            listView.setItemChecked(i, selected.contains(shownApps.get(i).packageName));
        }
        countText.setText("Dipilih: " + selected.size() + " | Tampil: " + shownApps.size());
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static class AppItem {
        final String label;
        final String packageName;

        AppItem(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
        }
    }
}
