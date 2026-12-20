package io.github.hongguo.backgroundplay;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/* JADX INFO: loaded from: classes.dex */
final class ListenTimerParity {
    private static final int END_ACTION = 2131826512;
    private static final String LISTEN = "com.dragon.read.component.shortvideo.impl.listenmode.";
    private static final int MORE = 2131830388;
    private static final int TIMER = 2131834097;
    private static final int TIMER_LABEL = 2131834098;
    private static final ThreadLocal<Integer> TIMER_PAUSE_DEPTH = new ThreadLocal<>();

    private ListenTimerParity() {
    }

    static boolean isTimerPause() {
        Integer num = TIMER_PAUSE_DEPTH.get();
        return num != null && num.intValue() > 0;
    }

    static boolean openNativeListenTimer(final ClassLoader classLoader) throws ReflectiveOperationException {
        final Object objInvoke;
        Object objInvoke2;
        Object objNewInstance;
        Object objInvoke3 = Class.forName("com.dragon.read.app.App", false, classLoader).getMethod("getActivityMaybe", new Class[0]).invoke(null, new Object[0]);
        if (!(objInvoke3 instanceof Activity)) {
            return false;
        }
        Activity activity = (Activity) objInvoke3;
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.api.ShortSeriesApi", false, classLoader);
            Object objInvoke4 = Class.forName("com.bytedance.news.common.service.manager.ServiceManager", false, classLoader).getMethod("getService", Class.class).invoke(null, cls);
            if (objInvoke4 == null || (objInvoke = cls.getMethod("getController", Context.class).invoke(objInvoke4, activity)) == null) {
                return false;
            }
            Class<?> cls2 = Class.forName("wr4.i", false, classLoader);
            if (cls2.isInstance(objInvoke) && (objInvoke2 = objInvoke.getClass().getMethod("i", new Class[0]).invoke(objInvoke, new Object[0])) != null && Boolean.TRUE.equals(objInvoke2.getClass().getMethod("L7", new Class[0]).invoke(objInvoke2, new Object[0]))) {
                Class<?> cls3 = Class.forName("com.dragon.read.component.shortvideo.impl.listenmode.s0", false, classLoader);
                Class<?> cls4 = Class.forName("com.dragon.read.component.shortvideo.impl.listenmode.ListenTimerManager", false, classLoader);
                Constructor<?> constructor = cls3.getConstructor(Class.forName("bq4.b", false, classLoader));
                Method method = cls4.getMethod("g", Class.forName("kotlin.jvm.functions.Function0", false, classLoader));
                Class<?> cls5 = Class.forName("bq4.b", false, classLoader);
                if (cls5.isInstance(objInvoke)) {
                    objNewInstance = objInvoke;
                } else {
                    Class<?> cls6 = Class.forName("bq4.d", false, classLoader);
                    if (!cls5.isAssignableFrom(cls6)) {
                        throw new NoSuchMethodException("Native timer controller adapter is incompatible");
                    }
                    objNewInstance = cls6.getConstructor(cls2).newInstance(objInvoke);
                }
                method.invoke(null, constructor.newInstance(objNewInstance));
                Class<?> cls7 = Class.forName("com.dragon.read.component.shortvideo.impl.timer.VideoTimerDialogHost", false, classLoader);
                Object obj = cls4.getField("f").get(null);
                Object objInvoke5 = obj.getClass().getMethod("getValue", new Class[0]).invoke(obj, new Object[0]);
                if (!cls7.isInstance(objInvoke5)) {
                    return false;
                }
                Class<?> cls8 = Class.forName("com.dragon.read.kmp.timer.SettingPanelTimerMode", false, classLoader);
                Class<?> cls9 = Class.forName("com.dragon.read.kmp.timer.VideoTimerEntrySource", false, classLoader);
                Class<?> cls10 = Class.forName("com.dragon.read.kmp.timer.k", false, classLoader);
                Object objNewInstance2 = cls10.getConstructor(cls8, cls9).newInstance(resolveTimerMode(cls8), Enum.valueOf(cls9.asSubclass(Enum.class), "LISTEN_VIDEO_CONTROL"));
                Class<?> cls11 = Class.forName("kotlin.jvm.functions.Function0", false, classLoader);
                Object objNewProxyInstance = Proxy.newProxyInstance(classLoader, new Class[]{cls11}, new InvocationHandler() { // from class: io.github.hongguo.backgroundplay.ListenTimerParity$$ExternalSyntheticLambda2
                    @Override // java.lang.reflect.InvocationHandler
                    public final Object invoke(Object obj2, Method method2, Object[] objArr) throws Throwable {
                        return ListenTimerParity.lambda$openNativeListenTimer$0(objInvoke, classLoader, obj2, method2, objArr);
                    }
                });
                Method declaredMethod = cls7.getDeclaredMethod("f", Activity.class, cls2, cls10, cls11);
                declaredMethod.setAccessible(true);
                return Boolean.TRUE.equals(declaredMethod.invoke(objInvoke5, activity, objInvoke, objNewInstance2, objNewProxyInstance));
            }
        }
        return false;
    }

    static /* synthetic */ Object lambda$openNativeListenTimer$0(Object obj, ClassLoader classLoader, Object obj2, Method method, Object[] objArr) throws Throwable {
        if ("invoke".equals(method.getName())) {
            try {
                Object objInvoke = obj.getClass().getMethod("i", new Class[0]).invoke(obj, new Object[0]);
                Object objInvoke2 = objInvoke == null ? null : objInvoke.getClass().getMethod("W6", new Class[0]).invoke(objInvoke, new Object[0]);
                if (objInvoke2 != null) {
                    objInvoke2.getClass().getMethod("r6", new Class[0]).invoke(objInvoke2, new Object[0]);
                    objInvoke2.getClass().getMethod("V7", new Class[0]).invoke(objInvoke2, new Object[0]);
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                HookEntry.log("listen timer callback refresh unavailable", e);
            }
            return Class.forName("kotlin.Unit", false, classLoader).getField("INSTANCE").get(null);
        }
        if ("toString".equals(method.getName())) {
            return "ListenTimerCallback";
        }
        if ("hashCode".equals(method.getName())) {
            return Integer.valueOf(System.identityHashCode(obj2));
        }
        if ("equals".equals(method.getName())) {
            return Boolean.valueOf(obj2 == objArr[0]);
        }
        return null;
    }

    private static Object resolveTimerMode(Class<?> cls) {
        return Enum.valueOf(cls.asSubclass(Enum.class), "ENTRY_ENABLED");
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        Class<?> cls = Class.forName("wr4.i", false, classLoader);
        Class<?> cls2 = Class.forName("com.dragon.read.component.shortvideo.impl.listenmode.g", false, classLoader);
        Class<?> cls3 = Class.forName("com.dragon.read.component.shortvideo.impl.timer.h0", false, classLoader);
        Executable[] executableArr = {cls2.getDeclaredMethod("f", cls), cls3.getDeclaredMethod("f", Class.forName(cls3.getName() + "$d", false, classLoader), cls, Boolean.TYPE, Boolean.TYPE)};
        for (int i = 0; i < 2; i++) {
            hookEntry.hook(executableArr[i]).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenTimerParity$$ExternalSyntheticLambda0
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return ListenTimerParity.lambda$install$1(chain);
                }
            });
        }
        Class<?> cls4 = Class.forName("com.dragon.read.component.shortvideo.impl.listenmode.n", false, classLoader);
        Class<?> cls5 = Class.forName("com.dragon.read.component.shortvideo.impl.listenmode.c", false, classLoader);
        Class<?> cls6 = Class.forName("androidx.constraintlayout.widget.ConstraintLayout$LayoutParams", false, classLoader);
        final Field field = cls6.getField("startToStart");
        final Field field2 = cls6.getField("endToStart");
        final Field field3 = cls6.getField("endToEnd");
        Executable declaredMethod = cls4.getDeclaredMethod("setBtnClickListener", cls5);
        Method declaredMethod2 = Class.forName("com.dragon.read.component.shortvideo.impl.inject.view.f4", false, classLoader).getDeclaredMethod("g", new Class[0]);
        if (!"bs4.g0".equals(declaredMethod2.getReturnType().getName())) {
            throw new NoSuchMethodException("Unexpected native listen controls factory");
        }
        hookEntry.deoptimize(declaredMethod2);
        hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenTimerParity$$ExternalSyntheticLambda1
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenTimerParity.lambda$install$2(field2, field, field3, chain);
            }
        });
        try {
            ListenControlsUi.install(hookEntry, cls4);
        } catch (ReflectiveOperationException | RuntimeException e) {
            HookEntry.log("listen controls: optional accessibility update unavailable", e);
        }
    }

    static /* synthetic */ Object lambda$install$1(XposedInterface.Chain chain) throws Throwable {
        ThreadLocal<Integer> threadLocal = TIMER_PAUSE_DEPTH;
        Integer num = threadLocal.get();
        threadLocal.set(Integer.valueOf(num != null ? 1 + num.intValue() : 1));
        try {
            Object objProceed = chain.proceed();
            if (num == null) {
            }
            return objProceed;
        } finally {
            if (num == null) {
                TIMER_PAUSE_DEPTH.remove();
            } else {
                TIMER_PAUSE_DEPTH.set(num);
            }
        }
    }

    static /* synthetic */ Object lambda$install$2(Field field, Field field2, Field field3, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        if (chain.getArgs().get(0) == null) {
            return objProceed;
        }
        try {
            View view = (View) chain.getThisObject();
            View viewFindViewById = view.findViewById(TIMER);
            View viewFindViewById2 = view.findViewById(TIMER_LABEL);
            View viewFindViewById3 = view.findViewById(MORE);
            View viewFindViewById4 = view.findViewById(END_ACTION);
            if (viewFindViewById != null && viewFindViewById2 != null && viewFindViewById3 != null && viewFindViewById4 != null && viewFindViewById.hasOnClickListeners() && viewFindViewById3.hasOnClickListeners()) {
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) viewFindViewById.getLayoutParams();
                ViewGroup.LayoutParams layoutParams = viewFindViewById4.getLayoutParams();
                if (field.getInt(layoutParams) == TIMER) {
                    ListenControlsUi.attach(view);
                    ListenClearScreenParity.attach(view, chain.getArgs().get(0));
                    return objProceed;
                }
                if (field.getInt(layoutParams) != field2.getInt(marginLayoutParams)) {
                    HookEntry.log("listen timer: unexpected native layout");
                    return objProceed;
                }
                field2.setInt(marginLayoutParams, -1);
                field3.setInt(marginLayoutParams, -1);
                field.setInt(marginLayoutParams, MORE);
                marginLayoutParams.setMarginEnd(Math.round((view.getResources().getConfiguration().screenWidthDp < 360 ? 8 : 16) * view.getResources().getDisplayMetrics().density));
                field.setInt(layoutParams, TIMER);
                viewFindViewById.setLayoutParams(marginLayoutParams);
                viewFindViewById4.setLayoutParams(layoutParams);
                if (viewFindViewById.getContentDescription() == null) {
                    viewFindViewById.setContentDescription("定时");
                }
                viewFindViewById.setVisibility(0);
                viewFindViewById3.setVisibility(0);
                ListenControlsUi.attach(view);
                ListenClearScreenParity.attach(view, chain.getArgs().get(0));
                HookEntry.log("listen timer: native timer and More visible");
                return objProceed;
            }
            HookEntry.log("listen timer: native controls unavailable");
            return objProceed;
        } catch (ReflectiveOperationException | RuntimeException e) {
            HookEntry.log("listen timer: native layout could not be adapted", e);
        }
        return objProceed;
    }
}
