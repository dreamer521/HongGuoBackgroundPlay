package io.github.hongguo.backgroundplay;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenMainUi {
    private static final String INJECT = "com.dragon.read.component.shortvideo.impl.inject.view.";
    private static final ThreadLocal<Object> VISUAL_FRAGMENT = new ThreadLocal<>();
    private static final AtomicBoolean REPORTED_BOTTOM = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_TITLE = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();

    /* JADX INFO: Access modifiers changed from: private */
    interface ContextResolver {
        Object controller(Object obj) throws ReflectiveOperationException;
    }

    private ListenMainUi() {
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r1v22 */
    /* JADX WARN: Type inference failed for: r1v28 */
    /* JADX WARN: Type inference failed for: r9v0 */
    /* JADX WARN: Type inference failed for: r9v8 */
    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        int i = 0;
        Class<?> cls2 = Class.forName("wr4.g", false, classLoader);
        Class<?> cls3 = Class.forName("wr4.i", false, classLoader);
        Class<?> cls4 = Class.forName("fq4.c", false, classLoader);
        Class<?> cls5 = Class.forName("bq4.a", false, classLoader);
        Class<?> cls6 = Class.forName("fq4.a", false, classLoader);
        Class<?> cls7 = Class.forName("r95.a", false, classLoader);
        final Method method = method(cls3, "i", new Class[0]);
        final Method method2 = method(cls2, "L7", new Class[0]);
        if (method.getReturnType() != cls2 || method2.getReturnType() != Boolean.TYPE) {
            throw new NoSuchMethodException("Unexpected native listen UI context");
        }
        final Field field = field(cls4, "i");
        final Field field2 = field(cls5, "a");
        final Field field3 = field(cls6, "a");
        final Field field4 = field(cls7, "f");
        HashSet hashSet = new HashSet();
        String[] strArr = {"com.dragon.read.component.shortvideo.impl.AbsSeriesFragment", "com.dragon.read.component.shortvideo.impl.v2.ShortSeriesSingleFragment", "com.dragon.read.component.shortvideo.impl.v2.SeriesBookMallTabFragment"};
        int i2 = 0;
        int i3 = 0;
        for (int i4 = 3; i2 < i4; i4 = 3) {
            String str = strArr[i2];
            try {
                Method methodDeclared = declared(Class.forName(str, false, classLoader), "L7", new Class[0]);
                if (methodDeclared.getReturnType() == Boolean.TYPE && !Modifier.isAbstract(methodDeclared.getModifiers()) && hashSet.add(methodDeclared)) {
                    hookEntry.hook(methodDeclared).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda0
                        public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                            return ListenMainUi.lambda$install$0(chain);
                        }
                    });
                    i3++;
                }
            } catch (ClassNotFoundException | NoSuchMethodException unused) {
                HookEntry.log("listen main UI optional fragment gate unavailable " + str);
            }
            i2++;
            i = 0;
        }
        Class<?> cls8 = cls7;
        if (i3 == 0) {
            throw new NoSuchMethodException("No native listen UI visual gate");
        }
        final ContextResolver contextResolver = new ContextResolver() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda1
            @Override // io.github.hongguo.backgroundplay.ListenMainUi.ContextResolver
            public final Object controller(Object obj) throws ReflectiveOperationException {
                return ListenMainUi.lambda$install$1(field, field2, obj);
            }
        };
        Objects.requireNonNull(field3);
        ContextResolver contextResolver2 = new ContextResolver() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda2
            @Override // io.github.hongguo.backgroundplay.ListenMainUi.ContextResolver
            public final Object controller(Object obj) throws ReflectiveOperationException {
                return field3.get(obj);
            }
        };
        Objects.requireNonNull(field4);
        ContextResolver contextResolver3 = new ContextResolver() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda2
            @Override // io.github.hongguo.backgroundplay.ListenMainUi.ContextResolver
            public final Object controller(Object obj) throws ReflectiveOperationException {
                return field4.get(obj);
            }
        };
        Method methodDeclared2 = declared(Class.forName("com.dragon.read.component.shortvideo.impl.inject.view.m1", false, classLoader), "g", new Class[0]);
        if (!"bs4.g0".equals(methodDeclared2.getReturnType().getName())) {
            throw new NoSuchMethodException("Unexpected main bottom controls factory");
        }
        hookVisual(hookEntry, methodDeclared2, contextResolver, method, method2, true);
        Method methodDeclared3 = declared(Class.forName("com.dragon.read.component.shortvideo.impl.inject.view.f4", false, classLoader), "g", new Class[0]);
        if (!"bs4.g0".equals(methodDeclared3.getReturnType().getName())) {
            throw new NoSuchMethodException("Unexpected listen transport controls factory");
        }
        hookEntry.deoptimize(methodDeclared3);
        hookEntry.hook(methodDeclared3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda3
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenMainUi.lambda$install$2(contextResolver, method, method2, chain);
            }
        });
        Class<?> cls9 = Class.forName("ra5.d", false, classLoader);
        Method methodDeclared4 = declared(cls9, "g0", new Class[0]);
        if (!"androidx.constraintlayout.widget.ConstraintSet".equals(methodDeclared4.getReturnType().getName())) {
            throw new NoSuchMethodException("Unexpected native main player constraints");
        }
        hookVisual(hookEntry, methodDeclared4, contextResolver2, method, method2, false);
        installInteractionInset(hookEntry, classLoader, cls9, cls6, contextResolver2, method, method2);
        int i5 = 0;
        String[] strArr3 = {"com.dragon.read.component.shortvideo.impl.v2.view.holder.SingleVideoHolder", "r95.a1", "r95.k1", "r95.m1"};
        int i6 = 0;
        for (int i7 = 4; i6 < i7; i7 = 4) {
            String str2 = strArr3[i6];
            Class<?> cls10 = Class.forName(str2, false, classLoader);
            hookVisual(hookEntry, declared(cls10, "O2", new Class[i5]), contextResolver3, method, method2, false);
            if (!"r95.m1".equals(str2)) {
                hookVisual(hookEntry, declared(cls10, "Q2", new Class[0]), contextResolver3, method, method2, false);
            }
            i6++;
            i5 = 0;
        }
        hookEntry.deoptimize(declared(Class.forName("r95.b0", false, classLoader), "b5", new Class[0]));
        hookEntry.deoptimize(declared(Class.forName("r95.p0", false, classLoader), "G2", new Class[0]));
        installTitleProxy(hookEntry, classLoader);
        installVideoFrameInset(hookEntry, classLoader, cls8, contextResolver3, method, method2);
        HookEntry.log("listen main UI native bottom, title and visual insets installed");
    }

    static /* synthetic */ Object lambda$install$0(XposedInterface.Chain chain) throws Throwable {
        Object obj = VISUAL_FRAGMENT.get();
        if (obj == null || obj != chain.getThisObject()) {
            return chain.proceed();
        }
        return false;
    }

    static /* synthetic */ Object lambda$install$1(Field field, Field field2, Object obj) throws ReflectiveOperationException {
        Object obj2 = field.get(obj);
        if (obj2 == null) {
            return null;
        }
        return field2.get(obj2);
    }

    static /* synthetic */ Object lambda$install$2(ContextResolver contextResolver, Method method, Method method2, XposedInterface.Chain chain) throws Throwable {
        if (listeningFragment(chain.getThisObject(), contextResolver, method, method2) == null) {
            return chain.proceed();
        }
        return null;
    }

    private static void hookVisual(HookEntry hookEntry, Method method, final ContextResolver contextResolver, final Method method2, final Method method3, final boolean z) {
        hookEntry.deoptimize(method);
        hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda4
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenMainUi.lambda$hookVisual$3(contextResolver, method2, method3, z, chain);
            }
        });
    }

    static /* synthetic */ Object lambda$hookVisual$3(ContextResolver contextResolver, Method method, Method method2, boolean z, XposedInterface.Chain chain) throws Throwable {
        Object objListeningFragment = listeningFragment(chain.getThisObject(), contextResolver, method, method2);
        if (objListeningFragment == null) {
            return chain.proceed();
        }
        ThreadLocal<Object> threadLocal = VISUAL_FRAGMENT;
        Object obj = threadLocal.get();
        threadLocal.set(objListeningFragment);
        try {
            Object objProceed = chain.proceed();
            if (z && objProceed != null && REPORTED_BOTTOM.compareAndSet(false, true)) {
                HookEntry.log("listen main UI native catalog and clear-screen bottom created");
            }
            if (obj == null) {
            }
            return objProceed;
        } finally {
            if (obj == null) {
                VISUAL_FRAGMENT.remove();
            } else {
                VISUAL_FRAGMENT.set(obj);
            }
        }
    }

    private static void installInteractionInset(HookEntry hookEntry, ClassLoader classLoader, Class<?> cls, Class<?> cls2, final ContextResolver contextResolver, final Method method, final Method method2) throws ReflectiveOperationException {
        Method methodDeclared = declared(cls, "P", Integer.TYPE, Class.forName("is4.h", false, classLoader), Boolean.TYPE);
        final Field field = field(cls2, "c");
        Class<?> cls3 = Class.forName("com.dragon.read.component.shortvideo.api.docker.viewmamanager.BizArea", false, classLoader);
        final int i = cls3.getField("areaId").getInt(cls3.getField("INTERACTION").get(null));
        hookEntry.hook(methodDeclared).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda5
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenMainUi.lambda$installInteractionInset$4(contextResolver, method, method2, field, i, chain);
            }
        });
    }

    static /* synthetic */ Object lambda$installInteractionInset$4(ContextResolver contextResolver, Method method, Method method2, Field field, int i, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        if (listeningFragment(chain.getThisObject(), contextResolver, method, method2) == null) {
            return objProceed;
        }
        try {
            Object obj = field.get(chain.getThisObject());
            View viewFindViewById = obj instanceof View ? ((View) obj).findViewById(i) : null;
            if (viewFindViewById != null && (viewFindViewById.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) viewFindViewById.getLayoutParams();
                int iRound = Math.round(viewFindViewById.getResources().getDisplayMetrics().density * 16.0f);
                if (marginLayoutParams.bottomMargin != iRound) {
                    marginLayoutParams.bottomMargin = iRound;
                    viewFindViewById.setLayoutParams(marginLayoutParams);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure("listen main UI interaction inset unavailable", e);
        }
        return objProceed;
    }

    private static void installTitleProxy(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        int i = 0;
        Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.impl.listenmode.b", false, classLoader);
        final Field field = field(cls, "a");
        final Field field2 = field(cls, "c");
        final Method method = method(field.getType(), "setTitleText", CharSequence.class);
        final Method method2 = method(field.getType(), "setTitleVisibility", Integer.TYPE);
        final Method methodDeclared = declared(Class.forName("xd5.w", false, classLoader), "g", Context.class);
        Method[] methodArr = {declared(cls, "setTitleText", CharSequence.class), declared(cls, "setTitleVisibility", Integer.TYPE)};
        for (int i2 = 2; i < i2; i2 = 2) {
            final Method method3 = methodArr[i];
            hookEntry.deoptimize(method3);
            hookEntry.hook(method3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda6
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return ListenMainUi.lambda$installTitleProxy$5(methodDeclared, field, method3, method, method2, field2, chain);
                }
            });
            i++;
            methodArr = methodArr;
        }
    }

    static /* synthetic */ Object lambda$installTitleProxy$5(Method method, Field field, Method method2, Method method3, Method method4, Field field2, XposedInterface.Chain chain) throws Throwable {
        Object thisObject = chain.getThisObject();
        try {
            if (!(thisObject instanceof View) || !Boolean.TRUE.equals(method.invoke(null, ((View) thisObject).getContext()))) {
                return chain.proceed();
            }
            try {
                try {
                    Object obj = field.get(thisObject);
                    if (obj == null) {
                        return chain.proceed();
                    }
                    try {
                        CleanupSettings.attachToTitle(obj);
                    } catch (LinkageError | RuntimeException unused) {
                    }
                    if (method2.getName().equals("setTitleText")) {
                        method3.invoke(obj, chain.getArgs().get(0));
                        method4.invoke(obj, 0);
                    } else {
                        method4.invoke(obj, chain.getArgs().get(0));
                    }
                    Object obj2 = field2.get(thisObject);
                    if (obj2 instanceof View) {
                        ((View) obj2).setVisibility(8);
                    }
                    if (REPORTED_TITLE.compareAndSet(false, true)) {
                        HookEntry.log("listen main UI native episode title restored");
                    }
                    return null;
                } catch (RuntimeException e) {
                    reportFailure("listen main UI native title unavailable", e);
                    return chain.proceed();
                }
            } catch (ReflectiveOperationException e2) {
                reportFailure("listen main UI native title unavailable", e2);
                return chain.proceed();
            }
        } catch (ReflectiveOperationException | RuntimeException e3) {
            reportFailure("listen main UI title context unavailable", e3);
            return chain.proceed();
        }
    }

    private static void installVideoFrameInset(HookEntry hookEntry, ClassLoader classLoader, Class<?> cls, final ContextResolver contextResolver, final Method method, final Method method2) throws ReflectiveOperationException {
        Method methodDeclared = declared(Class.forName("com.dragon.read.component.shortvideo.impl.v2.view.holder.SingleVideoHolder", false, classLoader), "n4", new Class[0]);
        final Field field = field(cls, "m");
        final Method methodDeclared2 = declared(Class.forName("y85.l", false, classLoader), "c", Context.class);
        final Method method3 = method(Class.forName("r95.b0", false, classLoader), "T", Integer.TYPE, Integer.TYPE, Integer.TYPE);
        hookEntry.hook(methodDeclared).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenMainUi$$ExternalSyntheticLambda7
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenMainUi.lambda$installVideoFrameInset$6(contextResolver, method, method2, field, methodDeclared2, method3, chain);
            }
        });
    }

    static /* synthetic */ Object lambda$installVideoFrameInset$6(final ContextResolver contextResolver, final Method method, final Method method2, Field field, Method method3, final Method method4, XposedInterface.Chain chain) throws Throwable {
        int iIntValue;
        Object objProceed = chain.proceed();
        final Object thisObject = chain.getThisObject();
        if (listeningFragment(thisObject, contextResolver, method, method2) == null) {
            return objProceed;
        }
        try {
            Object obj = field.get(thisObject);
            if (!(obj instanceof View)) {
                return objProceed;
            }
            final View view = (View) obj;
            if (!(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
                return objProceed;
            }
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            if (marginLayoutParams.bottomMargin != 0 || (iIntValue = ((Number) method3.invoke(null, view.getContext())).intValue()) <= 0) {
                return objProceed;
            }
            marginLayoutParams.bottomMargin = iIntValue;
            view.setLayoutParams(marginLayoutParams);
            ViewTreeObserver viewTreeObserver = view.getViewTreeObserver();
            if (viewTreeObserver.isAlive()) {
                viewTreeObserver.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: io.github.hongguo.backgroundplay.ListenMainUi.1
                    private boolean complete;

                    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                    public void onGlobalLayout() {
                        if (this.complete) {
                            return;
                        }
                        this.complete = true;
                        ViewTreeObserver viewTreeObserver2 = view.getViewTreeObserver();
                        if (viewTreeObserver2.isAlive()) {
                            viewTreeObserver2.removeOnGlobalLayoutListener(this);
                        }
                        if (ListenMainUi.listeningFragment(thisObject, contextResolver, method, method2) == null) {
                            return;
                        }
                        try {
                            View viewItemView = ListenMainUi.itemView(thisObject);
                            View viewFindViewWithTag = viewItemView == null ? null : viewItemView.findViewWithTag("VIDEO_VIEW_TAG");
                            if (viewFindViewWithTag == null || viewFindViewWithTag.getWidth() <= 0 || viewFindViewWithTag.getHeight() <= 0) {
                                return;
                            }
                            method4.invoke(thisObject, Integer.valueOf(viewFindViewWithTag.getWidth()), Integer.valueOf(viewFindViewWithTag.getHeight()), Integer.valueOf(viewFindViewWithTag.getBottom()));
                        } catch (ReflectiveOperationException | RuntimeException e) {
                            ListenMainUi.reportFailure("listen main UI fullscreen position unavailable", e);
                        }
                    }
                });
            }
            HookEntry.log("listen main UI video frame restored native inset=" + iIntValue);
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure("listen main UI native video frame inset unavailable", e);
        }
        return objProceed;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static View itemView(Object obj) throws ReflectiveOperationException {
        Class<?> superclass = obj.getClass();
        while (true) {
            View view = null;
            if (superclass == null) {
                return null;
            }
            try {
                Object obj2 = field(superclass, "itemView").get(obj);
                if (obj2 instanceof View) {
                    view = (View) obj2;
                }
                return view;
            } catch (NoSuchFieldException unused) {
                superclass = superclass.getSuperclass();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Object listeningFragment(Object obj, ContextResolver contextResolver, Method method, Method method2) {
        try {
            Object objController = contextResolver.controller(obj);
            Object objInvoke = objController == null ? null : method.invoke(objController, new Object[0]);
            if (objInvoke == null || !Boolean.TRUE.equals(method2.invoke(objInvoke, new Object[0]))) {
                return null;
            }
            return objInvoke;
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure("listen main UI context unavailable", e);
            return null;
        }
    }

    private static Method declared(Class<?> cls, String str, Class<?>... clsArr) throws NoSuchMethodException {
        Method declaredMethod = cls.getDeclaredMethod(str, clsArr);
        declaredMethod.setAccessible(true);
        return declaredMethod;
    }

    private static Method method(Class<?> cls, String str, Class<?>... clsArr) throws NoSuchMethodException {
        Method method = cls.getMethod(str, clsArr);
        method.setAccessible(true);
        return method;
    }

    private static Field field(Class<?> cls, String str) throws NoSuchFieldException {
        Field declaredField = cls.getDeclaredField(str);
        declaredField.setAccessible(true);
        return declaredField;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void reportFailure(String str, Throwable th) {
        if (REPORTED_FAILURE.compareAndSet(false, true)) {
            HookEntry.log(str, th);
        }
    }
}
