package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenCollectParity {
    private static final ThreadLocal<BindingScope> BINDING = new ThreadLocal<>();
    private static final AtomicBoolean reportedRestoration = new AtomicBoolean();
    private static final AtomicBoolean reportedContextFailure = new AtomicBoolean();

    private ListenCollectParity() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.impl.rightview.collect.ShortSeriesRightCollectDelegate", false, classLoader);
        Class<?> cls2 = Class.forName("com.dragon.read.video.k", false, classLoader);
        final Class<?> cls3 = Class.forName("com.dragon.read.component.shortvideo.impl.v2.ShortSeriesSingleFragment", false, classLoader);
        Method declaredMethod = cls.getDeclaredMethod("d", cls2, Boolean.TYPE, Long.class);
        final Method declaredMethod2 = cls.getDeclaredMethod("b", new Class[0]);
        final Method method = declaredMethod2.getReturnType().getMethod("i", new Class[0]);
        Method declaredMethod3 = cls3.getDeclaredMethod("L7", new Class[0]);
        if (declaredMethod.getReturnType() != Void.TYPE || declaredMethod3.getReturnType() != Boolean.TYPE) {
            throw new NoSuchMethodException("Unexpected native collection/listen method signature");
        }
        declaredMethod.setAccessible(true);
        declaredMethod2.setAccessible(true);
        method.setAccessible(true);
        declaredMethod3.setAccessible(true);
        hookEntry.hook(declaredMethod3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenCollectParity$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenCollectParity.lambda$install$0(chain);
            }
        });
        hookEntry.deoptimize(declaredMethod);
        hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenCollectParity$$ExternalSyntheticLambda1
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenCollectParity.lambda$install$1(declaredMethod2, method, cls3, chain);
            }
        });
        HookEntry.log("hooked native listen collection visual gate");
    }

    static /* synthetic */ Object lambda$install$0(XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        BindingScope bindingScope = BINDING.get();
        if (bindingScope == null || bindingScope.fragment != chain.getThisObject() || bindingScope.firstQueryHandled) {
            return objProceed;
        }
        bindingScope.firstQueryHandled = true;
        if (!Boolean.TRUE.equals(objProceed)) {
            return objProceed;
        }
        if (reportedRestoration.compareAndSet(false, true)) {
            HookEntry.log("native listen collection visual gate restored; host collection callbacks retained");
        }
        return false;
    }

    static /* synthetic */ Object lambda$install$1(Method method, Method method2, Class cls, XposedInterface.Chain chain) throws Throwable {
        try {
            Object objInvoke = method.invoke(chain.getThisObject(), new Object[0]);
            Object objInvoke2 = objInvoke == null ? null : method2.invoke(objInvoke, new Object[0]);
            if (!cls.isInstance(objInvoke2)) {
                return chain.proceed();
            }
            ThreadLocal<BindingScope> threadLocal = BINDING;
            BindingScope bindingScope = threadLocal.get();
            threadLocal.set(new BindingScope(objInvoke2));
            try {
                Object objProceed = chain.proceed();
                if (bindingScope == null) {
                }
                return objProceed;
            } finally {
                if (bindingScope == null) {
                    BINDING.remove();
                } else {
                    BINDING.set(bindingScope);
                }
            }
        } catch (Throwable th) {
            if (reportedContextFailure.compareAndSet(false, true)) {
                HookEntry.log("native listen collection context unavailable; preserving original binding", th);
            }
            return chain.proceed();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class BindingScope {
        boolean firstQueryHandled;
        final Object fragment;

        BindingScope(Object obj) {
            this.fragment = obj;
        }
    }
}
