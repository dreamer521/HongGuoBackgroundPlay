package io.github.hongguo.backgroundplay;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenDefaultRoute {
    private static final String LANDSCAPE_ACTIVITY = "com.dragon.read.component.shortvideo.impl.fullscreen.ShortSeriesLandActivity";
    private static final String LISTEN_MODE = "is_listen_mode";
    private static final String PORTRAIT_ACTIVITY = "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity";
    private static final AtomicBoolean REPORTED_INTENT = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_RESTORE = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();

    private ListenDefaultRoute() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.saas.ShortSeriesImpl", false, classLoader);
        Class<?> cls2 = Class.forName("com.dragon.read.component.shortvideo.api.model.ShortSeriesLaunchArgs", false, classLoader);
        Class<?> cls3 = Class.forName("com.dragon.read.component.shortvideo.data.saas.video.SaasVideoData", false, classLoader);
        final Class<?> cls4 = Class.forName(PORTRAIT_ACTIVITY, false, classLoader);
        Class<?> cls5 = Class.forName("com.dragon.read.component.shortvideo.impl.v2.ShortSeriesSingleFragment", false, classLoader);
        Method declaredMethod = cls.getDeclaredMethod("createIntentFromArgs", cls2, cls3, Boolean.TYPE, Boolean.TYPE);
        Method declaredMethod2 = cls4.getDeclaredMethod("onCreate", Bundle.class);
        Method declaredMethod3 = cls4.getDeclaredMethod("onNewIntent", Intent.class);
        Method declaredMethod4 = cls5.getDeclaredMethod("onCreate", Bundle.class);
        final Method method = cls5.getMethod("getActivity", new Class[0]);
        final Method method2 = cls5.getMethod("getArguments", new Class[0]);
        final Method method3 = cls5.getMethod("setArguments", Bundle.class);
        if (declaredMethod.getReturnType() != Intent.class || !Activity.class.isAssignableFrom(cls4) || declaredMethod2.getReturnType() != Void.TYPE || declaredMethod3.getReturnType() != Void.TYPE || declaredMethod4.getReturnType() != Void.TYPE || method2.getReturnType() != Bundle.class || method3.getReturnType() != Void.TYPE) {
            throw new NoSuchMethodException("Unexpected native listen route contract");
        }
        Method[] methodArr = {declaredMethod, declaredMethod2, declaredMethod3, declaredMethod4, method, method2, method3};
        for (int i = 0; i < 7; i++) {
            methodArr[i].setAccessible(true);
        }
        hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenDefaultRoute$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenDefaultRoute.lambda$install$0(chain);
            }
        });
        hookEntry.hook(declaredMethod2).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenDefaultRoute$$ExternalSyntheticLambda1
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenDefaultRoute.lambda$install$1(chain);
            }
        });
        hookEntry.hook(declaredMethod3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenDefaultRoute$$ExternalSyntheticLambda2
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenDefaultRoute.lambda$install$2(chain);
            }
        });
        hookEntry.hook(declaredMethod4).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenDefaultRoute$$ExternalSyntheticLambda3
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenDefaultRoute.lambda$install$3(method, cls4, method2, method3, chain);
            }
        });
        hookEntry.deoptimize(declaredMethod);
        HookEntry.log("default native listen route hooks installed");
    }

    static /* synthetic */ Object lambda$install$0(XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        if (objProceed instanceof Intent) {
            makeListening((Intent) objProceed);
        }
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$1(XposedInterface.Chain chain) throws Throwable {
        makeListening(((Activity) chain.getThisObject()).getIntent());
        return chain.proceed();
    }

    static /* synthetic */ Object lambda$install$2(XposedInterface.Chain chain) throws Throwable {
        Object obj = chain.getArgs().get(0);
        if (obj instanceof Intent) {
            makeListening((Intent) obj);
        }
        return chain.proceed();
    }

    static /* synthetic */ Object lambda$install$3(Method method, Class cls, Method method2, Method method3, XposedInterface.Chain chain) throws Throwable {
        try {
            Object objInvoke = method.invoke(chain.getThisObject(), new Object[0]);
            if (cls.isInstance(objInvoke) && !LANDSCAPE_ACTIVITY.equals(objInvoke.getClass().getName())) {
                Bundle bundle = (Bundle) method2.invoke(chain.getThisObject(), new Object[0]);
                if (bundle == null) {
                    Bundle bundle2 = new Bundle();
                    bundle2.putBoolean(LISTEN_MODE, true);
                    method3.invoke(chain.getThisObject(), bundle2);
                } else if (!bundle.getBoolean(LISTEN_MODE, false)) {
                    bundle.putBoolean(LISTEN_MODE, true);
                    if (REPORTED_RESTORE.compareAndSet(false, true)) {
                        HookEntry.log("default listen route restored portrait fragment arguments");
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure(e);
        }
        return chain.proceed();
    }

    private static void makeListening(Intent intent) {
        if (intent != null) {
            if (intent.getComponent() == null || !LANDSCAPE_ACTIVITY.equals(intent.getComponent().getClassName())) {
                try {
                    if (intent.getBooleanExtra(LISTEN_MODE, false)) {
                        return;
                    }
                    intent.putExtra(LISTEN_MODE, true);
                    if (REPORTED_INTENT.compareAndSet(false, true)) {
                        HookEntry.log("default listen route added native playback launch flag");
                    }
                } catch (RuntimeException e) {
                    reportFailure(e);
                }
            }
        }
    }

    private static void reportFailure(Throwable th) {
        if (REPORTED_FAILURE.compareAndSet(false, true)) {
            HookEntry.log("default listen route unavailable for this native launch", th);
        }
    }
}
