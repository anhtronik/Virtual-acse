package com.digitalizha.notifapisender;

import org.json.JSONObject;

public final class TemplateEngine {
    private TemplateEngine() {}

    public static String render(String template, NotificationData data) {
        String result = template;
        result = replace(result, "{brand}", data.appName);
        result = replace(result, "{not_app_name}", data.appName);
        result = replace(result, "{notification}", data.notification);
        result = replace(result, "{not_sub_text}", data.subText);
        result = replace(result, "{not_title}", data.title);
        result = replace(result, "{not_text}", data.text);
        result = replace(result, "{not_text_lines}", data.textLines);
        result = replace(result, "{not_text_big}", data.bigText);
        result = replace(result, "{package}", data.packageName);
        result = replace(result, "{key}", data.key);
        result = replace(result, "{post_time}", String.valueOf(data.postTime));
        result = replace(result, "{time}", data.time);
        return result;
    }

    private static String replace(String source, String key, String value) {
        return source.replace(key, escapeJsonString(value));
    }

    public static String escapeJsonString(String value) {
        if (value == null) value = "";
        String quoted = JSONObject.quote(value);
        if (quoted.length() >= 2) {
            return quoted.substring(1, quoted.length() - 1);
        }
        return "";
    }
}
