package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenSmallWindowLifecycle {
    private static final String FRAGMENT = "com.dragon.read.component.shortvideo.impl.v2.ShortSeriesSingleFragment";
    private static final AtomicBoolean REPORTED_BRIDGE = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_RESTORE_FAILURE = new AtomicBoolean();

    private ListenSmallWindowLifecycle() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        final Access access = new Access(classLoader);
        hookEntry.deoptimize(access.callback);
        hookEntry.hook(access.callback).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenSmallWindowLifecycle$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenSmallWindowLifecycle.lambda$install$0(access, chain);
            }
        });
        HookEntry.log("listen native floating-window lifecycle hook installed");
    }

    /* JADX WARN: Code duplicated, block: B:26:0x005d  */
    /* JADX WARN: Code duplicated, block: B:27:0x0062 A[PHI: r2 r4
  0x0062: PHI (r2v6 java.lang.Object) = 
  (r2v2 java.lang.Object)
  (r2v2 java.lang.Object)
  (r2v7 java.lang.Object)
  (r2v7 java.lang.Object)
  (r2v7 java.lang.Object)
 binds: [B:25:0x005b, B:26:0x005d, B:8:0x0027, B:10:0x0031, B:12:0x0041] A[DONT_GENERATE, DONT_INLINE]
  0x0062: PHI (r4v3 boolean) = (r4v1 boolean), (r4v1 boolean), (r4v9 boolean), (r4v9 boolean), (r4v9 boolean) binds: [B:25:0x005b, B:26:0x005d, B:8:0x0027, B:10:0x0031, B:12:0x0041] A[DONT_GENERATE, DONT_INLINE]] */
    static /* synthetic */ Object lambda$install$0(Access access, XposedInterface.Chain chain) throws Throwable {
        boolean z = false;
        boolean z2 = false;
        Object obj = null;
        try {
            obj = access.listenerFragment.get(chain.getThisObject());
            if (obj == null || !Boolean.TRUE.equals(access.listening.invoke(obj, new Object[0]))) {
                z = false;
                z2 = false;
            } else {
                z = access.pausedByFm.getBoolean(obj);
                if (z) {
                    z2 = false;
                } else {
                    try {
                        Object objInvoke = access.adapter.invoke(obj, new Object[0]);
                        if (objInvoke == null || !Boolean.TRUE.equals(access.playing.invoke(objInvoke, new Object[0]))) {
                            z2 = false;
                        } else {
                            access.pausedByFm.setBoolean(obj, true);
                            z2 = true;
                        }
                    } catch (ReflectiveOperationException e) {
                        if (REPORTED_FAILURE.compareAndSet(false, true)) {
                            HookEntry.log("listen native floating-window lifecycle preparation failed", e);
                        }
                    } catch (RuntimeException e2) {
                        if (REPORTED_FAILURE.compareAndSet(false, true)) {
                            HookEntry.log("listen native floating-window lifecycle preparation failed", e2);
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e3) {
            z = false;
        }
        if (!z2) {
            return chain.proceed();
        }
        try {
            if (REPORTED_BRIDGE.compareAndSet(false, true)) {
                HookEntry.log("listen native floating-window lifecycle bridge J=true");
            }
            return chain.proceed();
        } finally {
            try {
                access.pausedByFm.setBoolean(obj, z);
            } catch (ReflectiveOperationException | RuntimeException e4) {
                if (REPORTED_RESTORE_FAILURE.compareAndSet(false, true)) {
                    HookEntry.log("listen native floating-window lifecycle restore failed", e4);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Access {
        final Method adapter;
        final Method callback;
        final Field listenerFragment;
        final Method listening;
        final Field pausedByFm;
        final Method playing;

        Access(ClassLoader classLoader) throws ReflectiveOperationException {
            Class<?> cls = Class.forName(ListenSmallWindowLifecycle.FRAGMENT, false, classLoader);
            Class<?> cls2 = Class.forName("com.dragon.read.component.shortvideo.impl.v2.ShortSeriesSingleFragment$e", false, classLoader);
            Class<?> cls3 = Class.forName("com.dragon.read.component.shortvideo.impl.v2.view.adapter.a", false, classLoader);
            Method method = method(cls2, "onEnterBackground", WeakReference.class);
            this.callback = method;
            Field field = field(cls2, "a");
            this.listenerFragment = field;
            Method method2 = method(cls, "L7", new Class[0]);
            this.listening = method2;
            Field field2 = field(cls, "J");
            this.pausedByFm = field2;
            Method method3 = method(cls, "mi", new Class[0]);
            this.adapter = method3;
            Method method4 = method(cls3, "b4", new Class[0]);
            this.playing = method4;
            if (method.getReturnType() != Void.TYPE || field.getType() != cls || method2.getReturnType() != Boolean.TYPE || field2.getType() != Boolean.TYPE || !cls3.isAssignableFrom(method3.getReturnType()) || method4.getReturnType() != Boolean.TYPE) {
                throw new NoSuchMethodException("Unexpected native floating-window lifecycle contract");
            }
        }

        private static Method method(Class<?> cls, String str, Class<?>... clsArr) throws NoSuchMethodException {
            Method declaredMethod = cls.getDeclaredMethod(str, clsArr);
            declaredMethod.setAccessible(true);
            return declaredMethod;
        }

        private static Field field(Class<?> cls, String str) throws NoSuchFieldException {
            Field declaredField = cls.getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField;
        }
    }
}
