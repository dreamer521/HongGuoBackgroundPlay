package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.text.Typography;

/* JADX INFO: loaded from: classes.dex */
final class NativeTimerDiagnostics {
    private static final int LIMIT = 20;
    private static final String LISTEN = "com.dragon.read.component.shortvideo.impl.listenmode.";
    private static final String TIMER = "com.dragon.read.component.shortvideo.impl.timer.";
    private static final Object UNAVAILABLE = new Object();
    private static volatile WeakReference<Object> legacy = new WeakReference<>(null);
    private static volatile WeakReference<Object> shared = new WeakReference<>(null);

    private NativeTimerDiagnostics() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) {
        Reader reader = new Reader(classLoader);
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.g", "a", new String[0]);
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.g", "c", new String[0]);
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.g", "d", "wr4.i", "com.dragon.read.kmp.listen.q0");
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.g", "e", "java.lang.ref.WeakReference", "com.dragon.read.kmp.listen.q0");
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.g", "f", "wr4.i");
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.timer.h0", "a", "wr4.i", "com.dragon.read.component.shortvideo.impl.timer.VideoTimerPlaybackHost");
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.timer.h0", "e", "wr4.i", "com.dragon.read.component.shortvideo.impl.timer.VideoTimerPlaybackHost");
        String[] strArr = {"b", "d", "o"};
        for (int i = 0; i < 3; i++) {
            observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.timer.h0", strArr[i], new String[0]);
        }
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.timer.h0", "p", "wr4.i");
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.ListenTimerManager", "g", "kotlin.jvm.functions.Function0");
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.m0", "run", new String[0]);
        String[] strArr2 = {"u0", "f0", "l0"};
        for (int i2 = 0; i2 < 3; i2++) {
            observe(hookEntry, classLoader, reader, LISTEN + strArr2[i2], "invoke", new String[0]);
        }
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.timer.a0", "H0", new String[0]);
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.timer.a0", "onDestroy", new String[0]);
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.q1", "onDestroy", new String[0]);
        observe(hookEntry, classLoader, reader, "com.dragon.read.component.shortvideo.impl.listenmode.q1", "onEnterBackground", "java.lang.ref.WeakReference");
        safeLog("NTDIAG observation installation finished; limit=20 per exact method");
    }

    private static void observe(HookEntry hookEntry, ClassLoader classLoader, final Reader reader, String str, String str2, String... strArr) {
        try {
            Class<?> cls = Class.forName(str, false, classLoader);
            int length = strArr.length;
            Class<?>[] clsArr = new Class[length];
            for (int i = 0; i < length; i++) {
                clsArr[i] = Class.forName(strArr[i], false, classLoader);
            }
            Method declaredMethod = cls.getDeclaredMethod(str2, clsArr);
            declaredMethod.setAccessible(true);
            final String str3 = str + "." + str2;
            final AtomicInteger atomicInteger = new AtomicInteger();
            hookEntry.deoptimize(declaredMethod);
            hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.NativeTimerDiagnostics$$ExternalSyntheticLambda0
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return NativeTimerDiagnostics.lambda$observe$0(atomicInteger, reader, str3, chain);
                }
            });
            safeLog("NTDIAG installed " + str3);
        } catch (Throwable th) {
            safeLog("NTDIAG unavailable " + str + "." + str2 + " error=" + th.getClass().getName());
        }
    }

    static /* synthetic */ Object lambda$observe$0(AtomicInteger atomicInteger, Reader reader, String str, XposedInterface.Chain chain) throws Throwable {
        int iReserve;
        try {
            iReserve = reserve(atomicInteger);
            if (iReserve != 0) {
                try {
                    reader.trace(str, iReserve, "before", chain.getThisObject(), chain.getArgs(), null, false, null);
                } catch (Throwable unused) {
                }
            }
        } catch (Throwable unused2) {
            iReserve = 0;
        }
        int i = iReserve;
        try {
            Object objProceed = chain.proceed();
            if (i != 0) {
                try {
                    reader.trace(str, i, "after", chain.getThisObject(), chain.getArgs(), objProceed, true, null);
                } catch (Throwable unused3) {
                }
            }
            return objProceed;
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                if (i != 0) {
                    try {
                        reader.trace(str, i, "after", chain.getThisObject(), chain.getArgs(), null, false, th);
                    } catch (Throwable unused4) {
                    }
                }
                throw th2;
            }
        }
    }

    private static int reserve(AtomicInteger atomicInteger) {
        int i;
        int i2;
        do {
            i = atomicInteger.get();
            if (i >= LIMIT) {
                return 0;
            }
            i2 = i + 1;
        } while (!atomicInteger.compareAndSet(i, i2));
        return i2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Reader {
        private final Method flowValue;
        private final Method lazyInitialized;
        private final Method lazyValue;
        private final Method stateValue;

        Reader(ClassLoader classLoader) {
            this.stateValue = NativeTimerDiagnostics.optionalMethod(classLoader, "androidx.compose.runtime.State", "getValue");
            this.flowValue = NativeTimerDiagnostics.optionalMethod(classLoader, "kotlinx.coroutines.flow.StateFlow", "getValue");
            this.lazyInitialized = NativeTimerDiagnostics.optionalMethod(classLoader, "kotlin.Lazy", "isInitialized");
            this.lazyValue = NativeTimerDiagnostics.optionalMethod(classLoader, "kotlin.Lazy", "getValue");
        }

        void trace(String str, int i, String str2, Object obj, List<?> list, Object obj2, boolean z, Throwable th) {
            if (obj != null) {
                if (obj.getClass().getName().equals("com.dragon.read.component.shortvideo.impl.listenmode.g")) {
                    WeakReference unused = NativeTimerDiagnostics.legacy = new WeakReference(obj);
                } else if (obj.getClass().getName().equals("com.dragon.read.component.shortvideo.impl.timer.h0")) {
                    WeakReference unused2 = NativeTimerDiagnostics.shared = new WeakReference(obj);
                }
            }
            StringBuilder sb = new StringBuilder("NTDIAG ");
            sb.append(str).append(" #").append(i).append(' ').append(str2).append(" receiver=").append(NativeTimerDiagnostics.value(obj));
            if (list != null) {
                sb.append(" args=[");
                for (int i2 = 0; i2 < list.size(); i2++) {
                    if (i2 != 0) {
                        sb.append(',');
                    }
                    Object obj3 = list.get(i2);
                    sb.append(NativeTimerDiagnostics.value(obj3));
                    NativeTimerDiagnostics.appendModel(sb, obj3);
                }
                sb.append(']');
            }
            appendSource(sb, obj);
            appendLegacy(sb, NativeTimerDiagnostics.legacy.get());
            appendShared(sb, NativeTimerDiagnostics.shared.get());
            if ("before".equals(str2)) {
                NativeTimerDiagnostics.appendCallers(sb);
            } else {
                sb.append(" completed=").append(z).append(" result=").append(NativeTimerDiagnostics.value(obj2)).append(" error=").append(th == null ? "none" : th.getClass().getName());
            }
            NativeTimerDiagnostics.safeLog(sb.toString());
        }

        private void appendLegacy(StringBuilder sb, Object obj) {
            if (obj == null) {
                return;
            }
            sb.append(" legacy={id=").append(NativeTimerDiagnostics.value(obj));
            String[] strArr = {"h", "i", "j", "k", "l"};
            for (int i = 0; i < 5; i++) {
                String str = strArr[i];
                NativeTimerDiagnostics.append(sb, str, NativeTimerDiagnostics.read(obj, str));
            }
            String[] strArr2 = {"e", "f", "g"};
            for (int i2 = 0; i2 < 3; i2++) {
                String str2 = strArr2[i2];
                Object objInvokeRead = NativeTimerDiagnostics.invokeRead(this.stateValue, NativeTimerDiagnostics.read(obj, str2));
                NativeTimerDiagnostics.append(sb, str2, objInvokeRead);
                NativeTimerDiagnostics.appendModel(sb, objInvokeRead);
            }
            sb.append('}');
        }

        private void appendShared(StringBuilder sb, Object obj) {
            if (obj == null) {
                return;
            }
            sb.append(" shared={id=").append(NativeTimerDiagnostics.value(obj));
            NativeTimerDiagnostics.append(sb, "h", NativeTimerDiagnostics.read(obj, "h"));
            NativeTimerDiagnostics.append(sb, "i", NativeTimerDiagnostics.read(obj, "i"));
            Object obj2 = NativeTimerDiagnostics.read(obj, "g");
            NativeTimerDiagnostics.append(sb, "g", obj2);
            if (obj2 != null && obj2 != NativeTimerDiagnostics.UNAVAILABLE) {
                String[] strArr = {"a", "b", "d", "f"};
                for (int i = 0; i < 4; i++) {
                    String str = strArr[i];
                    NativeTimerDiagnostics.append(sb, "session." + str, NativeTimerDiagnostics.read(obj2, str));
                }
                Object obj3 = NativeTimerDiagnostics.read(obj2, "c");
                NativeTimerDiagnostics.append(sb, "session.c", obj3);
                if (obj3 != null && obj3 != NativeTimerDiagnostics.UNAVAILABLE) {
                    String[] strArr2 = {"a", "b", "c", "d"};
                    for (int i2 = 0; i2 < 4; i2++) {
                        String str2 = strArr2[i2];
                        NativeTimerDiagnostics.append(sb, "owner." + str2, NativeTimerDiagnostics.read(obj3, str2));
                    }
                }
            }
            Object obj4 = NativeTimerDiagnostics.read(obj, "c");
            Object objInvokeRead = NativeTimerDiagnostics.invokeRead(this.lazyInitialized, obj4);
            NativeTimerDiagnostics.append(sb, "controller.initialized", objInvokeRead);
            if (Boolean.TRUE.equals(objInvokeRead)) {
                Object objInvokeRead2 = NativeTimerDiagnostics.invokeRead(this.flowValue, NativeTimerDiagnostics.read(NativeTimerDiagnostics.invokeRead(this.lazyValue, obj4), "j"));
                NativeTimerDiagnostics.append(sb, "state", objInvokeRead2);
                NativeTimerDiagnostics.appendModel(sb, objInvokeRead2);
            }
            sb.append('}');
        }

        private void appendSource(StringBuilder sb, Object obj) {
            if (obj == null) {
                return;
            }
            String name = obj.getClass().getName();
            if (name.equals("com.dragon.read.component.shortvideo.impl.timer.a0")) {
                NativeTimerDiagnostics.append(sb, "context", NativeTimerDiagnostics.read(obj, "a"));
                NativeTimerDiagnostics.append(sb, "visible", NativeTimerDiagnostics.read(obj, "c"));
                NativeTimerDiagnostics.append(sb, "destroyed", NativeTimerDiagnostics.read(obj, "d"));
            } else if (name.equals("com.dragon.read.component.shortvideo.impl.listenmode.u0")) {
                NativeTimerDiagnostics.append(sb, "reason", NativeTimerDiagnostics.read(obj, "a"));
                NativeTimerDiagnostics.append(sb, "context", NativeTimerDiagnostics.read(obj, "b"));
            } else if (name.equals("com.dragon.read.component.shortvideo.impl.listenmode.q1") || name.equals("com.dragon.read.component.shortvideo.impl.listenmode.f0") || name.equals("com.dragon.read.component.shortvideo.impl.listenmode.l0")) {
                NativeTimerDiagnostics.append(sb, "context", NativeTimerDiagnostics.read(obj, "a"));
            } else if (name.equals("com.dragon.read.component.shortvideo.impl.listenmode.m0")) {
                NativeTimerDiagnostics.append(sb, "callback", NativeTimerDiagnostics.read(obj, "a"));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void appendModel(StringBuilder sb, Object obj) {
        String[] strArr;
        if (obj == null || obj == UNAVAILABLE) {
            return;
        }
        String name = obj.getClass().getName();
        if (name.equals("com.dragon.read.kmp.listen.q0")) {
            strArr = new String[]{"a", "b", "c", "d"};
        } else if (!name.equals("com.dragon.read.kmp.timer.q0")) {
            return;
        } else {
            strArr = new String[]{"a", "e", "h", "i", "j"};
        }
        sb.append("{model");
        for (String str : strArr) {
            append(sb, str, read(obj, str));
        }
        sb.append('}');
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void append(StringBuilder sb, String str, Object obj) {
        sb.append(' ').append(str).append('=').append(value(obj));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String value(Object obj) {
        if (obj == null) {
            return "null";
        }
        if (obj == UNAVAILABLE) {
            return "unavailable";
        }
        if (obj instanceof WeakReference) {
            return "weak(" + value(((WeakReference) obj).get()) + ")";
        }
        if (obj instanceof String) {
            String str = (String) obj;
            return "\"" + str.substring(0, Math.min(96, str.length())).replace('\n', ' ').replace('\r', ' ') + Typography.quote;
        }
        if ((obj instanceof Boolean) || (obj instanceof Byte) || (obj instanceof Short) || (obj instanceof Integer) || (obj instanceof Long) || (obj instanceof Float) || (obj instanceof Double) || (obj instanceof Character)) {
            return String.valueOf(obj);
        }
        return obj instanceof Enum ? ((Enum) obj).name() : obj.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(obj));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Object read(Object obj, String str) {
        if (obj == null || obj == UNAVAILABLE) {
            return UNAVAILABLE;
        }
        try {
            Field declaredField = obj.getClass().getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField.get(obj);
        } catch (Throwable unused) {
            return UNAVAILABLE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Method optionalMethod(ClassLoader classLoader, String str, String str2) {
        try {
            Method method = Class.forName(str, false, classLoader).getMethod(str2, new Class[0]);
            method.setAccessible(true);
            return method;
        } catch (Throwable unused) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Object invokeRead(Method method, Object obj) {
        if (method == null || obj == null || obj == UNAVAILABLE) {
            return UNAVAILABLE;
        }
        try {
            return method.invoke(obj, new Object[0]);
        } catch (Throwable unused) {
            return UNAVAILABLE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void appendCallers(StringBuilder sb) {
        sb.append(" callers=");
        int i = 0;
        for (StackTraceElement stackTraceElement : Thread.currentThread().getStackTrace()) {
            String className = stackTraceElement.getClassName();
            if (!className.equals(NativeTimerDiagnostics.class.getName()) && !className.startsWith(NativeTimerDiagnostics.class.getName() + "$") && !className.equals(Thread.class.getName())) {
                int i2 = i + 1;
                if (i >= 12) {
                    return;
                }
                sb.append(" <- ").append(stackTraceElement);
                i = i2;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void safeLog(String str) {
        try {
            HookEntry.log(str);
        } catch (Throwable unused) {
        }
    }
}
