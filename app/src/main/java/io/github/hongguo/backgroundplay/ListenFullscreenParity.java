package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenFullscreenParity {
    private static final ThreadLocal<GateScope> HOLDER_VISIBILITY = new ThreadLocal<>();
    private static final ThreadLocal<GateScope> ADAPTER_BINDING = new ThreadLocal<>();
    private static final AtomicBoolean REPORTED_HOLDER_GATE = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_ADAPTER_GATE = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_CONTEXT_FAILURE = new AtomicBoolean();

    private ListenFullscreenParity() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        final Class<?> cls = Class.forName("r95.b0", false, classLoader);
        Class<?> cls2 = Class.forName("r95.a", false, classLoader);
        Class<?> cls3 = Class.forName("com.dragon.read.component.shortvideo.impl.v2.view.adapter.a", false, classLoader);
        Class<?> cls4 = Class.forName("com.dragon.read.component.shortvideo.data.saas.video.SaasVideoData", false, classLoader);
        final Class<?> cls5 = Class.forName("com.dragon.read.component.shortvideo.impl.v2.ShortSeriesSingleFragment", false, classLoader);
        Method declaredMethod = cls.getDeclaredMethod("P4", Boolean.TYPE);
        Method declaredMethod2 = cls.getDeclaredMethod("Y3", new Class[0]);
        Method declaredMethod3 = cls3.getDeclaredMethod("Y3", cls, cls4);
        final Field declaredField = cls2.getDeclaredField("f");
        final Method method = declaredField.getType().getMethod("i", new Class[0]);
        Method declaredMethod4 = cls5.getDeclaredMethod("L7", new Class[0]);
        if (declaredMethod.getReturnType() != Void.TYPE || declaredMethod3.getReturnType() != Void.TYPE || declaredMethod2.getReturnType() != Boolean.TYPE || declaredMethod4.getReturnType() != Boolean.TYPE) {
            throw new NoSuchMethodException("Unexpected native landscape button contract");
        }
        declaredMethod.setAccessible(true);
        declaredMethod2.setAccessible(true);
        declaredMethod3.setAccessible(true);
        declaredField.setAccessible(true);
        method.setAccessible(true);
        declaredMethod4.setAccessible(true);
        hookEntry.hook(declaredMethod2).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenFullscreenParity$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenFullscreenParity.lambda$install$0(chain);
            }
        });
        hookEntry.deoptimize(declaredMethod);
        hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenFullscreenParity$$ExternalSyntheticLambda1
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenFullscreenParity.lambda$install$1(chain);
            }
        });
        hookEntry.hook(declaredMethod4).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenFullscreenParity$$ExternalSyntheticLambda2
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenFullscreenParity.lambda$install$2(chain);
            }
        });
        hookEntry.deoptimize(declaredMethod3);
        hookEntry.hook(declaredMethod3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenFullscreenParity$$ExternalSyntheticLambda3
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenFullscreenParity.lambda$install$3(cls, declaredField, method, cls5, chain);
            }
        });
        HookEntry.log("listen parity native fullscreen button hooks installed");
    }

    static /* synthetic */ Object lambda$install$0(XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        if (!consumeFirstQuery(HOLDER_VISIBILITY.get(), chain.getThisObject(), objProceed)) {
            return objProceed;
        }
        if (REPORTED_HOLDER_GATE.compareAndSet(false, true)) {
            HookEntry.log("listen parity native fullscreen visibility restored");
        }
        return false;
    }

    static /* synthetic */ Object lambda$install$1(XposedInterface.Chain chain) throws Throwable {
        ThreadLocal<GateScope> threadLocal = HOLDER_VISIBILITY;
        GateScope gateScope = threadLocal.get();
        threadLocal.set(new GateScope(chain.getThisObject()));
        try {
            return chain.proceed();
        } finally {
            restore(HOLDER_VISIBILITY, gateScope);
        }
    }

    static /* synthetic */ Object lambda$install$2(XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        if (!consumeFirstQuery(ADAPTER_BINDING.get(), chain.getThisObject(), objProceed)) {
            return objProceed;
        }
        if (REPORTED_ADAPTER_GATE.compareAndSet(false, true)) {
            HookEntry.log("listen parity native fullscreen button binding restored");
        }
        return false;
    }

    static /* synthetic */ Object lambda$install$3(Class cls, Field field, Method method, Class cls2, XposedInterface.Chain chain) throws Throwable {
        List args = chain.getArgs();
        if (args.isEmpty() || !cls.isInstance(args.get(0))) {
            return chain.proceed();
        }
        try {
            Object obj = field.get(args.get(0));
            Object objInvoke = obj == null ? null : method.invoke(obj, new Object[0]);
            if (!cls2.isInstance(objInvoke)) {
                return chain.proceed();
            }
            ThreadLocal<GateScope> threadLocal = ADAPTER_BINDING;
            GateScope gateScope = threadLocal.get();
            threadLocal.set(new GateScope(objInvoke));
            try {
                return chain.proceed();
            } finally {
                restore(ADAPTER_BINDING, gateScope);
            }
        } catch (Throwable th) {
            if (REPORTED_CONTEXT_FAILURE.compareAndSet(false, true)) {
                HookEntry.log("listen fullscreen context unavailable; preserving native button binding", th);
            }
            return chain.proceed();
        }
    }

    private static boolean consumeFirstQuery(GateScope gateScope, Object obj, Object obj2) {
        if (gateScope == null || gateScope.target != obj || gateScope.consumed) {
            return false;
        }
        gateScope.consumed = true;
        return Boolean.TRUE.equals(obj2);
    }

    private static void restore(ThreadLocal<GateScope> threadLocal, GateScope gateScope) {
        if (gateScope == null) {
            threadLocal.remove();
        } else {
            threadLocal.set(gateScope);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class GateScope {
        boolean consumed;
        final Object target;

        GateScope(Object obj) {
            this.target = obj;
        }
    }
}
