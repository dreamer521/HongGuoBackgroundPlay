package io.github.hongguo.backgroundplay;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenVideoPositionParity {
    private static final int EXTRA_BOTTOM_INSET_DP = 8;
    private static final String VIDEO_TAG = "VIDEO_VIEW_TAG";
    private static final Map<FrameLayout, Boolean> PENDING_REFRESHES = Collections.synchronizedMap(new WeakHashMap());
    private static final AtomicBoolean REPORTED_MARGIN = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();

    private ListenVideoPositionParity() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.impl.v2.view.holder.SingleVideoHolder", false, classLoader);
        Class<?> cls2 = Class.forName("r95.a", false, classLoader);
        Class<?> cls3 = Class.forName("r95.b0", false, classLoader);
        Class<?> cls4 = Class.forName("c95.f", false, classLoader);
        final Field field = field(cls2, "m");
        final Field field2 = field(cls2, "f");
        final Method method = field2.getType().getMethod("i", new Class[0]);
        final Method method2 = method.getReturnType().getMethod("L7", new Class[0]);
        final Method declaredMethod = Class.forName("y85.l", false, classLoader).getDeclaredMethod("c", Context.class);
        Method declaredMethod2 = cls.getDeclaredMethod("n4", new Class[0]);
        Method declaredMethod3 = cls3.getDeclaredMethod("N", cls4);
        final Method method3 = cls3.getMethod("T", Integer.TYPE, Integer.TYPE, Integer.TYPE);
        if (declaredMethod2.getReturnType() != Void.TYPE || declaredMethod3.getReturnType() != Void.TYPE || method2.getReturnType() != Boolean.TYPE || declaredMethod.getReturnType() != Integer.TYPE || method3.getReturnType() != Void.TYPE) {
            throw new NoSuchMethodException("Unexpected host video-position contract");
        }
        Method[] methodArr = {method, method2, declaredMethod, method3};
        for (int i = 0; i < 4; i++) {
            methodArr[i].setAccessible(true);
        }
        field.setAccessible(true);
        field2.setAccessible(true);
        declaredMethod2.setAccessible(true);
        declaredMethod3.setAccessible(true);
        hookEntry.hook(declaredMethod2).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenVideoPositionParity$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenVideoPositionParity.lambda$install$0(field2, method, method2, field, declaredMethod, method3, chain);
            }
        });
        hookEntry.hook(declaredMethod3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenVideoPositionParity$$ExternalSyntheticLambda1
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenVideoPositionParity.lambda$install$1(field2, method, method2, field, declaredMethod, method3, chain);
            }
        });
        HookEntry.log("listen video position hooks installed");
    }

    static /* synthetic */ Object lambda$install$0(Field field, Method method, Method method2, Field field2, Method method3, Method method4, XposedInterface.Chain chain) throws Throwable {
        FrameLayout frame;
        Object objProceed = chain.proceed();
        if (isListenHolder(chain.getThisObject(), field, method, method2) && (frame = getFrame(chain.getThisObject(), field2)) != null && restoreRegularInset(frame, method3)) {
            scheduleFullscreenRefresh(chain.getThisObject(), frame, method4, field, method, method2);
        }
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$1(Field field, Method method, Method method2, Field field2, Method method3, Method method4, XposedInterface.Chain chain) throws Throwable {
        FrameLayout frame;
        Object objProceed = chain.proceed();
        Object thisObject = chain.getThisObject();
        if (isListenHolder(thisObject, field, method, method2) && (frame = getFrame(thisObject, field2)) != null && restoreRegularInset(frame, method3)) {
            scheduleFullscreenRefresh(thisObject, frame, method4, field, method, method2);
        }
        return objProceed;
    }

    private static boolean isListenHolder(Object obj, Field field, Method method, Method method2) {
        if (obj == null) {
            return false;
        }
        try {
            Object obj2 = field.get(obj);
            Object objInvoke = obj2 == null ? null : method.invoke(obj2, new Object[0]);
            return objInvoke != null && Boolean.TRUE.equals(method2.invoke(objInvoke, new Object[0]));
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure("listen video position context unavailable", e);
            return false;
        }
    }

    private static FrameLayout getFrame(Object obj, Field field) {
        try {
            Object obj2 = field.get(obj);
            if (obj2 instanceof FrameLayout) {
                return (FrameLayout) obj2;
            }
            return null;
        } catch (IllegalAccessException | RuntimeException e) {
            reportFailure("listen video frame unavailable", e);
            return null;
        }
    }

    private static boolean restoreRegularInset(FrameLayout frameLayout, Method method) {
        ViewGroup.LayoutParams layoutParams = frameLayout.getLayoutParams();
        if (!(layoutParams instanceof ViewGroup.MarginLayoutParams)) {
            return false;
        }
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
        try {
            int iIntValue = ((Number) method.invoke(null, frameLayout.getContext())).intValue() + Math.round(frameLayout.getResources().getDisplayMetrics().density * 8.0f);
            int iRound = iIntValue - Math.round(frameLayout.getResources().getDisplayMetrics().density * 8.0f);
            if (marginLayoutParams.bottomMargin != 0 && marginLayoutParams.bottomMargin != iRound && marginLayoutParams.bottomMargin != iIntValue) {
                reportFailure("listen video position preserved unexpected host margin", null);
                return false;
            }
            if (marginLayoutParams.bottomMargin == iIntValue) {
                return false;
            }
            marginLayoutParams.bottomMargin = iIntValue;
            frameLayout.setLayoutParams(marginLayoutParams);
            if (REPORTED_MARGIN.compareAndSet(false, true)) {
                HookEntry.log("listen video frame restored to host inset plus 8dp=" + iIntValue);
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure("listen video native inset unavailable", e);
            return false;
        }
    }

    private static void scheduleFullscreenRefresh(final Object obj, final FrameLayout frameLayout, final Method method, final Field field, final Method method2, final Method method3) {
        Map<FrameLayout, Boolean> map = PENDING_REFRESHES;
        synchronized (map) {
            if (map.containsKey(frameLayout)) {
                return;
            }
            map.put(frameLayout, Boolean.TRUE);
            ViewTreeObserver viewTreeObserver = frameLayout.getViewTreeObserver();
            if (!viewTreeObserver.isAlive()) {
                synchronized (map) {
                    map.remove(frameLayout);
                }
                refreshFullscreen(obj, frameLayout, method, field, method2, method3);
            } else {
                viewTreeObserver.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: io.github.hongguo.backgroundplay.ListenVideoPositionParity.1
                    private boolean complete;

                    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                    public void onGlobalLayout() {
                        if (this.complete) {
                            return;
                        }
                        this.complete = true;
                        ViewTreeObserver viewTreeObserver2 = frameLayout.getViewTreeObserver();
                        if (viewTreeObserver2.isAlive()) {
                            viewTreeObserver2.removeOnGlobalLayoutListener(this);
                        }
                        synchronized (ListenVideoPositionParity.PENDING_REFRESHES) {
                            ListenVideoPositionParity.PENDING_REFRESHES.remove(frameLayout);
                        }
                        ListenVideoPositionParity.refreshFullscreen(obj, frameLayout, method, field, method2, method3);
                    }
                });
                frameLayout.requestLayout();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void refreshFullscreen(Object obj, FrameLayout frameLayout, Method method, Field field, Method method2, Method method3) {
        View viewFindViewWithTag;
        if (isListenHolder(obj, field, method2, method3)) {
            try {
                View viewItemView = itemView(obj);
                if (viewItemView != null && (viewFindViewWithTag = viewItemView.findViewWithTag(VIDEO_TAG)) != null && viewFindViewWithTag.getWidth() > 0 && viewFindViewWithTag.getHeight() > 0) {
                    method.invoke(obj, Integer.valueOf(viewFindViewWithTag.getWidth()), Integer.valueOf(viewFindViewWithTag.getHeight()), Integer.valueOf(viewFindViewWithTag.getBottom()));
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                reportFailure("listen fullscreen button position refresh unavailable", e);
            }
        }
    }

    private static View itemView(Object obj) throws ReflectiveOperationException {
        Class<?> superclass = obj.getClass();
        while (true) {
            View view = null;
            if (superclass == null) {
                return null;
            }
            try {
                Field declaredField = superclass.getDeclaredField("itemView");
                declaredField.setAccessible(true);
                Object obj2 = declaredField.get(obj);
                if (obj2 instanceof View) {
                    view = (View) obj2;
                }
                return view;
            } catch (NoSuchFieldException unused) {
                superclass = superclass.getSuperclass();
            }
        }
    }

    private static Field field(Class<?> cls, String str) throws ReflectiveOperationException {
        Field declaredField = cls.getDeclaredField(str);
        declaredField.setAccessible(true);
        return declaredField;
    }

    private static void reportFailure(String str, Throwable th) {
        if (REPORTED_FAILURE.compareAndSet(false, true)) {
            HookEntry.log(str, th);
        }
    }
}
