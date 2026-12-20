package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class AdBlockHooks {
    private static final String EXPERIMENT = "com.dragon.read.reader.ad.experiment.ExperimentUtil";
    private static final String MODEL = "com.dragon.read.base.ssconfig.model.";

    private AdBlockHooks() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) {
        if (hookEntry == null || classLoader == null) {
            return;
        }
        String[] strArrAdGates = HostTargets.adGates(HookEntry.currentHostPackage());
        String[] strArr = {"portrait-insert", "landscape-insert", "multi-series-flow"};
        int iInstallGate = 0;
        for (int i = 0; i < strArrAdGates.length && i < 3; i++) {
            iInstallGate += installGate(hookEntry, classLoader, strArrAdGates[i], strArr[i]);
        }
        HookEntry.log("ad decision hooks installed=" + iInstallGate + "/" + strArrAdGates.length + "; this does not cover every ad surface");
        BrandSplashAdHooks.install(hookEntry, classLoader);
    }

    private static int installGate(HookEntry hookEntry, ClassLoader classLoader, String str, final String str2) {
        try {
            try {
                Method declaredMethod = Class.forName(EXPERIMENT, false, classLoader).getDeclaredMethod(str, new Class[0]);
                if (!Modifier.isStatic(declaredMethod.getModifiers()) || declaredMethod.getParameterCount() != 0 || declaredMethod.getReturnType() != Boolean.TYPE) {
                    throw new NoSuchMethodException("Unexpected ad decision signature");
                }
                declaredMethod.setAccessible(true);
                final AtomicBoolean atomicBoolean = new AtomicBoolean();
                try {
                    hookEntry.deoptimize(declaredMethod);
                } catch (LinkageError | RuntimeException e) {
                    HookEntry.log("ad decision deopt unavailable=" + str2, e);
                }
                hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.AdBlockHooks$$ExternalSyntheticLambda0
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return AdBlockHooks.lambda$installGate$0(atomicBoolean, str2, chain);
                    }
                });
                HookEntry.log("ad decision hook ready=" + str2);
                return 1;
            } catch (ReflectiveOperationException e2) {
                HookEntry.log("ad decision hook unavailable=" + str2, e2);
                return 0;
            }
        } catch (LinkageError e3) {
            HookEntry.log("ad decision hook unavailable=" + str2, e3);
            return 0;
        } catch (RuntimeException e4) {
            HookEntry.log("ad decision hook unavailable=" + str2, e4);
            return 0;
        }
    }

    static /* synthetic */ Object lambda$installGate$0(AtomicBoolean atomicBoolean, String str, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        try {
            Object objResult = AdFeaturePolicy.result(objProceed, ModuleFeatures.adsEnabled());
            if (objResult != objProceed && atomicBoolean.compareAndSet(false, true)) {
                HookEntry.log("ad decision suppressed=" + str + "; not proof of an actually displayed ad");
            }
            return objResult;
        } catch (LinkageError | RuntimeException e) {
            HookEntry.log("ad decision passed through=" + str, e);
            return objProceed;
        }
    }
}
