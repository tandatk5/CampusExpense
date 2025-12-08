package com.example.campusexpense.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import java.util.Locale;

public final class LocaleUtils {
    private static final String PREFS_NAME = "user_prefs";
    private static final String KEY_LANGUAGE = "app_language";
    private static final String DEFAULT_LANG = "en";

    private LocaleUtils() {}

    public static Context applyLocale(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String lang = prefs.getString(KEY_LANGUAGE, DEFAULT_LANG);
        return updateResources(context, lang);
    }

    public static void setNewLocale(Context context, String language) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LANGUAGE, language)
                .apply();
        updateResources(context, language);
    }

    public static String getCurrentLanguage(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LANGUAGE, DEFAULT_LANG);
    }

    public static Locale getCurrentLocale(Context context) {
        return getLocaleForLanguage(getCurrentLanguage(context));
    }

    private static Locale getLocaleForLanguage(String language) {
        if ("vi".equalsIgnoreCase(language)) {
            return new Locale("vi", "VN");
        }
        return new Locale("en", "US");
    }

    private static Context updateResources(Context context, String language) {
        Locale locale = getLocaleForLanguage(language);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.setLocale(locale);
        config.setLayoutDirection(locale);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context = context.createConfigurationContext(config);
        }
        res.updateConfiguration(config, res.getDisplayMetrics());
        return context;
    }
}

