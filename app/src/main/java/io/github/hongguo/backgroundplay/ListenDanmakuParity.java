package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenDanmakuParity {
    private static final String AGENCY = "com.dragon.read.component.shortvideo.impl.inject.view.DanmakuViewInjectAgency";
    private static final ThreadLocal<VisualScope> VISUAL_SCOPE = new ThreadLocal<>();
    private static final AtomicBoolean REPORTED_RENDER = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_ENTRANCE = new AtomicBoolean();
    private static final Set<Method> REGISTERED_GATES = new HashSet();

    private ListenDanmakuParity() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        boolean z = false;
        Class<?> cls = Class.forName(AGENCY, false, classLoader);
        Class<?> cls2 = Class.forName("fq4.c", false, classLoader);
        Class<?> cls3 = Class.forName("bq4.a", false, classLoader);
        Class<?> cls4 = Class.forName("bq4.b", false, classLoader);
        Class<?> cls5 = Class.forName("wr4.g", false, classLoader);
        final Field field = field(cls2, "i");
        final Field field2 = field(cls3, "a");
        final Method method = method(cls4, "i");
        final Method method2 = method(cls5, "L7");
        Method method3 = method(cls, "g");
        if (!"bs4.g0".equals(method3.getReturnType().getName()) || method.getReturnType() != cls5 || method2.getReturnType() != Boolean.TYPE) {
            throw new NoSuchMethodException("Unexpected host danmaku/view contract");
        }
        String[] strArr = {"com.dragon.read.component.shortvideo.impl.AbsSeriesFragment", "com.dragon.read.component.shortvideo.impl.v2.ShortSeriesSingleFragment", "com.dragon.read.component.shortvideo.impl.v2.SeriesBookMallTabFragment"};
        int i = 0;
        int i2 = 0;
        while (i < 3) {
            String str = strArr[i];
            try {
                Method method4 = method(Class.forName(str, z, classLoader), "L7");
                if (method4.getReturnType() == Boolean.TYPE && !Modifier.isAbstract(method4.getModifiers()) && REGISTERED_GATES.add(method4)) {
                    hookEntry.hook(method4).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenDanmakuParity$$ExternalSyntheticLambda1
                        public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                            return ListenDanmakuParity.lambda$install$0(chain);
                        }
                    });
                    i2++;
                }
            } catch (ClassNotFoundException | NoSuchMethodException unused) {
                HookEntry.log("listen danmaku optional gate unavailable " + str);
            }
            i++;
            z = false;
        }
        if (i2 == 0) {
            throw new NoSuchMethodException("No concrete listening view gate");
        }
        hookEntry.hook(method3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenDanmakuParity$$ExternalSyntheticLambda2
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenDanmakuParity.lambda$install$1(field, field2, method, method2, chain);
            }
        });
        try {
            HookEntry.log("listen danmaku view factory deoptimized=" + hookEntry.deoptimize(method3));
        } catch (RuntimeException e) {
            HookEntry.log("listen danmaku view factory deoptimization unavailable", e);
        }
        HookEntry.log("listen parity native danmaku creation hook installed gates=" + i2);
        try {
            installNativeEntrance(hookEntry, classLoader, method, method2);
        } catch (ReflectiveOperationException e2) {
            HookEntry.log("listen native danmaku entrance adaptation unavailable", e2);
        }
    }

    static /* synthetic */ Object lambda$install$0(XposedInterface.Chain chain) throws Throwable {
        VisualScope visualScope = VISUAL_SCOPE.get();
        if (visualScope != null && visualScope.fragment == chain.getThisObject()) {
            visualScope.used = true;
            return false;
        }
        return chain.proceed();
    }

    static /* synthetic */ Object lambda$install$1(Field field, Field field2, Method method, Method method2, XposedInterface.Chain chain) throws Throwable {
        boolean zEquals = false;
        Object objInvoke = null;
        try {
            Object obj = field.get(chain.getThisObject());
            Object obj2 = obj == null ? null : field2.get(obj);
            objInvoke = obj2 != null ? method.invoke(obj2, new Object[0]) : null;
            zEquals = objInvoke != null ? Boolean.TRUE.equals(method2.invoke(objInvoke, new Object[0])) : false;
        } catch (ReflectiveOperationException e) {
            HookEntry.log("listen danmaku context unavailable; using native view", e);
        }
        if (objInvoke == null || !zEquals) {
            return chain.proceed();
        }
        ThreadLocal<VisualScope> threadLocal = VISUAL_SCOPE;
        VisualScope visualScope = threadLocal.get();
        VisualScope visualScope2 = new VisualScope(objInvoke);
        threadLocal.set(visualScope2);
        try {
            Object objProceed = chain.proceed();
            if (visualScope2.used && objProceed != null && REPORTED_RENDER.compareAndSet(false, true)) {
                HookEntry.log("listen parity native danmaku view created");
            }
            if (visualScope == null) {
            }
            return objProceed;
        } finally {
            if (visualScope == null) {
                VISUAL_SCOPE.remove();
            } else {
                VISUAL_SCOPE.set(visualScope);
            }
        }
    }

    private static void installNativeEntrance(HookEntry hookEntry, ClassLoader classLoader, final Method method, final Method method2) throws ReflectiveOperationException {
        Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.impl.infopanel.ShortSeriesInfoPanelV2", false, classLoader);
        Method method3 = method(cls, "F");
        final Field field = field(cls, "c");
        final Field field2 = field(cls, "z");
        final Method method4 = Class.forName("android.view.View", false, classLoader).getMethod("getVisibility", new Class[0]);
        if (method3.getReturnType() != Void.TYPE || !"bq4.b".equals(field.getType().getName()) || !"com.dragon.read.component.shortvideo.danmaku.PublishDanmakuEntranceView".equals(field2.getType().getName())) {
            throw new NoSuchMethodException("Unexpected native danmaku entrance contract");
        }
        try {
            HookEntry.log("listen danmaku entrance update deoptimized=" + hookEntry.deoptimize(method3));
        } catch (RuntimeException e) {
            HookEntry.log("listen danmaku entrance deoptimization unavailable", e);
        }
        hookEntry.hook(method3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenDanmakuParity$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenDanmakuParity.lambda$installNativeEntrance$2(field, method, method2, field2, method4, chain);
            }
        });
        HookEntry.log("listen parity native bottom danmaku entrance hook installed");
    }

    static /* synthetic */ Object lambda$installNativeEntrance$2(Field field, Method method, Method method2, Field field2, Method method3, XposedInterface.Chain chain) throws Throwable {
        boolean zEquals = false;
        Object obj;
        Object objInvoke = null;
        try {
            Object obj2 = field.get(chain.getThisObject());
            objInvoke = obj2 != null ? method.invoke(obj2, new Object[0]) : null;
            zEquals = objInvoke != null ? Boolean.TRUE.equals(method2.invoke(objInvoke, new Object[0])) : false;
        } catch (ReflectiveOperationException e) {
            HookEntry.log("listen danmaku entrance context unavailable", e);
        }
        if (objInvoke == null || !zEquals) {
            return chain.proceed();
        }
        ThreadLocal<VisualScope> threadLocal = VISUAL_SCOPE;
        VisualScope visualScope = threadLocal.get();
        VisualScope visualScope2 = new VisualScope(objInvoke);
        threadLocal.set(visualScope2);
        try {
            Object objProceed = chain.proceed();
            if (visualScope2.used) {
                AtomicBoolean atomicBoolean = REPORTED_ENTRANCE;
                if (!atomicBoolean.get() && (obj = field2.get(chain.getThisObject())) != null) {
                    Integer num = 0;
                    if (num.equals(method3.invoke(obj, new Object[0])) && atomicBoolean.compareAndSet(false, true)) {
                        HookEntry.log("listen parity native bottom danmaku entrance visible");
                    }
                }
            }
            if (visualScope == null) {
            }
            return objProceed;
        } finally {
            if (visualScope == null) {
                VISUAL_SCOPE.remove();
            } else {
                VISUAL_SCOPE.set(visualScope);
            }
        }
    }

    private static Method method(Class<?> cls, String str) throws NoSuchMethodException {
        Method declaredMethod = cls.getDeclaredMethod(str, new Class[0]);
        declaredMethod.setAccessible(true);
        return declaredMethod;
    }

    private static Field field(Class<?> cls, String str) throws NoSuchFieldException {
        Field declaredField = cls.getDeclaredField(str);
        declaredField.setAccessible(true);
        return declaredField;
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class VisualScope {
        final Object fragment;
        boolean used;

        VisualScope(Object obj) {
            this.fragment = obj;
        }
    }
}
