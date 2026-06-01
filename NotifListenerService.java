package com.digitalizha.notifapisender;

import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class NotifListenerService extends NotificationListenerService {
    private static final Map<String, Long> RECENT_KEYS = new ConcurrentHashMap<>();
    private static final long DUPLICATE_WINDOW_MS = 3000;

    @Override
    public void onNotificationPosted(final StatusBarNotification sbn) {
        if (sbn == null) return;
        if (getPackageName().equals(sbn.getPackageName())) return;
        if (!Prefs.isEnabled(this)) return;

        SharedPreferences prefs = Prefs.get(this);
        boolean sendAll = prefs.getBoolean(Prefs.KEY_SEND_ALL, false);
        Set<String> selected = Prefs.getSelectedPackages(this);
        if (!sendAll && !selected.contains(sbn.getPackageName())) {
            return;
        }

        long now = System.currentTimeMillis();
        Long last = RECENT_KEYS.get(sbn.getKey());
        if (last != null && now - last < DUPLICATE_WINDOW_MS) {
            return;
        }
        RECENT_KEYS.put(sbn.getKey(), now);

        final int delaySeconds = parseInt(prefs.getString(Prefs.KEY_DELAY_SECONDS, "0"), 0);
        final boolean clearNotif = prefs.getBoolean(Prefs.KEY_CLEAR_NOTIF, false);
        final String template = Prefs.getTemplate(this);
        final String onlyContaining = prefs.getString(Prefs.KEY_ONLY_CONTAINING, "");
        final String blockContaining = prefs.getString(Prefs.KEY_BLOCK_CONTAINING, "");
        final String appName = getAppName(sbn.getPackageName());
        final NotificationData data = NotificationData.from(sbn, appName);

        if (!passesFilter(data.notification, onlyContaining, blockContaining)) {
            Logger.log(this, "Skip filter: " + appName + " | " + data.title);
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (delaySeconds > 0) Thread.sleep(delaySeconds * 1000L);
                    String body = TemplateEngine.render(template, data);
                    ApiClient.ApiResult result = ApiClient.send(NotifListenerService.this, body);
                    String status = result.success ? "SUKSES" : "GAGAL";
                    Logger.log(NotifListenerService.this, status + " HTTP " + result.code + " | " + appName + " | " + data.title + " | " + result.message);
                    if (result.success && clearNotif) {
                        try {
                            cancelNotification(sbn.getKey());
                        } catch (Exception e) {
                            Logger.log(NotifListenerService.this, "Gagal bersihkan notifikasi: " + e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    Logger.log(NotifListenerService.this, "ERROR kirim: " + e.getMessage());
                }
            }
        }).start();
    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Logger.log(this, "Notification listener aktif");
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        Logger.log(this, "Notification listener terputus. Buka aplikasi lalu aktifkan izin notifikasi bila perlu.");
    }

    private String getAppName(String packageName) {
        try {
            PackageManager pm = getPackageManager();
            ApplicationInfo info = pm.getApplicationInfo(packageName, 0);
            CharSequence label = pm.getApplicationLabel(info);
            return label == null ? packageName : label.toString();
        } catch (Exception e) {
            return packageName;
        }
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static boolean passesFilter(String allText, String onlyContaining, String blockContaining) {
        String lower = NotificationData.safe(allText).toLowerCase(Locale.US);
        if (containsAny(lower, blockContaining)) return false;
        String only = NotificationData.safe(onlyContaining).trim();
        if (!only.isEmpty() && !containsAny(lower, only)) return false;
        return true;
    }

    private static boolean containsAny(String lowerText, String csv) {
        String raw = NotificationData.safe(csv).trim();
        if (raw.isEmpty()) return false;
        String[] parts = raw.split(",");
        for (String part : parts) {
            String item = part.trim().toLowerCase(Locale.US);
            if (!item.isEmpty() && lowerText.contains(item)) return true;
        }
        return false;
    }
}
