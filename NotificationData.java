package com.digitalizha.notifapisender;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.StatusBarNotification;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationData {
    public final String packageName;
    public final String appName;
    public final String title;
    public final String text;
    public final String subText;
    public final String bigText;
    public final String textLines;
    public final String notification;
    public final String key;
    public final long postTime;
    public final String time;

    public NotificationData(String packageName,
                            String appName,
                            String title,
                            String text,
                            String subText,
                            String bigText,
                            String textLines,
                            String notification,
                            String key,
                            long postTime) {
        this.packageName = safe(packageName);
        this.appName = safe(appName);
        this.title = safe(title);
        this.text = safe(text);
        this.subText = safe(subText);
        this.bigText = safe(bigText);
        this.textLines = safe(textLines);
        this.notification = safe(notification);
        this.key = safe(key);
        this.postTime = postTime;
        this.time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(postTime));
    }

    public static NotificationData from(StatusBarNotification sbn, String appName) {
        Notification notification = sbn.getNotification();
        Bundle extras = notification == null ? null : notification.extras;

        String title = valueOf(extras, Notification.EXTRA_TITLE);
        String text = valueOf(extras, Notification.EXTRA_TEXT);
        String subText = valueOf(extras, Notification.EXTRA_SUB_TEXT);
        String bigText = valueOf(extras, Notification.EXTRA_BIG_TEXT);
        String textLines = linesOf(extras);
        String all = joinNonEmpty(" ", appName, title, subText, text, textLines, bigText);

        return new NotificationData(
                sbn.getPackageName(),
                appName,
                title,
                text,
                subText,
                bigText,
                textLines,
                all,
                sbn.getKey(),
                sbn.getPostTime()
        );
    }

    private static String valueOf(Bundle extras, String key) {
        if (extras == null) return "";
        Object value = extras.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    private static String linesOf(Bundle extras) {
        if (extras == null) return "";
        CharSequence[] lines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);
        if (lines == null || lines.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (CharSequence line : lines) {
            if (line == null) continue;
            if (sb.length() > 0) sb.append(" ");
            sb.append(line);
        }
        return sb.toString();
    }

    public static String joinNonEmpty(String separator, String... values) {
        StringBuilder sb = new StringBuilder();
        for (String value : values) {
            if (value == null) continue;
            String trimmed = value.trim();
            if (trimmed.isEmpty()) continue;
            if (sb.length() > 0) sb.append(separator);
            sb.append(trimmed);
        }
        return sb.toString();
    }

    public static String safe(String value) {
        return value == null ? "" : value;
    }
}
