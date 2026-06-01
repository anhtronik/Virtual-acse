package com.digitalizha.notifapisender;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class Logger {
    private static final String FILE_NAME = "notif_sender_log.txt";
    private static final int MAX_LINES = 300;

    private Logger() {}

    public static synchronized void log(Context context, String message) {
        try {
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
            String line = "[" + now + "] " + NotificationData.safe(message).replace('\n', ' ') + "\n";
            File file = new File(context.getFilesDir(), FILE_NAME);
            FileOutputStream fos = new FileOutputStream(file, true);
            fos.write(line.getBytes(StandardCharsets.UTF_8));
            fos.close();
            trim(context);
        } catch (Exception ignored) {}
    }

    public static synchronized String read(Context context) {
        try {
            File file = new File(context.getFilesDir(), FILE_NAME);
            if (!file.exists()) return "Belum ada log.";
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) lines.add(line);
            reader.close();
            Collections.reverse(lines);
            StringBuilder sb = new StringBuilder();
            for (String item : lines) sb.append(item).append('\n');
            return sb.toString();
        } catch (Exception e) {
            return "Gagal baca log: " + e.getMessage();
        }
    }

    public static synchronized void clear(Context context) {
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (file.exists()) file.delete();
    }

    private static void trim(Context context) {
        try {
            File file = new File(context.getFilesDir(), FILE_NAME);
            if (!file.exists()) return;
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) lines.add(line);
            reader.close();
            if (lines.size() <= MAX_LINES) return;
            List<String> keep = lines.subList(lines.size() - MAX_LINES, lines.size());
            FileOutputStream fos = new FileOutputStream(file, false);
            for (String item : keep) fos.write((item + "\n").getBytes(StandardCharsets.UTF_8));
            fos.close();
        } catch (Exception ignored) {}
    }
}
