package io.github.hongguo.backgroundplay;

import android.media.AudioTrack;
import android.os.Binder;
import android.os.Handler;
import android.os.Looper;
import io.github.libxposed.api.XposedInterface;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;

/* JADX INFO: loaded from: classes.dex */
final class SmallWindowDiagnostics {
    private static final AtomicInteger VOLUME_EVENTS = new AtomicInteger();
    private static final AtomicInteger PLAY_EVENTS = new AtomicInteger();
    private static final AtomicInteger AUDIO_TRACK_EVENTS = new AtomicInteger();
    private static final AtomicInteger PLAYER_VOLUME_EVENTS = new AtomicInteger();
    private static final AtomicInteger MULTIPLIER_EVENTS = new AtomicInteger();

    static /* synthetic */ int lambda$installAudioTrackVolumes$4(int i) {
        return i < 32 ? i + 1 : i;
    }

    static /* synthetic */ int lambda$installPlaybackSnapshots$10(int i) {
        return i < 8 ? i + 1 : i;
    }

    static /* synthetic */ int lambda$installPlayerMultiplierObservation$6(int i) {
        return i < 48 ? i + 1 : i;
    }

    static /* synthetic */ int lambda$installPlayerVolumeObservation$8(int i) {
        return i < 48 ? i + 1 : i;
    }

    private SmallWindowDiagnostics() {
    }

    static void traceVolume(String str) {
        if (VOLUME_EVENTS.incrementAndGet() > 96) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (StackTraceElement stackTraceElement : Thread.currentThread().getStackTrace()) {
            String className = stackTraceElement.getClassName();
            if (className.startsWith("com.dragon.") || className.startsWith("com.ss.") || className.startsWith("io.github.hongguo.") || className.matches("[a-z]+[0-9]+\\..*")) {
                int i2 = i + 1;
                if (i >= 14) {
                    break;
                }
                sb.append(" <- ").append(stackTraceElement);
                i = i2;
            }
        }
        HookEntry.log("VOLTRACE " + str + ((Object) sb));
    }

    /* JADX WARN: Type inference failed for: r6v4 */
    /* JADX WARN: Type inference failed for: r6v7 */
    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        installAudioTrackVolumes(hookEntry);
        int i = 0;
        final Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.impl.v2.ShortSeriesSingleFragment", false, classLoader);
        Class<?> cls2 = Class.forName("a95.v1", false, classLoader);
        Class<?> cls3 = Class.forName(cls.getName() + "$e", false, classLoader);
        int i2 = 3;
        int i3 = 2;
        Class<?>[] clsArr = {cls2, cls3, cls};
        int i4 = 0;
        while (i4 < i2) {
            Class<?> cls4 = clsArr[i4];
            Method[] declaredMethods = cls4.getDeclaredMethods();
            int length = declaredMethods.length;
            for (int i5 = i; i5 < length; i5++) {
                final Method method = declaredMethods[i5];
                String name = method.getName();
                if ((cls4 == cls2 && (name.equals("a") || name.equals("b")) && method.getParameterTypes().length == 0) | (cls4 == cls3 && (name.equals("onEnterBackground") || name.equals("onEnterForeground"))) | (cls4 == cls && (name.equals("onStop") || name.equals("onPause")) && method.getParameterTypes().length == 0)) {
                    method.setAccessible(true);
                    hookEntry.deoptimize(method);
                    hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda5
                        public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                            return SmallWindowDiagnostics.lambda$install$0(cls, method, chain);
                        }
                    });
                }
            }
            i4++;
            i = 0;
            i2 = 3;
            i3 = 2;
        }
        int i6 = i3;
        String[] strArr = new String[i6];
        boolean z = false;
        strArr[0] = "com.dragon.read.component.shortvideo.impl.v2.view.adapter.a";
        strArr[1] = "com.dragon.read.component.shortvideo.impl.v2.view.adapter.f";
        int i7 = 0;
        while (i7 < i6) {
            final Class<?> cls5 = Class.forName(strArr[i7], z, classLoader);
            for (final Method method2 : cls5.getDeclaredMethods()) {
                if (method2.getName().equals("a3") || method2.getName().equals("f5")) {
                    method2.setAccessible(true);
                    hookEntry.deoptimize(method2);
                    hookEntry.hook(method2).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda6
                        public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                            return SmallWindowDiagnostics.lambda$install$1(cls5, method2, chain);
                        }
                    });
                }
            }
            i7++;
            i6 = 2;
            z = false;
        }
        String[][] strArr2 = new String[i6][];
        String[] strArr3 = new String[i6];
        int i8 = 0;
        strArr3[0] = "tz4.j";
        strArr3[1] = "f";
        strArr2[0] = strArr3;
        String[] strArr4 = new String[i6];
        strArr4[0] = "xb5.b";
        strArr4[1] = "B4";
        strArr2[1] = strArr4;
        int i9 = 0;
        while (i9 < i6) {
            String[] strArr5 = strArr2[i9];
            final Method declaredMethod = Class.forName(strArr5[0], false, classLoader).getDeclaredMethod(strArr5[1], new Class[0]);
            declaredMethod.setAccessible(true);
            hookEntry.deoptimize(declaredMethod);
            hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda7
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return SmallWindowDiagnostics.lambda$install$2(declaredMethod, chain);
                }
            });
            i9++;
            i8 = 0;
        }
        Class<?> cls6 = Class.forName("com.ss.ttvideoengine.TTVideoEngine", false, classLoader);
        Method declaredMethod2 = cls6.getDeclaredMethod("setIsMute", Boolean.TYPE);
        declaredMethod2.setAccessible(true);
        hookEntry.deoptimize(declaredMethod2);
        hookEntry.hook(declaredMethod2).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda8
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return SmallWindowDiagnostics.lambda$install$3(chain);
            }
        });
        installPlaybackSnapshots(hookEntry, cls6);
        HookEntry.log("SWDIAG observation hooks installed");
    }

    static /* synthetic */ Object lambda$install$0(Class cls, Method method, XposedInterface.Chain chain) throws Throwable {
        Object objOwner = owner(chain.getThisObject(), cls);
        trace(method.getDeclaringClass().getSimpleName() + "." + method.getName() + " before", objOwner);
        try {
            return chain.proceed();
        } finally {
            trace(method.getDeclaringClass().getSimpleName() + "." + method.getName() + " after", objOwner);
        }
    }

    static /* synthetic */ Object lambda$install$1(Class cls, Method method, XposedInterface.Chain chain) throws Throwable {
        String name;
        HookEntry.log("SWDIAG " + cls.getSimpleName() + "." + method.getName() + " args=" + chain.getArgs());
        Object objProceed = chain.proceed();
        try {
            Method method2 = cls.getMethod("W0", new Class[0]);
            method2.setAccessible(true);
            Object objInvoke = method2.invoke(chain.getThisObject(), new Object[0]);
            name = objInvoke == null ? "null" : objInvoke.getClass().getName();
        } catch (Throwable unused) {
            name = "unknown";
        }
        HookEntry.log("SWDIAG " + cls.getSimpleName() + "." + method.getName() + " result=" + objProceed + " holder=" + name);
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$2(Method method, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        HookEntry.log("SWDIAG " + method.getDeclaringClass().getName() + "." + method.getName() + "=" + objProceed);
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$3(XposedInterface.Chain chain) throws Throwable {
        Object thisObject = chain.getThisObject();
        traceVolume("nativeMute engine=" + thisObject.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(thisObject)) + " args=" + chain.getArgs());
        return chain.proceed();
    }

    private static void installAudioTrackVolumes(HookEntry hookEntry) {
        installPlayerVolumeObservation(hookEntry);
        installPlayerMultiplierObservation(hookEntry);
        String[] strArr = {"setVolume", "setStereoVolume"};
        for (int i = 0; i < 2; i++) {
            final String str = strArr[i];
            try {
                Method declaredMethod = AudioTrack.class.getDeclaredMethod(str, str.equals("setVolume") ? new Class[]{Float.TYPE} : new Class[]{Float.TYPE, Float.TYPE});
                declaredMethod.setAccessible(true);
                hookEntry.deoptimize(declaredMethod);
                hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda0
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return SmallWindowDiagnostics.lambda$installAudioTrackVolumes$5(str, chain);
                    }
                });
            } catch (Throwable th) {
                audioTraceFailure("install " + str, th);
            }
        }
    }

    static /* synthetic */ Object lambda$installAudioTrackVolumes$5(String str, XposedInterface.Chain chain) throws Throwable {
        boolean z = false;
        try {
            int andUpdate = AUDIO_TRACK_EVENTS.getAndUpdate(new IntUnaryOperator() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda3
                @Override // java.util.function.IntUnaryOperator
                public final int applyAsInt(int i) {
                    return SmallWindowDiagnostics.lambda$installAudioTrackVolumes$4(i);
                }
            });
            z = andUpdate < 32;
            if (andUpdate < 32) {
                traceAudioTrack(andUpdate + 1, str, chain.getThisObject(), chain.getArgs());
            }
        } catch (Throwable th) {
            audioTraceFailure("observe " + str, th);
        }
        Object objProceed = chain.proceed();
        if (z) {
            tracePlayerFields("after " + str + " result=" + objProceed, chain.getThisObject());
        }
        return objProceed;
    }

    private static void installPlayerMultiplierObservation(HookEntry hookEntry) {
        try {
            Method declaredMethod = Class.forName("android.media.PlayerBase").getDeclaredMethod("setVolumeMultiplier", Float.TYPE);
            declaredMethod.setAccessible(true);
            hookEntry.deoptimize(declaredMethod);
            hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda10
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return SmallWindowDiagnostics.lambda$installPlayerMultiplierObservation$7(chain);
                }
            });
            HookEntry.log("MULTIPLIER observation installed");
        } catch (Throwable th) {
            audioTraceFailure("install multiplier", th);
        }
    }

    static /* synthetic */ Object lambda$installPlayerMultiplierObservation$7(XposedInterface.Chain chain) throws Throwable {
        int andUpdate = MULTIPLIER_EVENTS.getAndUpdate(new IntUnaryOperator() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda4
            @Override // java.util.function.IntUnaryOperator
            public final int applyAsInt(int i) {
                return SmallWindowDiagnostics.lambda$installPlayerMultiplierObservation$6(i);
            }
        });
        if (andUpdate < 48) {
            try {
                HookEntry.log("MULTIPLIER event=" + (andUpdate + 1) + " callerUid=" + Binder.getCallingUid() + " callerPid=" + Binder.getCallingPid() + " track=" + identity(chain.getThisObject()) + " args=" + chain.getArgs() + " stack=" + Arrays.toString(Thread.currentThread().getStackTrace()));
                tracePlayerFields("multiplier before", chain.getThisObject());
            } catch (Throwable th) {
                audioTraceFailure("multiplier", th);
            }
        }
        return chain.proceed();
    }

    private static void installPlayerVolumeObservation(HookEntry hookEntry) {
        try {
            Method declaredMethod = AudioTrack.class.getDeclaredMethod("playerSetVolume", Boolean.TYPE, Float.TYPE, Float.TYPE);
            declaredMethod.setAccessible(true);
            hookEntry.deoptimize(declaredMethod);
            hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda2
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return SmallWindowDiagnostics.lambda$installPlayerVolumeObservation$9(chain);
                }
            });
            HookEntry.log("PLAYERGAIN observation installed");
        } catch (Throwable th) {
            audioTraceFailure("install playerSetVolume", th);
        }
    }

    static /* synthetic */ Object lambda$installPlayerVolumeObservation$9(XposedInterface.Chain chain) throws Throwable {
        int andUpdate = PLAYER_VOLUME_EVENTS.getAndUpdate(new IntUnaryOperator() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda9
            @Override // java.util.function.IntUnaryOperator
            public final int applyAsInt(int i) {
                return SmallWindowDiagnostics.lambda$installPlayerVolumeObservation$8(i);
            }
        });
        if (andUpdate < 48) {
            try {
                HookEntry.log("PLAYERGAIN event=" + (andUpdate + 1) + " track=" + identity(chain.getThisObject()) + " args=" + chain.getArgs());
                tracePlayerFields("playerSetVolume before", chain.getThisObject());
            } catch (Throwable th) {
                audioTraceFailure("player gain", th);
            }
        }
        return chain.proceed();
    }

    private static void tracePlayerFields(String str, Object obj) {
        try {
            StringBuilder sbAppend = new StringBuilder("PLAYERSTATE ").append(str).append(" track=").append(identity(obj));
            for (Class<?> superclass = obj.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                for (Field field : superclass.getDeclaredFields()) {
                    if (!Modifier.isStatic(field.getModifiers()) && field.getType().isPrimitive()) {
                        String name = field.getName();
                        String lowerCase = name.toLowerCase(Locale.ROOT);
                        if (lowerCase.contains("vol") || lowerCase.contains("mute") || lowerCase.contains("pan") || lowerCase.contains("appop") || name.equals("mSessionId") || name.equals("mPlayerIId") || name.equals("mState") || name.equals("mPlayState")) {
                            try {
                                field.setAccessible(true);
                                sbAppend.append(' ').append(superclass.getSimpleName()).append('.').append(name).append('=').append(field.get(obj));
                            } catch (Throwable unused) {
                                sbAppend.append(' ').append(name).append("=unavailable");
                            }
                        }
                    }
                }
            }
            HookEntry.log(sbAppend.toString());
        } catch (Throwable th) {
            audioTraceFailure("player fields", th);
        }
    }

    private static void traceAudioTrack(int i, String str, Object obj, Object obj2) {
        StringBuilder sb = new StringBuilder();
        int i2 = 0;
        for (StackTraceElement stackTraceElement : Thread.currentThread().getStackTrace()) {
            String className = stackTraceElement.getClassName();
            if (className.startsWith("android.media.") || className.startsWith("com.dragon.") || className.startsWith("com.bytedance.") || className.startsWith("com.ss.") || className.startsWith("io.github.hongguo.") || className.matches("[a-z]+[0-9]+\\..*")) {
                int i3 = i2 + 1;
                if (i2 >= 14) {
                    break;
                }
                sb.append(" <- ").append(stackTraceElement);
                i2 = i3;
            }
        }
        HookEntry.log("AUDIOTRACE event=" + i + " method=" + str + " track=" + identity(obj) + " args=" + obj2 + ((Object) sb));
    }

    private static void audioTraceFailure(String str, Throwable th) {
        try {
            HookEntry.log("AUDIOTRACE failed " + str, th);
        } catch (Throwable unused) {
        }
    }

    private static void installPlaybackSnapshots(HookEntry hookEntry, Class<?> cls) {
        try {
            final Field field = field(cls, "mVideoEngine");
            Method declaredMethod = cls.getDeclaredMethod("play", new Class[0]);
            declaredMethod.setAccessible(true);
            final Handler handler = new Handler(Looper.getMainLooper());
            hookEntry.deoptimize(declaredMethod);
            hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda11
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return SmallWindowDiagnostics.lambda$installPlaybackSnapshots$12(handler, field, chain);
                }
            });
        } catch (Throwable th) {
            snapshotFailure("install", th);
        }
    }

    static /* synthetic */ Object lambda$installPlaybackSnapshots$12(Handler handler, final Field field, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        try {
            int andUpdate = PLAY_EVENTS.getAndUpdate(new IntUnaryOperator() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda12
                @Override // java.util.function.IntUnaryOperator
                public final int applyAsInt(int i) {
                    return SmallWindowDiagnostics.lambda$installPlaybackSnapshots$10(i);
                }
            });
            if (andUpdate < 8) {
                final int i = andUpdate + 1;
                final WeakReference weakReference = new WeakReference(chain.getThisObject());
                long[] jArr = {500, 1500};
                for (int i2 = 0; i2 < 2; i2++) {
                    final long j = jArr[i2];
                    handler.postDelayed(new Runnable() { // from class: io.github.hongguo.backgroundplay.SmallWindowDiagnostics$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            SmallWindowDiagnostics.snapshotPlayback(weakReference, field, i, j);
                        }
                    }, j);
                }
            }
        } catch (Throwable th) {
            snapshotFailure("schedule", th);
        }
        return objProceed;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void snapshotPlayback(WeakReference<Object> weakReference, Field field, int i, long j) {
        try {
            Object obj = weakReference.get();
            if (obj == null) {
                HookEntry.log("VOLSNAP play=" + i + " delayMs=" + j + " engine=collected");
                return;
            }
            Object obj2 = field.get(obj);
            StringBuilder sbAppend = new StringBuilder("VOLSNAP play=").append(i).append(" delayMs=").append(j).append(" engine=").append(identity(obj)).append(" underlying=").append(identity(obj2));
            if (obj2 != null) {
                String[] strArr = {"mIsMute", "mLeftVolume", "mRightVolume"};
                for (int i2 = 0; i2 < 3; i2++) {
                    String str = strArr[i2];
                    sbAppend.append(' ').append(str).append('=').append(field(obj2.getClass(), str).get(obj2));
                }
            }
            HookEntry.log(sbAppend.toString());
        } catch (Throwable th) {
            snapshotFailure("play=" + i + " delayMs=" + j, th);
        }
    }

    private static Field field(Class<?> cls, String str) throws NoSuchFieldException {
        for (Class<?> superclass = cls; superclass != null; superclass = superclass.getSuperclass()) {
            try {
                Field declaredField = superclass.getDeclaredField(str);
                declaredField.setAccessible(true);
                return declaredField;
            } catch (NoSuchFieldException unused) {
            }
        }
        throw new NoSuchFieldException(cls.getName() + "." + str);
    }

    private static String identity(Object obj) {
        if (obj == null) {
            return "null";
        }
        return obj.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(obj));
    }

    private static void snapshotFailure(String str, Throwable th) {
        try {
            HookEntry.log("VOLSNAP failed " + str, th);
        } catch (Throwable unused) {
        }
    }

    private static Object owner(Object obj, Class<?> cls) {
        if (cls.isInstance(obj)) {
            return obj;
        }
        if (obj == null) {
            return null;
        }
        try {
            for (Field field : obj.getClass().getDeclaredFields()) {
                if (cls.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    return field.get(obj);
                }
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    private static void trace(String str, Object obj) {
        try {
            if (obj == null) {
                HookEntry.log("SWDIAG " + str + " owner=null");
                return;
            }
            StringBuilder sbAppend = new StringBuilder("SWDIAG ").append(str);
            String[] strArr = {"J", "K", "r3", "s3"};
            for (int i = 0; i < 4; i++) {
                String str2 = strArr[i];
                Field declaredField = obj.getClass().getDeclaredField(str2);
                declaredField.setAccessible(true);
                sbAppend.append(' ').append(str2).append('=').append(declaredField.get(obj));
            }
            sbAppend.append(" listen=").append(obj.getClass().getMethod("L7", new Class[0]).invoke(obj, new Object[0]));
            HookEntry.log(sbAppend.toString());
        } catch (Throwable th) {
            HookEntry.log("SWDIAG observation failed " + str, th);
        }
    }
}
