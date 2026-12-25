package io.github.hongguo.backgroundplay;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.View;
import android.widget.FrameLayout;
import io.github.libxposed.api.XposedInterface;
import java.lang.ref.WeakReference;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: classes.dex */
final class PlaybackOwnerBinding {
    private static final Map<Object, WeakReference<Activity>> OWNERS = new WeakHashMap();

    private PlaybackOwnerBinding() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        Class<?> cls = Class.forName("c95.x", false, classLoader);
        Class<?> cls2 = Class.forName("dt4.a", false, classLoader);
        final Class<?> cls3 = Class.forName("com.dragon.read.component.shortvideo.impl.v2.view.adapter.a", false, classLoader);
        Class<?> cls4 = Class.forName("com.dragon.read.component.shortvideo.data.saas.video.SaasVideoData", false, classLoader);
        Class<?> cls5 = Class.forName("h95.a", false, classLoader);
        final Field declaredField = cls.getDeclaredField("h");
        final Field declaredField2 = cls3.getDeclaredField("l");
        final Field declaredField3 = cls3.getDeclaredField("o");
        final Method method = declaredField3.getType().getMethod("i", new Class[0]);
        if (!"com.ss.ttvideoengine.TTVideoEngine".equals(declaredField.getType().getName())) {
            throw new NoSuchFieldException("Unexpected native player engine");
        }
        Field[] fieldArr = {declaredField, declaredField2, declaredField3};
        int i = 0;
        for (int i2 = 3; i < i2; i2 = 3) {
            fieldArr[i].setAccessible(true);
            i++;
        }
        method.setAccessible(true);
        Method declaredMethod = cls.getDeclaredMethod("v", cls2);
        Method declaredMethod2 = cls.getDeclaredMethod("o", Context.class);
        Method declaredMethod3 = cls.getDeclaredMethod("a0", FrameLayout.class, Integer.TYPE, cls4);
        Method declaredMethod4 = cls.getDeclaredMethod("P", FrameLayout.class, cls5, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE, Integer.class);
        Method[] methodArr = {declaredMethod, declaredMethod2, declaredMethod3, declaredMethod4};
        int i3 = 0;
        for (int i4 = 4; i3 < i4; i4 = 4) {
            Method method2 = methodArr[i3];
            if (method2.getReturnType() != Void.TYPE) {
                throw new NoSuchMethodException("Unexpected native owner binding contract");
            }
            method2.setAccessible(true);
            hookEntry.deoptimize(method2);
            i3++;
        }
        hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.PlaybackOwnerBinding$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return PlaybackOwnerBinding.lambda$install$0(cls3, declaredField2, declaredField3, method, declaredField, chain);
            }
        });
        hookEntry.hook(declaredMethod2).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.PlaybackOwnerBinding$$ExternalSyntheticLambda1
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return PlaybackOwnerBinding.lambda$install$1(declaredField, chain);
            }
        });
        Executable[] executableArr = {declaredMethod3, declaredMethod4};
        for (int i5 = 0; i5 < 2; i5++) {
            hookEntry.hook(executableArr[i5]).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.PlaybackOwnerBinding$$ExternalSyntheticLambda2
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return PlaybackOwnerBinding.lambda$install$2(declaredField, chain);
                }
            });
        }
        HookEntry.log("single player: native attach, host transfer and lazy engine bindings installed");
    }

    static /* synthetic */ Object lambda$install$0(Class cls, Field field, Field field2, Method method, Field field3, XposedInterface.Chain chain) throws Throwable {
        Object thisObject = chain.getThisObject();
        Object obj = chain.getArgs().get(0);
        if (cls.isInstance(obj)) {
            Activity activity = activity((Context) field.get(obj));
            if (activity == null) {
                Object obj2 = field2.get(obj);
                Object objInvoke = obj2 == null ? null : method.invoke(obj2, new Object[0]);
                if (objInvoke != null) {
                    Object objInvoke2 = objInvoke.getClass().getMethod("getActivity", new Class[0]).invoke(objInvoke, new Object[0]);
                    if (objInvoke2 instanceof Activity) {
                        activity = (Activity) objInvoke2;
                    }
                }
            }
            if (activity != null) {
                remember(thisObject, activity);
                HookEntry.bindPlaybackEngine(field3.get(thisObject), activity, false);
            }
        }
        return chain.proceed();
    }

    static /* synthetic */ Object lambda$install$1(Field field, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        Activity activityOwner = owner(chain.getThisObject());
        if (activityOwner == null) {
            activityOwner = HookEntry.playbackOwnerScope();
        }
        HookEntry.bindPlaybackEngine(field.get(chain.getThisObject()), activityOwner, false);
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$2(Field field, XposedInterface.Chain chain) throws Throwable {
        Object thisObject = chain.getThisObject();
        View view = (View) chain.getArgs().get(0);
        Activity activity = view == null ? null : activity(view.getContext());
        if (activity == null) {
            activity = owner(thisObject);
        }
        if (activity == null) {
            activity = HookEntry.playbackOwnerScope();
        }
        if (activity != null && !HookEntry.isSelectedPlaybackOwner(activity)) {
            if (HookEntry.hasLiveSelectedPlaybackOwner()) {
                HookEntry.log("single player: ignored inactive native attach owner=" + id(activity));
                return null;
            }
            HookEntry.adoptPlaybackOwner(activity);
        }
        if (activity != null) {
            remember(thisObject, activity);
        }
        HookEntry.bindPlaybackEngine(field.get(thisObject), activity, true);
        Activity activityEnterPlaybackOwnerScope = HookEntry.enterPlaybackOwnerScope(activity);
        try {
            Object objProceed = chain.proceed();
            HookEntry.bindPlaybackEngine(field.get(thisObject), activity, false);
            return objProceed;
        } finally {
            HookEntry.leavePlaybackOwnerScope(activityEnterPlaybackOwnerScope);
        }
    }

    static synchronized void clearOwners() {
        OWNERS.clear();
    }

    private static synchronized void remember(Object obj, Activity activity) {
        OWNERS.put(obj, new WeakReference<>(activity));
    }

    private static synchronized Activity owner(Object obj) {
        WeakReference<Activity> weakReference;
        weakReference = OWNERS.get(obj);
        return weakReference == null ? null : weakReference.get();
    }

    private static Activity activity(Context context) {
        Context baseContext;
        int i = 0;
        while (context != null && i < 12) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            if (!(context instanceof ContextWrapper) || (baseContext = ((ContextWrapper) context).getBaseContext()) == context) {
                return null;
            }
            i++;
            context = baseContext;
        }
        return null;
    }

    private static String id(Object obj) {
        return obj.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(obj));
    }
}
