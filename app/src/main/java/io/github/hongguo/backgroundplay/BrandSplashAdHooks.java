package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class BrandSplashAdHooks {
    private static final String OWNER = "ae3.a";

    private BrandSplashAdHooks() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) {
        if (hookEntry == null || classLoader == null) {
            return;
        }
        HookEntry.log("Brand splash hooks installed=" + installGate(hookEntry, classLoader) + "/1 host=74332; ordinary Brand/hot-start gate only, not every opening-ad route");
    }

    private static int installGate(HookEntry hookEntry, ClassLoader classLoader) {
        try {
            try {
                Class<?> cls = Class.forName(OWNER, false, classLoader);
                Method declaredMethod = cls.getDeclaredMethod("checkAdAvailable", String.class, String.class);
                if (declaredMethod.getDeclaringClass() != cls || declaredMethod.getReturnType() != Boolean.TYPE || declaredMethod.getModifiers() != 17 || declaredMethod.isBridge() || declaredMethod.isSynthetic()) {
                    throw new NoSuchMethodException("Unexpected Brand splash gate signature");
                }
                declaredMethod.setAccessible(true);
                final AtomicBoolean atomicBoolean = new AtomicBoolean();
                try {
                    hookEntry.deoptimize(declaredMethod);
                } catch (LinkageError | RuntimeException e) {
                    HookEntry.log("Brand splash deopt unavailable", e);
                }
                hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.BrandSplashAdHooks$$ExternalSyntheticLambda0
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return BrandSplashAdHooks.lambda$installGate$0(atomicBoolean, chain);
                    }
                });
                HookEntry.log("Brand splash gate ready=ae3.a.checkAdAvailable(String,String)");
                return 1;
            } catch (ReflectiveOperationException e2) {
                HookEntry.log("Brand splash gate unavailable", e2);
                return 0;
            }
        } catch (LinkageError e3) {
            HookEntry.log("Brand splash gate unavailable", e3);
            return 0;
        } catch (RuntimeException e4) {
            HookEntry.log("Brand splash gate unavailable", e4);
            return 0;
        }
    }

    static /* synthetic */ Object lambda$installGate$0(AtomicBoolean atomicBoolean, XposedInterface.Chain chain) throws Throwable {
        List args;
        Object objProceed = chain.proceed();
        try {
            if (Boolean.TRUE.equals(objProceed) && ModuleFeatures.adsEnabled() && (args = chain.getArgs()) != null && args.size() == 2 && "splash_ad".equals(args.get(0)) && (args.get(1) == null || (args.get(1) instanceof String))) {
                if (atomicBoolean.compareAndSet(false, true)) {
                    HookEntry.log("Brand splash gate suppressed position=splash_ad; not proof of an actually displayed ad");
                }
                return Boolean.FALSE;
            }
            return objProceed;
        } catch (LinkageError | RuntimeException e) {
            HookEntry.log("Brand splash gate passed through", e);
            return objProceed;
        }
    }
}
