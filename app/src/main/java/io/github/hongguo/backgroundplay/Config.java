package io.github.hongguo.backgroundplay;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import io.github.libxposed.service.XposedService;

/* JADX INFO: loaded from: classes.dex */
public final class Config {
    public static final String AUTO_ENABLE_MIGRATION = "auto_enable_migration_v1";
    public static final String ENABLED = "enabled";
    public static final String PLAYBACK_NOTIFICATION_ENABLED = "playback_notification_enabled";
    public static final String PREFS = "background_play";

    private Config() {
    }

    public static boolean enabled(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        if (!sharedPreferences.getBoolean(AUTO_ENABLE_MIGRATION, false)) {
            sharedPreferences.edit().putBoolean("enabled", true).putBoolean(AUTO_ENABLE_MIGRATION, true).apply();
            syncRemote(true);
            return true;
        }
        return sharedPreferences.getBoolean("enabled", true);
    }

    public static void setEnabled(Context context, boolean z) {
        context.getSharedPreferences(PREFS, 0).edit().putBoolean("enabled", z).putBoolean(AUTO_ENABLE_MIGRATION, true).apply();
        syncRemote(z);
    }

    static void syncRemote(boolean z) {
        XposedService service = HongGuoApplication.getService();
        if (service == null) {
            return;
        }
        try {
            service.getRemotePreferences(PREFS).edit().putBoolean("enabled", z).putBoolean(AUTO_ENABLE_MIGRATION, true).apply();
        } catch (Throwable th) {
            Log.e("HongGuoBackgroundPlay", "remote preference write failed", th);
        }
    }
}
