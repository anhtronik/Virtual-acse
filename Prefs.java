package com.digitalizha.notifapisender;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedHashSet;
import java.util.Set;

public final class Prefs {
    private static final String NAME = "notif_api_sender_prefs";

    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_URL = "url";
    public static final String KEY_USE_AUTH = "use_auth";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_PASSWORD = "password";
    public static final String KEY_DELAY_SECONDS = "delay_seconds";
    public static final String KEY_CLEAR_NOTIF = "clear_notif";
    public static final String KEY_SELECTED_PACKAGES = "selected_packages";
    public static final String KEY_JSON_TEMPLATE = "json_template";
    public static final String KEY_SEND_ALL = "send_all";
    public static final String KEY_ONLY_CONTAINING = "only_containing";
    public static final String KEY_BLOCK_CONTAINING = "block_containing";

    public static final String DEFAULT_TEMPLATE = "{\n" +
            "  \"brand\": \"{not_app_name}\",\n" +
            "  \"content\": \"{notification}{not_sub_text}{not_title}{not_text_lines}{not_text_big}\",\n" +
            "  \"package\": \"{package}\",\n" +
            "  \"title\": \"{not_title}\",\n" +
            "  \"text\": \"{not_text}\",\n" +
            "  \"time\": \"{time}\"\n" +
            "}";

    private Prefs() {}

    public static SharedPreferences get(Context context) {
        return context.getApplicationContext().getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        return get(context).getBoolean(KEY_ENABLED, true);
    }

    public static String getUrl(Context context) {
        return get(context).getString(KEY_URL, "");
    }

    public static String getTemplate(Context context) {
        return get(context).getString(KEY_JSON_TEMPLATE, DEFAULT_TEMPLATE);
    }

    public static Set<String> getSelectedPackages(Context context) {
        return new LinkedHashSet<>(get(context).getStringSet(KEY_SELECTED_PACKAGES, new LinkedHashSet<String>()));
    }
}
