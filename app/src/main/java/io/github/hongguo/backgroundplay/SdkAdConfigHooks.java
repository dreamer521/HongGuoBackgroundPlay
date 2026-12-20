package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicInteger;

/* JADX INFO: loaded from: classes.dex */
final class SdkAdConfigHooks {
    private static final String MODEL = "com.bytedance.tomato.onestop.config.model.";

    private SdkAdConfigHooks() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) {
        String strSdkAdAccessClass = HostTargets.sdkAdAccessClass(HookEntry.currentHostPackage());
        String[] strArrSdkAdGetters = HostTargets.sdkAdGetters(HookEntry.currentHostPackage());
        String[] strArr = {"AdSdkConfig", "ShortSeriesAdConfig", "SeriesAdConfig"};
        int iInstallGetter = 0;
        for (int i = 0; i < strArrSdkAdGetters.length; i++) {
            iInstallGetter += installGetter(hookEntry, classLoader, strSdkAdAccessClass, strArrSdkAdGetters[i], strArr[i]);
        }
        HookEntry.log("SDK ad config hooks installed=" + iInstallGetter + "/" + strArrSdkAdGetters.length + "; config copies do not prove ad-display removal");
    }

    private static int installGetter(HookEntry hookEntry, ClassLoader classLoader, String str, final String str2, String str3) {
        final AdConfigCopy.Plan planSeries;
        if (str == null || str.isEmpty()) {
            HookEntry.log("SDK ad config getter unavailable=" + str2 + " access-class unknown");
            return 0;
        }
        try {
            try {
                Class<?> cls = Class.forName(str, false, classLoader);
                Class<?> clsModel = model(classLoader, str3);
                Method declaredMethod = cls.getDeclaredMethod(str2, new Class[0]);
                if (!Modifier.isStatic(declaredMethod.getModifiers()) || declaredMethod.getParameterCount() != 0 || declaredMethod.getReturnType() != clsModel) {
                    throw new NoSuchMethodException("Unexpected SDK config getter signature");
                }
                if ("AdSdkConfig".equals(str3)) {
                    planSeries = AdConfigCopy.sdk(clsModel, model(classLoader, "CommonAdConfig"), model(classLoader, "ShortSeriesAdConfig"), model(classLoader, "ShortSeriesLandscapeInsertAdConfig"), model(classLoader, "SeriesAdConfig"));
                } else if ("ShortSeriesAdConfig".equals(str3)) {
                    planSeries = AdConfigCopy.shortSeries(clsModel);
                } else {
                    planSeries = AdConfigCopy.series(clsModel);
                }
                if (!planSeries.isSupported()) {
                    HookEntry.log("SDK ad config getter unavailable=" + str2 + " schema=" + planSeries.failure());
                    return 0;
                }
                declaredMethod.setAccessible(true);
                final AtomicInteger atomicInteger = new AtomicInteger();
                try {
                    hookEntry.deoptimize(declaredMethod);
                } catch (LinkageError | RuntimeException e) {
                    HookEntry.log("SDK ad config deopt unavailable=" + str2, e);
                }
                hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.SdkAdConfigHooks$$ExternalSyntheticLambda0
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return SdkAdConfigHooks.lambda$installGetter$0(planSeries, atomicInteger, str2, chain);
                    }
                });
                HookEntry.log("SDK ad config getter ready=" + str2 + " -> " + str3);
                return 1;
            } catch (ReflectiveOperationException e2) {
                HookEntry.log("SDK ad config getter unavailable=" + str2, e2);
                return 0;
            }
        } catch (LinkageError e3) {
            HookEntry.log("SDK ad config getter unavailable=" + str2, e3);
            return 0;
        } catch (RuntimeException e4) {
            HookEntry.log("SDK ad config getter unavailable=" + str2, e4);
            return 0;
        }
    }

    static /* synthetic */ Object lambda$installGetter$0(AdConfigCopy.Plan plan, AtomicInteger atomicInteger, String str, XposedInterface.Chain chain) throws Throwable {
        int iIncrementAndGet;
        Object objProceed = chain.proceed();
        if (objProceed == null || !ModuleFeatures.adsEnabled()) {
            return objProceed;
        }
        AdConfigCopy.Result resultCopy = plan.copy(objProceed);
        if (resultCopy.failure != null && ((iIncrementAndGet = atomicInteger.incrementAndGet()) <= 3 || iIncrementAndGet % 200 == 0)) {
            HookEntry.log("SDK ad config copy passed through=" + str + " reason=" + resultCopy.failure + " count=" + iIncrementAndGet);
        }
        return resultCopy.value;
    }

    private static Class<?> model(ClassLoader classLoader, String str) throws ClassNotFoundException {
        return Class.forName(MODEL + str, false, classLoader);
    }
}
