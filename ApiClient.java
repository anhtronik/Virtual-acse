package com.digitalizha.notifapisender;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class ApiClient {
    private ApiClient() {}

    public static ApiResult send(Context context, String body) {
        SharedPreferences prefs = Prefs.get(context);
        String urlText = prefs.getString(Prefs.KEY_URL, "");
        boolean useAuth = prefs.getBoolean(Prefs.KEY_USE_AUTH, false);
        String username = prefs.getString(Prefs.KEY_USERNAME, "");
        String password = prefs.getString(Prefs.KEY_PASSWORD, "");
        return send(urlText, body, useAuth, username, password);
    }

    public static ApiResult send(String urlText, String body, boolean useAuth, String username, String password) {
        HttpURLConnection connection = null;
        try {
            if (urlText == null || urlText.trim().isEmpty()) {
                return new ApiResult(false, 0, "URL API masih kosong");
            }

            // Validasi JSON supaya body tidak salah format.
            try {
                new JSONObject(body);
            } catch (JSONException e) {
                return new ApiResult(false, 0, "Template JSON tidak valid: " + e.getMessage());
            }

            URL url = new URL(urlText.trim());
            connection = (HttpURLConnection) url.openConnection();
            connection.setInstanceFollowRedirects(true);
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("User-Agent", "NotifApiSender/1.0");

            if (useAuth) {
                String raw = NotificationData.safe(username) + ":" + NotificationData.safe(password);
                String encoded = Base64.encodeToString(raw.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                connection.setRequestProperty("Authorization", "Basic " + encoded);
            }

            OutputStream os = connection.getOutputStream();
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8));
            writer.write(body);
            writer.flush();
            writer.close();
            os.close();

            int code = connection.getResponseCode();
            InputStream is = code >= 200 && code < 400 ? connection.getInputStream() : connection.getErrorStream();
            String response = readStream(is);
            boolean success = code >= 200 && code < 300;
            return new ApiResult(success, code, response == null || response.isEmpty() ? "HTTP " + code : response);
        } catch (Exception e) {
            return new ApiResult(false, 0, e.getClass().getSimpleName() + ": " + e.getMessage());
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String readStream(InputStream is) throws Exception {
        if (is == null) return "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }

    public static class ApiResult {
        public final boolean success;
        public final int code;
        public final String message;

        public ApiResult(boolean success, int code, String message) {
            this.success = success;
            this.code = code;
            this.message = message;
        }
    }
}
