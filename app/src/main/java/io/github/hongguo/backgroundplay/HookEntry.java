package io.github.hongguo.backgroundplay;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.media.AudioTrack;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;
import java.io.FileInputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;

/* JADX INFO: loaded from: classes.dex */
public final class HookEntry extends XposedModule {
    private static final String ACTION_NOTIFICATION_PAUSE = "io.github.hongguo.backgroundplay.NOTIFICATION_PAUSE";
    private static final String ACTION_NOTIFICATION_PLAY = "io.github.hongguo.backgroundplay.NOTIFICATION_PLAY";
    private static final int LISTEN_PARITY_HOST_VERSION = 74332;
    private static final String NOTIFICATION_CHANNEL = "hongguo_video_playback";
    private static final int NOTIFICATION_ID = 74032;
    private static final String TAG = "HongGuoBackgroundPlay";
    private static final String TARGET_DOMESTIC = "com.phoenix.read";
    private static volatile Context appContext;
    private static volatile Method engineSetVolume;
    private static volatile HookEntry instance;
    private static volatile MediaSession mediaSession;
    private static volatile boolean playbackPlaying;
    private static volatile PowerManager powerManager;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener remoteListener;
    private static volatile Object videoEngine;
    private volatile long targetVersion;
    private static final AtomicBoolean enabled = new AtomicBoolean(true);
    private static final AtomicBoolean inBackground = new AtomicBoolean(false);
    private static final AtomicBoolean foregroundLost = new AtomicBoolean(false);
    private static final AtomicBoolean explicitPlaybackCommand = new AtomicBoolean(false);
    private static final AtomicBoolean needsForegroundRecovery = new AtomicBoolean(false);
    private static final long USER_COMMAND_WINDOW_MS = 2500L;
    private static volatile long userCommandUntil;
    private static final AtomicInteger startedActivities = new AtomicInteger(0);
    private static final PlaybackHandoff playbackHandoff = new PlaybackHandoff();
    private static final PlaybackOwnership playbackOwnership = new PlaybackOwnership();
    private static final Object PLAYBACK_LOCK = new Object();
    private static final ThreadLocal<Activity> playbackOwnerScope = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> changingOwnerVolume = new ThreadLocal<>();
    private static final Map<Object, float[]> engineVolumes = new WeakHashMap();
    private static volatile WeakReference<Activity> selectedPlaybackOwner = new WeakReference<>(null);
    private static final ThreadLocal<Boolean> completingHandoff = new ThreadLocal<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean remoteListenerRegistered = new AtomicBoolean(false);
    private final AtomicBoolean listenParityChecked = new AtomicBoolean();
    private final AtomicBoolean applicationInitialized = new AtomicBoolean();
    private final AtomicBoolean hostFeaturesChecked = new AtomicBoolean();
    private volatile String targetPackage = "";

    public void onModuleLoaded(XposedModuleInterface.ModuleLoadedParam moduleLoadedParam) {
        instance = this;
        log("module loaded version=" + BuildConfig.VERSION_NAME + " build=" + BuildConfig.BUILD_ID + " process=" + moduleLoadedParam.getProcessName());
    }

    public void onPackageReady(XposedModuleInterface.PackageReadyParam packageReadyParam) {
        String packageName = packageReadyParam.getPackageName();
        log("package ready package=" + packageName + " first=" + packageReadyParam.isFirstPackage());
        if (HostTargets.isSupported(packageName)) {
            this.targetPackage = packageName;
            String strCurrentProcessName = currentProcessName();
            if (!packageName.equals(strCurrentProcessName)) {
                log("skip non-main process=" + strCurrentProcessName);
                return;
            }
            try {
                hookPauseDispatch();
                hookApplication();
                hookVideoEngine(packageReadyParam.getClassLoader());
                log("target hooks installed");
            } catch (Throwable th) {
                log("entry failure", th);
            }
        }
    }

    private void hookPauseDispatch() throws NoSuchMethodException {
        Method[] methodArr = {Instrumentation.class.getDeclaredMethod("callActivityOnCreate", Activity.class, Bundle.class), Instrumentation.class.getDeclaredMethod("callActivityOnStart", Activity.class), Instrumentation.class.getDeclaredMethod("callActivityOnResume", Activity.class)};
        for (int i = 0; i < 3; i++) {
            hook(methodArr[i]).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda2
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return HookEntry.lambda$hookPauseDispatch$0(chain);
                }
            });
        }
        hook(Instrumentation.class.getDeclaredMethod("callActivityOnPause", Activity.class)).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda3
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return HookEntry.lambda$hookPauseDispatch$1(chain);
            }
        });
        log("hooked Activity pause dispatch");
    }

    static /* synthetic */ Object lambda$hookPauseDispatch$0(XposedInterface.Chain chain) throws Throwable {
        Activity activity = (Activity) chain.getArgs().get(0);
        if (!isPlaybackActivity(activity)) {
            return chain.proceed();
        }
        synchronized (PLAYBACK_LOCK) {
            playbackOwnership.activateOwner(activity);
            selectedPlaybackOwner = new WeakReference<>(activity);
        }
        Activity activityEnterPlaybackOwnerScope = enterPlaybackOwnerScope(activity);
        try {
            return chain.proceed();
        } finally {
            leavePlaybackOwnerScope(activityEnterPlaybackOwnerScope);
        }
    }

    static /* synthetic */ Object lambda$hookPauseDispatch$1(XposedInterface.Chain chain) throws Throwable {
        if (enabled.get() && startedActivities.get() <= 1) {
            playbackHandoff.beginPause(chain.getArgs().get(0), SystemClock.elapsedRealtime());
        }
        return chain.proceed();
    }

    private void hookApplication() throws NoSuchMethodException {
        hook(Application.class.getDeclaredMethod("attach", Context.class)).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return HookEntry.this.m1x921ce7d9(chain);
            }
        });
        log("hooked Application.attach");
    }

    /* JADX INFO: renamed from: lambda$hookApplication$2$io-github-hongguo-backgroundplay-HookEntry, reason: not valid java name */
    /* synthetic */ Object m1x921ce7d9(XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        Application application = (Application) chain.getThisObject();
        Context applicationContext = application.getApplicationContext();
        if (applicationContext == null) {
            applicationContext = application;
        }
        appContext = applicationContext;
        if (!HostTargets.isSupported(application.getPackageName())) {
            return objProceed;
        }
        initializeHostFeatures(application);
        if (!this.applicationInitialized.compareAndSet(false, true)) {
            return objProceed;
        }
        AtomicBoolean atomicBoolean = enabled;
        atomicBoolean.set(readEnabled());
        log("application attached enabled=" + atomicBoolean.get());
        initMediaSession(application);
        try {
            powerManager = (PowerManager) application.getSystemService("power");
        } catch (RuntimeException unused) {
        }
        registerReceiver(application);
        application.registerActivityLifecycleCallbacks(new AnonymousClass1());
        return objProceed;
    }

    /* JADX INFO: renamed from: io.github.hongguo.backgroundplay.HookEntry$1, reason: invalid class name */
    class AnonymousClass1 implements Application.ActivityLifecycleCallbacks {
        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityCreated(Activity activity, Bundle bundle) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityDestroyed(Activity activity) {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
        }

        AnonymousClass1() {
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityStarted(Activity activity) {
            int before = HookEntry.startedActivities.getAndIncrement();
            boolean recover = HookEntry.needsForegroundRecovery.get() || HookEntry.inBackground.get();
            HookEntry.inBackground.set(false);
            HookEntry.foregroundLost.set(false);
            if (HookEntry.isPlaybackActivity(activity) && (recover || before == 0)) {
                HookEntry.recoverPlaybackState(activity, "activity-start");
                HookEntry.needsForegroundRecovery.set(false);
            }
            HookEntry.finishPlaybackHandoff(HookEntry.playbackHandoff.foreground(activity, false));
            HookEntry.sendHostState(activity, false);
            HookEntry.publishSession();
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityResumed(Activity activity) {
            boolean recover = HookEntry.needsForegroundRecovery.get() || HookEntry.inBackground.get();
            HookEntry.inBackground.set(false);
            HookEntry.foregroundLost.set(false);
            if (HookEntry.isPlaybackActivity(activity) && recover) {
                HookEntry.recoverPlaybackState(activity, "activity-resume");
                HookEntry.needsForegroundRecovery.set(false);
            }
            HookEntry.finishPlaybackHandoff(HookEntry.playbackHandoff.foreground(activity, true));
            HookEntry.sendHostState(activity, false);
            HookEntry.publishSession();
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityPaused(Activity activity) {
            if (HookEntry.startedActivities.get() <= 1) {
                HookEntry.foregroundLost.set(true);
            }
            if (!HookEntry.enabled.get() || HookEntry.startedActivities.get() > 1) {
                return;
            }
            HookEntry.playbackHandoff.beginPause(activity, SystemClock.elapsedRealtime());
        }

        @Override // android.app.Application.ActivityLifecycleCallbacks
        public void onActivityStopped(final Activity activity) {
            HookEntry.startedActivities.updateAndGet(new IntUnaryOperator() { // from class: io.github.hongguo.backgroundplay.HookEntry$1$$ExternalSyntheticLambda0
                @Override // java.util.function.IntUnaryOperator
                public final int applyAsInt(int i) {
                    return Math.max(0, i - 1);
                }
            });
            if (activity.isChangingConfigurations()) {
                return;
            }
            HookEntry.MAIN.postDelayed(new Runnable() { // from class: io.github.hongguo.backgroundplay.HookEntry$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    HookEntry.AnonymousClass1.lambda$onActivityStopped$1(activity);
                }
            }, 500L);
        }

        static /* synthetic */ void lambda$onActivityStopped$1(Activity activity) {
            if (HookEntry.startedActivities.get() == 0) {
                HookEntry.inBackground.set(true);
                HookEntry.needsForegroundRecovery.set(true);
                if (!HookEntry.enabled.get()) {
                    HookEntry.pauseForDisabledBackground();
                }
                HookEntry.sendHostState(activity, true);
                HookEntry.publishSession();
            }
        }
    }

    private void initializeHostFeatures(Application application) {
        if (application != null && HostTargets.isSupported(application.getPackageName()) && this.hostFeaturesChecked.compareAndSet(false, true)) {
            String packageName = application.getPackageName();
            long longVersionCode = this.targetVersion;
            if (longVersionCode == 0) {
                try {
                    PackageInfo packageInfo = application.getPackageManager().getPackageInfo(packageName, 0);
                    longVersionCode = Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode;
                    this.targetVersion = longVersionCode;
                } catch (Exception e) {
                    log("host version unavailable package=" + packageName, e);
                    return;
                }
            }
            if (!packageName.equals(this.targetPackage)) {
                this.targetPackage = packageName;
            }
            if (!HostTargets.isSupportedVersion(packageName, longVersionCode)) {
                log("host contract rejected package=" + packageName + " versionCode=" + longVersionCode);
                return;
            }
            log("host contract accepted package=" + packageName + " versionCode=" + longVersionCode);
            try {
                ModuleFeatures.initialize(application);
            } catch (LinkageError | RuntimeException e2) {
                log("module feature settings unavailable", e2);
            }
            if (!HostTargets.supportsListenParity(packageName)) {
                try {
                    HostNotificationHooks.install(this, application.getClassLoader());
                } catch (LinkageError | RuntimeException e0) {
                    log("shared notification command hooks unavailable", e0);
                }
                try {
                    HostSettingsEntry.install(this, application.getClassLoader(), application);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e3) {
                    log("shared settings entry unavailable", e3);
                }
                try {
                    VipUnlockHooks.install(this, application.getClassLoader(), application);
                } catch (LinkageError | RuntimeException e4) {
                    log("shared vip hooks unavailable", e4);
                }
                try {
                    AdBlockHooks.install(this, application.getClassLoader());
                } catch (LinkageError | RuntimeException e5) {
                    log("shared ad decision hooks unavailable", e5);
                }
                try {
                    SdkAdConfigHooks.install(this, application.getClassLoader());
                } catch (LinkageError | RuntimeException e6) {
                    log("shared sdk ad config hooks unavailable", e6);
                }
                try {
                    ComponentTrimHooks.install(this, application.getClassLoader(), application);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e7) {
                    log("shared component trim hooks unavailable", e7);
                }
                log("shared media-session/background playback adapters active package=" + packageName);
                return;
            }
            installListenParity(application);
        }
    }

    private void installListenParity(Application application) {
        if (TARGET_DOMESTIC.equals(application.getPackageName()) && this.listenParityChecked.compareAndSet(false, true)) {
            try {
                int i = application.getPackageManager().getPackageInfo(TARGET_DOMESTIC, 0).versionCode;
                if (i != LISTEN_PARITY_HOST_VERSION) {
                    log("listen parity: unsupported host versionCode=" + i);
                    return;
                }
                ClassLoader classLoader = application.getClassLoader();
                try {
                    ModuleFeatures.initialize(application);
                } catch (LinkageError | RuntimeException e) {
                    log("module feature settings unavailable", e);
                }
                try {
                    HostNotificationHooks.install(this, classLoader);
                } catch (LinkageError | RuntimeException e0) {
                    log("notification command hooks unavailable", e0);
                }
                try {
                    HostSettingsEntry.install(this, classLoader, application);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e2) {
                    log("native module settings entry unavailable", e2);
                }
                try {
                    ListenSmallWindowParity.install(this, classLoader);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e3) {
                    log("native small-window menu unavailable", e3);
                }
                try {
                    ListenSmallWindowCloseParity.install(this, classLoader);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e4) {
                    log("native small-window close adaptation unavailable", e4);
                }
                try {
                    AdBlockHooks.install(this, classLoader);
                } catch (LinkageError | RuntimeException e5) {
                    log("ad decision hooks unavailable", e5);
                }
                try {
                    SdkAdConfigHooks.install(this, classLoader);
                } catch (LinkageError | RuntimeException e6) {
                    log("SDK ad configuration hooks unavailable", e6);
                }
                try {
                    ComponentTrimHooks.install(this, classLoader, application);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e7) {
                    log("component trim hooks unavailable", e7);
                }
                try {
                    VipUnlockHooks.install(this, classLoader, application);
                } catch (LinkageError | RuntimeException e8) {
                    log("vip hooks unavailable", e8);
                }
                try {
                    PlaybackOwnerBinding.install(this, classLoader);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e9) {
                    log("single player: native ownership binding unavailable", e9);
                }
                try {
                    ListenCollectParity.install(this, classLoader);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e10) {
                    log("listen parity: collection hook unavailable", e10);
                }
                try {
                    ListenDanmakuParity.install(this, classLoader);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e11) {
                    log("listen parity: danmaku hook unavailable", e11);
                }
                try {
                    ListenFullscreenParity.install(this, classLoader);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e12) {
                    log("listen parity: fullscreen hook unavailable", e12);
                }
                try {
                    ListenTimerParity.install(this, classLoader);
                    log("listen parity: timer hook installed");
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e13) {
                    log("listen parity: timer hook unavailable", e13);
                }
                try {
                    ListenMainUi.install(this, classLoader);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e14) {
                    log("listen main UI adaptation unavailable", e14);
                }
                try {
                    ListenDefaultRoute.install(this, classLoader);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e15) {
                    log("listen default route unavailable", e15);
                }
                try {
                    ListenBackgroundMenu.install(this, classLoader, application);
                } catch (LinkageError | ReflectiveOperationException | RuntimeException e16) {
                    log("listen background menu unavailable", e16);
                }
            } catch (Exception e17) {
                log("listen parity: host version unavailable", e17);
            }
        }
    }

    static String currentHostPackage() {
        HookEntry hookEntry = instance;
        return hookEntry == null ? "" : hookEntry.targetPackage;
    }

    private static String currentProcessName() {
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                return Application.getProcessName();
            }
            FileInputStream fileInputStream = new FileInputStream("/proc/self/cmdline");
            try {
                byte[] bArr = new byte[256];
                int i = fileInputStream.read(bArr);
                int i2 = 0;
                while (i2 < i && bArr[i2] != 0) {
                    i2++;
                }
                String str = new String(bArr, 0, i2, "UTF-8");
                fileInputStream.close();
                return str;
            } catch (Throwable th) {
                try {
                    fileInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            log("process name unavailable", th3);
            return "";
        }
    }

    private boolean readEnabled() {
        boolean zContains;
        boolean z = true;
        try {
            SharedPreferences sharedPreferences = appContext.getSharedPreferences("background_play_host", 0);
            zContains = sharedPreferences.contains("enabled");
            try {
                z = sharedPreferences.getBoolean("enabled", true);
            } catch (RuntimeException e) {
                log("local background preference read failed", e);
                z = true;
            }
        } catch (RuntimeException e2) {
            log("local background preference read failed", e2);
            z = true;
            zContains = false;
        }
        try {
            SharedPreferences remotePreferences = getRemotePreferences(Config.PREFS);
            if (remoteListenerRegistered.compareAndSet(false, true)) {
                remoteListener = new SharedPreferences.OnSharedPreferenceChangeListener() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda4
                    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
                    public final void onSharedPreferenceChanged(SharedPreferences sharedPreferences2, String str) {
                        HookEntry.lambda$readEnabled$3(sharedPreferences2, str);
                    }
                };
                remotePreferences.registerOnSharedPreferenceChangeListener(remoteListener);
            }
            return zContains ? z : remotePreferences.getBoolean("enabled", true);
        } catch (Throwable th) {
            log("remote preference read failed", th);
            return z;
        }
    }

    static /* synthetic */ void lambda$readEnabled$3(SharedPreferences sharedPreferences, String str) {
        if ("enabled".equals(str)) {
            AtomicBoolean atomicBoolean = enabled;
            atomicBoolean.set(sharedPreferences.getBoolean("enabled", true));
            if (appContext != null) {
                appContext.getSharedPreferences("background_play_host", 0).edit().putBoolean("enabled", atomicBoolean.get()).apply();
            }
            if (!atomicBoolean.get() && inBackground.get()) {
                pauseForDisabledBackground();
            }
            log("remote toggle enabled=" + atomicBoolean.get());
            publishSession();
        }
    }

    private static void registerReceiver(Context context) {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ToggleReceiver.ACTION_SET);
        intentFilter.addAction(ToggleReceiver.ACTION_HOST_STATE);
        intentFilter.addAction(ACTION_NOTIFICATION_PLAY);
        intentFilter.addAction(ACTION_NOTIFICATION_PAUSE);
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        BroadcastReceiver broadcastReceiver = new BroadcastReceiver() { // from class: io.github.hongguo.backgroundplay.HookEntry.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (ToggleReceiver.ACTION_SET.equals(intent.getAction())) {
                    HookEntry.enabled.set(intent.getBooleanExtra("enabled", true));
                    if (!HookEntry.enabled.get() && HookEntry.inBackground.get()) {
                        HookEntry.pauseForDisabledBackground();
                    }
                    HookEntry.publishSession();
                    return;
                }
                if (HookEntry.ACTION_NOTIFICATION_PLAY.equals(intent.getAction())) {
                    HookEntry.markUserPlaybackCommand("module-notification-play");
                    HookEntry.invokeEngine("play");
                    boolean unused = HookEntry.playbackPlaying = true;
                    HookEntry.publishSession();
                    return;
                }
                if (HookEntry.ACTION_NOTIFICATION_PAUSE.equals(intent.getAction())) {
                    HookEntry.markUserPlaybackCommand("module-notification-pause");
                    HookEntry.explicitPlaybackCommand.set(true);
                    try {
                        HookEntry.invokeEngine("pause");
                        HookEntry.explicitPlaybackCommand.set(false);
                        boolean unused2 = HookEntry.playbackPlaying = false;
                        HookEntry.publishSession();
                        return;
                    } catch (Throwable th) {
                        HookEntry.explicitPlaybackCommand.set(false);
                        throw th;
                    }
                }
                if (ToggleReceiver.ACTION_HOST_STATE.equals(intent.getAction())) {
                    boolean booleanExtra = intent.getBooleanExtra(ToggleReceiver.EXTRA_BACKGROUND, false);
                    if (HookEntry.inBackground.getAndSet(booleanExtra) != booleanExtra) {
                        HookEntry.log("host background=" + booleanExtra);
                        HookEntry.publishSession();
                        return;
                    }
                    return;
                }
                if ("android.intent.action.SCREEN_OFF".equals(intent.getAction())) {
                    HookEntry.inBackground.set(true);
                    HookEntry.needsForegroundRecovery.set(true);
                    if (!HookEntry.enabled.get()) {
                        HookEntry.pauseForDisabledBackground();
                    }
                    HookEntry.sendHostState(context2, true);
                    HookEntry.publishSession();
                }
            }
        };
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(broadcastReceiver, intentFilter, 4);
        } else {
            context.registerReceiver(broadcastReceiver, intentFilter);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void sendHostState(Context context, boolean z) {
        Intent intent = new Intent(ToggleReceiver.ACTION_HOST_STATE).setPackage(context.getPackageName());
        intent.putExtra(ToggleReceiver.EXTRA_BACKGROUND, z);
        context.sendBroadcast(intent);
    }

    private void hookVideoEngine(ClassLoader classLoader) {
        try {
            Class<?> cls = Class.forName("com.ss.ttvideoengine.TTVideoEngine", false, classLoader);
            if (HostTargets.isShared(this.targetPackage)) {
                hookSharedVideoEngine(cls);
                hookSharedAudioTrack();
                return;
            }
            installEngineVolumeGuard(cls);
            hook(cls.getDeclaredMethod("play", new Class[0])).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda9
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return HookEntry.lambda$hookVideoEngine$4(chain);
                }
            });
            hook(cls.getDeclaredMethod("pause", new Class[0])).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda10
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return HookEntry.lambda$hookVideoEngine$5(chain);
                }
            });
            String[] strArr = {BuildConfig.BUILD_TYPE, "releaseAsync"};
            for (int i = 0; i < 2; i++) {
                String str = strArr[i];
                try {
                    hook(cls.getDeclaredMethod(str, new Class[0])).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda1
                        public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                            return HookEntry.lambda$hookVideoEngine$6(chain);
                        }
                    });
                } catch (NoSuchMethodException unused) {
                    log("single player: optional " + str + " hook unavailable");
                }
            }
            log("hooked TTVideoEngine");
        } catch (Throwable th) {
            log("TTVideoEngine hook unavailable", th);
        }
    }

    static /* synthetic */ Object lambda$hookVideoEngine$4(XposedInterface.Chain chain) throws Throwable {
        synchronized (PLAYBACK_LOCK) {
            if (!enabled.get() && inBackground.get()) {
                log("background playback disabled: native autoplay suppressed");
                return null;
            }
            Object thisObject = chain.getThisObject();
            boolean userCommand = isUserPlaybackCommand();
            Activity activityPlaybackOwnerScope = playbackOwnerScope();
            if (activityPlaybackOwnerScope != null && !isSelectedPlaybackOwner(activityPlaybackOwnerScope)) {
                log("single player: blocked stale scoped play engine=" + engineId(thisObject));
                return null;
            }
            if (activityPlaybackOwnerScope != null) {
                PlaybackOwnership playbackOwnership2 = playbackOwnership;
                if (playbackOwnership2.ownerOf(thisObject) == null) {
                    playbackOwnership2.bind(thisObject, activityPlaybackOwnerScope);
                }
            }
            PlaybackOwnership playbackOwnership3 = playbackOwnership;
            PlaybackOwnership.Decision decisionAcquire = playbackOwnership3.acquire(thisObject);
            if (!decisionAcquire.allowed && (userCommand || isForegroundStaleRecovery(decisionAcquire.reason))) {
                PlaybackOwnership.Decision forced = playbackOwnership3.forceAcquire(thisObject);
                if (forced.allowed) {
                    log("single player: recovered " + decisionAcquire.reason + " as " + forced.reason + " engine=" + engineId(thisObject) + " userCommand=" + userCommand);
                    decisionAcquire = forced;
                }
            }
            if (!decisionAcquire.allowed) {
                setOwnershipVolume(thisObject, false);
                log("single player: blocked " + decisionAcquire.reason + " engine=" + engineId(thisObject));
                return null;
            }
            if (decisionAcquire.previous != null && !quiescePreviousEngine(decisionAcquire.previous)) {
                if (!userCommand) {
                    playbackOwnership3.failedAcquire(thisObject, decisionAcquire.previous);
                    log("single player: handoff aborted; previous player did not pause");
                    return null;
                }
                log("single player: user command continues after failed handoff pause engine=" + engineId(decisionAcquire.previous));
            }
            finishPlaybackHandoff(playbackHandoff.beforePlay(thisObject));
            videoEngine = thisObject;
            setOwnershipVolume(thisObject, true);
            try {
                Object objProceed = chain.proceed();
                playbackPlaying = true;
                log("TTVideoEngine.play invoked engine=" + engineId(thisObject) + " owner=" + engineId(playbackOwnership3.ownerOf(thisObject)) + " decision=" + decisionAcquire.reason);
                publishSession();
                return objProceed;
            } catch (Throwable th) {
                setOwnershipVolume(thisObject, false);
                PlaybackOwnership playbackOwnership4 = playbackOwnership;
                playbackOwnership4.failedAcquire(thisObject, decisionAcquire.previous);
                videoEngine = playbackOwnership4.current();
                playbackPlaying = false;
                throw th;
            }
        }
    }

    static /* synthetic */ Object lambda$hookVideoEngine$5(XposedInterface.Chain chain) throws Throwable {
        Object thisObject = chain.getThisObject();
        boolean userCommand = isUserPlaybackCommand();
        if (!userCommand && !Boolean.TRUE.equals(completingHandoff.get()) && !ListenTimerParity.isTimerPause() && !ListenSmallWindowCloseParity.isNativeStop() && enabled.get() && inBackground.get() && thisObject == videoEngine && playbackPlaying) {
            log("deferred playback pause while background playback is enabled");
            return null;
        }
        if (enabled.get() && !userCommand && !Boolean.TRUE.equals(completingHandoff.get()) && !ListenTimerParity.isTimerPause() && !ListenSmallWindowCloseParity.isNativeStop() && thisObject == videoEngine && playbackPlaying && playbackHandoff.deferPause(thisObject, SystemClock.elapsedRealtime())) {
            log("deferred playback pause during activity transition");
            return null;
        }
        Object objProceed = chain.proceed();
        playbackHandoff.paused(thisObject);
        if (thisObject == videoEngine) {
            playbackPlaying = false;
            log("TTVideoEngine.pause invoked");
            publishSession();
        }
        return objProceed;
    }

    static /* synthetic */ Object lambda$hookVideoEngine$6(XposedInterface.Chain chain) throws Throwable {
        PlaybackOwnership playbackOwnership2;
        long jBeginRelease;
        Object thisObject = chain.getThisObject();
        Object obj = PLAYBACK_LOCK;
        synchronized (obj) {
            playbackOwnership2 = playbackOwnership;
            jBeginRelease = playbackOwnership2.beginRelease(thisObject);
        }
        Object objProceed = chain.proceed();
        boolean cleared = false;
        synchronized (obj) {
            if (playbackOwnership2.released(thisObject, jBeginRelease)) {
                playbackHandoff.paused(thisObject);
                engineVolumes.remove(thisObject);
                if (videoEngine == thisObject) {
                    videoEngine = null;
                    playbackPlaying = false;
                    cleared = true;
                }
            }
        }
        if (cleared) {
            publishSession();
        }
        return objProceed;
    }

    private void hookSharedVideoEngine(Class<?> cls) throws NoSuchMethodException {
        hook(cls.getDeclaredMethod("play", new Class[0])).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda6
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return HookEntry.this.m2xd0d9200c(chain);
            }
        });
        hook(cls.getDeclaredMethod("pause", new Class[0])).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda7
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return HookEntry.lambda$hookSharedVideoEngine$8(chain);
            }
        });
        log("shared-host TTVideoEngine adapter installed package=" + this.targetPackage);
    }

    /* JADX INFO: renamed from: lambda$hookSharedVideoEngine$7$io-github-hongguo-backgroundplay-HookEntry, reason: not valid java name */
    /* synthetic */ Object m2xd0d9200c(XposedInterface.Chain chain) throws Throwable {
        Object thisObject = chain.getThisObject();
        Object objProceed = chain.proceed();
        videoEngine = thisObject;
        playbackPlaying = true;
        log("TTVideoEngine.play passed through shared host engine=" + engineId(thisObject) + " package=" + this.targetPackage);
        publishSession();
        return objProceed;
    }

    static /* synthetic */ Object lambda$hookSharedVideoEngine$8(XposedInterface.Chain chain) throws Throwable {
        Object thisObject = chain.getThisObject();
        boolean z = isUserPlaybackCommand();
        boolean z2 = enabled.get();
        AtomicBoolean atomicBoolean = inBackground;
        boolean z3 = atomicBoolean.get() || foregroundLost.get();
        boolean zScreenNotInteractive = screenNotInteractive();
        boolean z4 = thisObject == videoEngine;
        boolean z5 = playbackPlaying;
        if (!z && z2 && ((z3 || zScreenNotInteractive) && z4 && z5)) {
            log("deferred shared-host pause while background playback is enabled");
            return null;
        }
        log("shared-host pause guard missed: explicit=" + z + " enabled=" + z2 + " background=" + atomicBoolean.get() + " foregroundLost=" + foregroundLost.get() + " screenOff=" + zScreenNotInteractive + " sameEngine=" + z4 + " playing=" + z5 + " engine=" + engineId(thisObject) + " current=" + engineId(videoEngine));
        Object objProceed = chain.proceed();
        if (thisObject == videoEngine) {
            playbackPlaying = false;
            log("shared-host TTVideoEngine.pause invoked");
            publishSession();
        }
        return objProceed;
    }

    private void hookSharedAudioTrack() {
        String[] strArr = {"pause", "stop"};
        for (int i = 0; i < 2; i++) {
            final String str = strArr[i];
            try {
                hook(AudioTrack.class.getDeclaredMethod(str, new Class[0])).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda8
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return HookEntry.lambda$hookSharedAudioTrack$9(str, chain);
                    }
                });
                log("shared-host AudioTrack." + str + " guard installed");
            } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                log("shared-host AudioTrack." + str + " guard unavailable", e);
            }
        }
    }

    static /* synthetic */ Object lambda$hookSharedAudioTrack$9(String str, XposedInterface.Chain chain) throws Throwable {
        if (enabled.get() && playbackPlaying && ((inBackground.get() || foregroundLost.get() || screenNotInteractive()) && !isUserPlaybackCommand())) {
            log("deferred shared-host AudioTrack." + str + " while background playback is enabled");
            return null;
        }
        return chain.proceed();
    }

    private static boolean screenNotInteractive() {
        PowerManager powerManager2 = powerManager;
        if (powerManager2 == null) {
            return false;
        }
        try {
            return !powerManager2.isInteractive();
        } catch (RuntimeException unused) {
            return false;
        }
    }

    private void installEngineVolumeGuard(Class<?> cls) throws NoSuchMethodException {
        Method declaredMethod = cls.getDeclaredMethod("setVolume", Float.TYPE, Float.TYPE);
        engineSetVolume = declaredMethod;
        hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HookEntry$$ExternalSyntheticLambda5
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return HookEntry.lambda$installEngineVolumeGuard$10(chain);
            }
        });
    }

    static /* synthetic */ Object lambda$installEngineVolumeGuard$10(XposedInterface.Chain chain) throws Throwable {
        if (Boolean.TRUE.equals(changingOwnerVolume.get())) {
            return chain.proceed();
        }
        synchronized (PLAYBACK_LOCK) {
            Object thisObject = chain.getThisObject();
            engineVolumes.put(thisObject, new float[]{((Number) chain.getArgs().get(0)).floatValue(), ((Number) chain.getArgs().get(1)).floatValue()});
            Object objCurrent = playbackOwnership.current();
            if (objCurrent != null && objCurrent != thisObject) {
                return chain.proceed(new Object[]{Float.valueOf(0.0f), Float.valueOf(0.0f)});
            }
            return chain.proceed();
        }
    }

    private static boolean quiescePreviousEngine(Object obj) {
        boolean ownershipVolume = setOwnershipVolume(obj, false);
        completingHandoff.set(true);
        try {
            try {
                obj.getClass().getMethod("pause", new Class[0]).invoke(obj, new Object[0]);
                log("single player: previous engine paused engine=" + engineId(obj) + " muted=" + ownershipVolume);
                return true;
            } finally {
                completingHandoff.remove();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            log("single player: previous engine pause failed engine=" + engineId(obj), e);
            completingHandoff.remove();
            return false;
        }
    }

    private static boolean setOwnershipVolume(Object obj, boolean z) {
        float f;
        if (obj == null || engineSetVolume == null) {
            return false;
        }
        ThreadLocal<Boolean> threadLocal = changingOwnerVolume;
        Boolean bool = threadLocal.get();
        threadLocal.set(true);
        try {
            try {
                float[] fArr = engineVolumes.get(obj);
                float f2 = 1.0f;
                if (z) {
                    f = fArr == null ? 1.0f : fArr[0];
                } else {
                    f = 0.0f;
                }
                if (!z) {
                    f2 = 0.0f;
                } else if (fArr != null) {
                    f2 = fArr[1];
                }
                engineSetVolume.invoke(obj, Float.valueOf(f), Float.valueOf(f2));
                if (bool == null) {
                }
                return true;
            } finally {
                if (bool == null) {
                    changingOwnerVolume.remove();
                } else {
                    changingOwnerVolume.set(bool);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            log("single player: volume guard failed engine=" + engineId(obj), e);
            if (bool == null) {
                changingOwnerVolume.remove();
            } else {
                changingOwnerVolume.set(bool);
            }
            return false;
        }
    }

    static void bindPlaybackEngine(Object obj, Activity activity, boolean z) {
        if (obj == null || activity == null) {
            return;
        }
        synchronized (PLAYBACK_LOCK) {
            Activity activity2 = selectedPlaybackOwner.get();
            if (activity2 == null || activity2 == activity || playbackOwnership.ownerOf(obj) != activity2) {
                if (z) {
                    playbackOwnership.rebind(obj, activity);
                } else {
                    playbackOwnership.bind(obj, activity);
                }
            }
        }
    }

    static Activity playbackOwnerScope() {
        return playbackOwnerScope.get();
    }

    static Activity enterPlaybackOwnerScope(Activity activity) {
        ThreadLocal<Activity> threadLocal = playbackOwnerScope;
        Activity activity2 = threadLocal.get();
        if (activity != null) {
            threadLocal.set(activity);
        }
        return activity2;
    }

    static void leavePlaybackOwnerScope(Activity activity) {
        if (activity == null) {
            playbackOwnerScope.remove();
        } else {
            playbackOwnerScope.set(activity);
        }
    }

    static boolean isSelectedPlaybackOwner(Activity activity) {
        return selectedPlaybackOwner.get() == activity;
    }

    static boolean hasLiveSelectedPlaybackOwner() {
        Activity activity = selectedPlaybackOwner.get();
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    static void adoptPlaybackOwner(Activity activity) {
        if (activity == null) {
            return;
        }
        synchronized (PLAYBACK_LOCK) {
            playbackOwnership.activateOwner(activity);
            selectedPlaybackOwner = new WeakReference<>(activity);
        }
    }

    static void markUserPlaybackCommand(String source) {
        userCommandUntil = SystemClock.elapsedRealtime() + USER_COMMAND_WINDOW_MS;
        log("user playback command source=" + source);
    }

    static boolean isUserPlaybackCommand() {
        return explicitPlaybackCommand.get() || SystemClock.elapsedRealtime() < userCommandUntil;
    }

    private static void recoverPlaybackState(Activity activity, String reason) {
        Object previousEngine = videoEngine;
        boolean activePlaying = false;
        if (previousEngine != null) {
            try {
                Object state = previousEngine.getClass().getMethod("getPlaybackState", new Class[0]).invoke(previousEngine, new Object[0]);
                activePlaying = state instanceof Number && ((Number) state).intValue() == 1;
            } catch (Throwable th) {
                log("foreground recovery: engine state unavailable engine=" + engineId(previousEngine) + " reason=" + th.getClass().getSimpleName());
            }
        }
        synchronized (PLAYBACK_LOCK) {
            playbackOwnership.resetForForeground(activity, activePlaying ? previousEngine : null);
            playbackHandoff.reset();
            PlaybackOwnerBinding.clearOwners();
            selectedPlaybackOwner = new WeakReference<>(activity);
            explicitPlaybackCommand.set(false);
            userCommandUntil = 0L;
            videoEngine = previousEngine;
            playbackPlaying = activePlaying;
        }
        log("foreground recovery reason=" + reason + " engine=" + engineId(previousEngine) + " playing=" + activePlaying);
    }

    private static boolean isForegroundStaleRecovery(String reason) {
        if (!"released".equals(reason) && !"retired".equals(reason) && !"unbound".equals(reason)) {
            return false;
        }
        return enabled.get() && !inBackground.get() && !foregroundLost.get() && !screenNotInteractive() && !playbackPlaying;
    }

    private static boolean isPlaybackActivity(Activity activity) {
        String name = activity.getClass().getName();
        return "com.dragon.read.pages.main.MainFragmentActivity".equals(name) || "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity".equals(name) || "com.dragon.read.component.shortvideo.impl.fullscreen.ShortSeriesLandActivity".equals(name);
    }

    private static String engineId(Object obj) {
        if (obj == null) {
            return "none";
        }
        return obj.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(obj));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void finishPlaybackHandoff(Object obj) {
        if (obj == null) {
            return;
        }
        completingHandoff.set(true);
        try {
            try {
                obj.getClass().getMethod("pause", new Class[0]).invoke(obj, new Object[0]);
                log("paused previous playback engine during handoff");
            } finally {
                completingHandoff.remove();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            log("failed to pause previous playback engine during handoff", e);
            completingHandoff.remove();
        }
    }

    private static void initMediaSession(Context context) {
        try {
            MediaSession mediaSession2 = new MediaSession(context, "HongGuoVideo");
            mediaSession2.setFlags(3);
            mediaSession2.setCallback(new MediaSession.Callback() { // from class: io.github.hongguo.backgroundplay.HookEntry.3
                @Override // android.media.session.MediaSession.Callback
                public void onPlay() {
                    HookEntry.markUserPlaybackCommand("module-media-session-play");
                    HookEntry.invokeEngine("play");
                    boolean unused = HookEntry.playbackPlaying = true;
                    HookEntry.publishSession();
                }

                @Override // android.media.session.MediaSession.Callback
                public void onPause() {
                    HookEntry.markUserPlaybackCommand("module-media-session-pause");
                    HookEntry.explicitPlaybackCommand.set(true);
                    try {
                        HookEntry.invokeEngine("pause");
                        HookEntry.explicitPlaybackCommand.set(false);
                        boolean unused = HookEntry.playbackPlaying = false;
                        HookEntry.publishSession();
                    } catch (Throwable th) {
                        HookEntry.explicitPlaybackCommand.set(false);
                        throw th;
                    }
                }
            });
            mediaSession2.setMetadata(new MediaMetadata.Builder().putString("android.media.metadata.TITLE", "红果短剧").putString("android.media.metadata.ARTIST", "短剧视频").build());
            mediaSession = mediaSession2;
            publishSession();
            log("video media session ready");
        } catch (Throwable th) {
            log("media session failed", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void invokeEngine(String str) {
        Object obj = videoEngine;
        if (obj == null) {
            return;
        }
        try {
            obj.getClass().getMethod(str, new Class[0]).invoke(obj, new Object[0]);
        } catch (Throwable th) {
            log("video control " + str + " failed", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void publishSession() {
        if (enabled.get() && videoEngine != null) {
            if (playbackPlaying) {
                publishPlaying();
            } else {
                publishPaused();
            }
            postPlaybackNotification();
            return;
        }
        if (mediaSession != null) {
            mediaSession.setActive(false);
        }
        cancelPlaybackNotification();
    }

    private static void publishPlaying() {
        MediaSession mediaSession2 = mediaSession;
        if (mediaSession2 == null) {
            return;
        }
        mediaSession2.setActive(true);
        mediaSession2.setPlaybackState(new PlaybackState.Builder().setActions(518L).setState(3, -1L, 1.0f).build());
    }

    private static void publishPaused() {
        MediaSession mediaSession2 = mediaSession;
        if (mediaSession2 == null) {
            return;
        }
        mediaSession2.setActive(true);
        mediaSession2.setPlaybackState(new PlaybackState.Builder().setActions(518L).setState(2, -1L, 0.0f).build());
    }

    private static void postPlaybackNotification() {
        Context context = appContext;
        MediaSession mediaSession2 = mediaSession;
        if (context == null || mediaSession2 == null) {
            return;
        }
        if (!context.getSharedPreferences("background_play_host", 0).getBoolean(Config.PLAYBACK_NOTIFICATION_ENABLED, false)) {
            cancelPlaybackNotification();
            return;
        }
        try {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
            if (notificationManager == null) {
                return;
            }
            NotificationChannel notificationChannel = new NotificationChannel(NOTIFICATION_CHANNEL, "红果视频播放", 2);
            notificationChannel.setDescription("红果视频后台播放控制");
            notificationChannel.setShowBadge(false);
            notificationManager.createNotificationChannel(notificationChannel);
            boolean z = playbackPlaying;
            String str = z ? ACTION_NOTIFICATION_PAUSE : ACTION_NOTIFICATION_PLAY;
            String str2 = z ? "暂停" : "播放";
            int i = android.R.drawable.ic_media_play;
            int i2 = z ? android.R.drawable.ic_media_pause : 17301540;
            PendingIntent broadcast = PendingIntent.getBroadcast(context, z ? 1 : 2, new Intent(str).setPackage(context.getPackageName()), 201326592);
            Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            PendingIntent activity = launchIntentForPackage == null ? null : PendingIntent.getActivity(context, 0, launchIntentForPackage.addFlags(67108864), 201326592);
            Notification.Builder builder = new Notification.Builder(context, NOTIFICATION_CHANNEL);
            int i3 = context.getApplicationInfo().icon;
            if (i3 != 0) {
                i = i3;
            }
            builder.setSmallIcon(i).setContentTitle("红果短剧").setContentText("视频音频播放").setCategory("transport").setVisibility(1).setOnlyAlertOnce(true).setOngoing(true).setContentIntent(activity).addAction(new Notification.Action.Builder(i2, str2, broadcast).build()).setStyle(new Notification.MediaStyle().setMediaSession(mediaSession2.getSessionToken()).setShowActionsInCompactView(0));
            notificationManager.notify(NOTIFICATION_ID, builder.build());
            log("media notification published playing=" + z);
        } catch (Throwable th) {
            log("media notification failed", th);
        }
    }

    private static void cancelPlaybackNotification() {
        Context context = appContext;
        if (context == null) {
            return;
        }
        try {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
            if (notificationManager != null) {
                notificationManager.cancel(NOTIFICATION_ID);
            }
        } catch (Throwable th) {
            log("cancel media notification failed", th);
        }
    }

    static boolean isBackgroundPlaybackEnabled() {
        return enabled.get();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pauseForDisabledBackground() {
        explicitPlaybackCommand.set(true);
        try {
            invokeEngine("pause");
        } finally {
            explicitPlaybackCommand.set(false);
        }
    }

    static void setBackgroundPlaybackEnabled(Context context, boolean z) {
        enabled.set(z);
        if (context == null) {
            log("video settings toggle changed before app context was ready");
            return;
        }
        context.getSharedPreferences("background_play_host", 0).edit().putBoolean("enabled", z).apply();
        if (!z && inBackground.get()) {
            pauseForDisabledBackground();
        }
        Intent intent = new Intent(ToggleReceiver.ACTION_SET).setPackage(BuildConfig.APPLICATION_ID);
        intent.putExtra("enabled", z);
        context.sendBroadcast(intent);
        publishSession();
        log("video settings toggle enabled=" + z);
    }

    static void log(String str) {
        log(str, null);
    }

    static void log(String str, Throwable th) {
        HookEntry hookEntry = instance;
        if (hookEntry == null) {
            return;
        }
        if (th == null) {
            hookEntry.log(4, TAG, str);
        } else {
            hookEntry.log(6, TAG, str, th);
        }
    }
}
