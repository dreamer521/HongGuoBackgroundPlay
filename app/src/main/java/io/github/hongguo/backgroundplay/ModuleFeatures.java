package io.github.hongguo.backgroundplay;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import java.lang.ref.WeakReference;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes.dex */
public final class ModuleFeatures {
    private static final int ADS = 1;
    public static final String ADS_ENABLED = "ads_enabled";
    private static final int COMPONENTS = 2;
    public static final String COMPONENTS_ENABLED = "components_enabled";
    private static final int DEFAULTS = 7;
    public static final String PREFS = "hongguo_module_features_v1";
    private static final int VIP = 4;
    public static final String VIP_ENABLED = "vip_enabled";
    private static volatile int enabled = 7;
    private static volatile boolean initialized;
    private static SharedPreferences loadedPreferences;
    private static final Object LOCK = new Object();
    private static final CopyOnWriteArrayList<WeakReference<Listener>> LISTENERS = new CopyOnWriteArrayList<>();

    public interface Listener {
        void onChanged(String str);
    }

    private ModuleFeatures() {
    }

    public static void initialize(Context context) {
        synchronized (LOCK) {
            SharedPreferences sharedPreferencesPreferences = preferences(context);
            if (!initialized || sharedPreferencesPreferences != loadedPreferences) {
                enabled = read(sharedPreferencesPreferences);
                loadedPreferences = sharedPreferencesPreferences;
                initialized = true;
            }
        }
        notifyListeners(null);
    }

    public static boolean adsEnabled() {
        return initialized && (enabled & 1) != 0;
    }

    public static boolean componentsEnabled() {
        return initialized && (enabled & 2) != 0;
    }

    public static boolean vipEnabled() {
        return initialized && (enabled & 4) != 0;
    }

    public static boolean componentsAvailable(Context context) {
        if (context == null) {
            return false;
        }
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return HostTargets.supportsComponentTrim(context.getPackageName(), Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode);
        } catch (PackageManager.NameNotFoundException | RuntimeException unused) {
            return false;
        }
    }

    public static void set(Context context, String str, boolean z) {
        int iBit = bit(str);
        synchronized (LOCK) {
            SharedPreferences sharedPreferencesPreferences = preferences(context);
            int i = sharedPreferencesPreferences == loadedPreferences ? enabled : read(sharedPreferencesPreferences);
            int i2 = z ? i | iBit : (~iBit) & i;
            if (!sharedPreferencesPreferences.edit().putBoolean(ADS_ENABLED, (i2 & 1) != 0).putBoolean(COMPONENTS_ENABLED, (i2 & 2) != 0).putBoolean(VIP_ENABLED, (i2 & 4) != 0).commit()) {
                throw new IllegalStateException("Unable to save module feature: " + str);
            }
            loadedPreferences = sharedPreferencesPreferences;
            enabled = i2;
            initialized = true;
        }
        notifyListeners(str);
    }

    public static void setAll(Context context, boolean z, boolean z2) {
        setAll(context, z, z2, vipEnabled());
    }

    public static void setAll(Context context, boolean z, boolean z2, boolean z3) {
        synchronized (LOCK) {
            SharedPreferences sharedPreferencesPreferences = preferences(context);
            if (!sharedPreferencesPreferences.edit().putBoolean(ADS_ENABLED, z).putBoolean(COMPONENTS_ENABLED, z2).putBoolean(VIP_ENABLED, z3).commit()) {
                throw new IllegalStateException("Unable to save module features");
            }
            loadedPreferences = sharedPreferencesPreferences;
            enabled = (z3 ? 4 : 0) | (z ? 1 : 0) | (z2 ? 2 : 0);
            initialized = true;
        }
        notifyListeners(null);
    }

    public static void reset(Context context) {
        synchronized (LOCK) {
            SharedPreferences sharedPreferencesPreferences = preferences(context);
            if (!sharedPreferencesPreferences.edit().remove(ADS_ENABLED).remove(COMPONENTS_ENABLED).remove(VIP_ENABLED).commit()) {
                throw new IllegalStateException("Unable to reset module features");
            }
            loadedPreferences = sharedPreferencesPreferences;
            enabled = DEFAULTS;
            initialized = true;
        }
        notifyListeners(null);
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static void addListener(Listener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener is null");
        }
        CopyOnWriteArrayList<WeakReference<Listener>> copyOnWriteArrayList = LISTENERS;
        synchronized (copyOnWriteArrayList) {
            for (WeakReference<Listener> weakReference : copyOnWriteArrayList) {
                Listener listener2 = weakReference.get();
                if (listener2 == listener) {
                    return;
                }
                if (listener2 == null) {
                    LISTENERS.remove(weakReference);
                }
            }
            LISTENERS.add(new WeakReference<>(listener));
        }
    }

    public static void removeListener(Listener listener) {
        CopyOnWriteArrayList<WeakReference<Listener>> copyOnWriteArrayList = LISTENERS;
        synchronized (copyOnWriteArrayList) {
            for (WeakReference<Listener> weakReference : copyOnWriteArrayList) {
                Listener listener2 = weakReference.get();
                if (listener2 == null || listener2 == listener) {
                    LISTENERS.remove(weakReference);
                }
            }
        }
    }

    public static void refreshVisibleViews() {
        notifyListeners(null);
    }

    public static boolean requiresPageReopen(String str) {
        bit(str);
        return true;
    }

    private static int bit(String str) {
        if (ADS_ENABLED.equals(str)) {
            return 1;
        }
        if (COMPONENTS_ENABLED.equals(str)) {
            return 2;
        }
        if (VIP_ENABLED.equals(str)) {
            return 4;
        }
        throw new IllegalArgumentException("Unknown module feature: " + str);
    }

    private static SharedPreferences preferences(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("context is null");
        }
        Context applicationContext = context.getApplicationContext();
        if (applicationContext != null) {
            context = applicationContext;
        }
        return context.getSharedPreferences(PREFS, 0);
    }

    private static int read(SharedPreferences sharedPreferences) {
        return (readBoolean(sharedPreferences, ADS_ENABLED) ? 1 : 0) | (readBoolean(sharedPreferences, COMPONENTS_ENABLED) ? 2 : 0) | (readBoolean(sharedPreferences, VIP_ENABLED) ? 4 : 0);
    }

    private static boolean readBoolean(SharedPreferences sharedPreferences, String str) {
        try {
            return sharedPreferences.getBoolean(str, true);
        } catch (ClassCastException unused) {
            return true;
        }
    }

    private static void notifyListeners(String str) {
        for (WeakReference<Listener> weakReference : LISTENERS) {
            Listener listener = weakReference.get();
            if (listener == null) {
                LISTENERS.remove(weakReference);
            } else {
                try {
                    listener.onChanged(str);
                } catch (RuntimeException unused) {
                }
            }
        }
    }
}
