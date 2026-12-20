package io.github.hongguo.backgroundplay;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import io.github.libxposed.api.XposedInterface;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenQuickEntry {
    private static final String BUTTON_TAG = "hongguo.backgroundplay.listen.quick.entry";
    private static final int LISTEN_ICON = 2130844751;
    private static final AtomicBoolean REPORTED_VISIBLE = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();

    private ListenQuickEntry() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        final Access access = new Access(classLoader);
        Method[] methodArr = {access.panel.getDeclaredMethod("n", new Class[0]), access.panel.getDeclaredMethod("F", new Class[0]), access.panel.getDeclaredMethod("setViewInjectDepend", access.injectContext), access.panel.getDeclaredMethod("setSeriesController", access.controller.getType()), access.panel.getDeclaredMethod("setVideoData", access.video.getType()), access.panel.getDeclaredMethod("setVideoDetailModel", access.detail.getType()), access.panel.getDeclaredMethod("setSaasVideoDetailModel", access.detail.getType()), access.panel.getDeclaredMethod("G", Class.forName("is4.h", false, classLoader), Class.forName("ou4.d", false, classLoader), Integer.TYPE, Class.forName("com.dragon.read.component.shortvideo.data.ugc.AlbumDetailModel", false, classLoader))};
        for (int i = 0; i < 8; i++) {
            Method method = methodArr[i];
            method.setAccessible(true);
            hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenQuickEntry$$ExternalSyntheticLambda0
                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                    return ListenQuickEntry.lambda$install$0(access, chain);
                }
            });
            hookEntry.deoptimize(method);
        }
        HookEntry.log("listen quick entry hooks installed");
    }

    static /* synthetic */ Object lambda$install$0(Access access, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        try {
            access.update(chain.getThisObject());
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure("listen quick entry update unavailable", e);
        }
        return objProceed;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void reportFailure(String str, Throwable th) {
        if (REPORTED_FAILURE.compareAndSet(false, true)) {
            HookEntry.log(str, th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Access {
        final Field contentType;
        final Field controller;
        final Field detail;
        final Method fragmentArguments;
        final Method getData;
        final Method getFragment;
        final Method getPlayback;
        final Class<?> injectContext;
        final Method isListening;
        final Constructor<?> nativeAction;
        final Class<?> panel;
        final Method prepareAction;
        final Field row;
        final Method runAction;
        final Field seriesId;
        final Method supportsListen;
        final Field video;
        final Field videoId;

        Access(ClassLoader classLoader) throws ReflectiveOperationException {
            Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.impl.infopanel.ShortSeriesInfoPanelV2", false, classLoader);
            this.panel = cls;
            this.injectContext = Class.forName("bq4.a", false, classLoader);
            Field field = field(cls, "c");
            this.controller = field;
            Field field2 = field(cls, "y");
            this.row = field2;
            Field field3 = field(cls, "e");
            this.video = field3;
            Field field4 = field(cls, "h");
            this.detail = field4;
            this.contentType = field(field3.getType(), "contentType");
            this.seriesId = field(field3.getType(), "seriesId");
            this.videoId = field(field3.getType(), "vid");
            Class<?> type = field.getType();
            Method method = type.getMethod("i", new Class[0]);
            this.getFragment = method;
            Method method2 = method.getReturnType().getMethod("L7", new Class[0]);
            this.isListening = method2;
            Method method3 = Class.forName("androidx.fragment.app.Fragment", false, classLoader).getMethod("getArguments", new Class[0]);
            this.fragmentArguments = method3;
            Method method4 = type.getMethod("n", new Class[0]);
            this.getPlayback = method4;
            Method method5 = type.getMethod("a", new Class[0]);
            this.getData = method5;
            Method method6 = Class.forName("com.dragon.read.component.shortvideo.impl.listenmode.p", false, classLoader).getMethod("d", field3.getType(), field4.getType());
            this.supportsListen = method6;
            Class<?> cls2 = Class.forName("com.dragon.read.component.shortvideo.impl.moredialog.action.n", false, classLoader);
            this.nativeAction = cls2.getConstructor(method4.getReturnType(), method5.getReturnType(), Class.forName("wr4.i", false, classLoader));
            Method method7 = cls2.getMethod("d", View.class);
            this.prepareAction = method7;
            Method method8 = cls2.getMethod("a", new Class[0]);
            this.runAction = method8;
            if (field2.getType() != LinearLayout.class || method2.getReturnType() != Boolean.TYPE || method6.getReturnType() != Boolean.TYPE || method7.getReturnType() != Void.TYPE || method8.getReturnType() != Void.TYPE) {
                throw new NoSuchMethodException("Unexpected native listen quick-entry contract");
            }
            Method[] methodArr = {method, method2, method4, method5, method6, method7, method8, method3};
            for (int i = 0; i < 8; i++) {
                methodArr[i].setAccessible(true);
            }
        }

        boolean eligible(Object obj) throws ReflectiveOperationException {
            Object objInvoke;
            Object obj2;
            Bundle bundle;
            Object obj3 = this.controller.get(obj);
            if (obj3 == null || this.getPlayback.invoke(obj3, new Object[0]) == null || this.getData.invoke(obj3, new Object[0]) == null || (objInvoke = this.getFragment.invoke(obj3, new Object[0])) == null || Boolean.TRUE.equals(this.isListening.invoke(objInvoke, new Object[0]))) {
                return false;
            }
            if ((this.fragmentArguments.getDeclaringClass().isInstance(objInvoke) && (bundle = (Bundle) this.fragmentArguments.invoke(objInvoke, new Object[0])) != null && bundle.getBoolean("is_listen_mode", false)) || (obj2 = this.video.get(obj)) == null) {
                return false;
            }
            if (Boolean.TRUE.equals(this.supportsListen.invoke(null, obj2, this.detail.get(obj)))) {
                return true;
            }
            Object obj4 = this.contentType.get(obj2);
            String strName = obj4 instanceof Enum ? ((Enum) obj4).name() : "";
            return ("ShortSeriesPlay".equals(strName) || "MotionComic".equals(strName)) && nonEmpty(this.seriesId.get(obj2)) && nonEmpty(this.videoId.get(obj2));
        }

        void update(Object obj) throws ReflectiveOperationException {
            LinearLayout linearLayout = (LinearLayout) this.row.get(obj);
            if (linearLayout == null) {
                return;
            }
            TextView textView = (TextView) linearLayout.findViewWithTag(ListenQuickEntry.BUTTON_TAG);
            boolean zEligible = eligible(obj);
            if (textView != null || zEligible) {
                if (textView == null) {
                    textView = new TextView(linearLayout.getContext());
                    textView.setTag(ListenQuickEntry.BUTTON_TAG);
                    textView.setText("听视频");
                    textView.setTextSize(14.0f);
                    textView.setTextColor(-1);
                    textView.setGravity(17);
                    textView.setIncludeFontPadding(false);
                    textView.setSingleLine(true);
                    textView.setMinHeight(ListenQuickEntry.dp(linearLayout, 32));
                    textView.setPadding(ListenQuickEntry.dp(linearLayout, 10), ListenQuickEntry.dp(linearLayout, 6), ListenQuickEntry.dp(linearLayout, 10), ListenQuickEntry.dp(linearLayout, 6));
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setColor(855638016);
                    gradientDrawable.setCornerRadius(ListenQuickEntry.dp(linearLayout, 8));
                    textView.setBackground(gradientDrawable);
                    Drawable drawableMutate = linearLayout.getResources().getDrawable(ListenQuickEntry.LISTEN_ICON, linearLayout.getContext().getTheme()).mutate();
                    drawableMutate.setTint(-1);
                    drawableMutate.setBounds(0, 0, ListenQuickEntry.dp(linearLayout, 16), ListenQuickEntry.dp(linearLayout, 16));
                    textView.setCompoundDrawablesRelative(drawableMutate, null, null, null);
                    textView.setCompoundDrawablePadding(ListenQuickEntry.dp(linearLayout, 4));
                    textView.setContentDescription("听视频，支持后台播放");
                    textView.setTooltipText("听视频");
                    textView.setImportantForAccessibility(1);
                    final WeakReference weakReference = new WeakReference(obj);
                    textView.setOnClickListener(new View.OnClickListener() { // from class: io.github.hongguo.backgroundplay.ListenQuickEntry.Access.1
                        private long lastClick;

                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            Object obj2;
                            long jElapsedRealtime = SystemClock.elapsedRealtime();
                            if (jElapsedRealtime - this.lastClick >= 800 && (obj2 = weakReference.get()) != null) {
                                try {
                                    if (Access.this.eligible(obj2)) {
                                        Object obj3 = Access.this.controller.get(obj2);
                                        Object objInvoke = Access.this.getPlayback.invoke(obj3, new Object[0]);
                                        Object objInvoke2 = Access.this.getData.invoke(obj3, new Object[0]);
                                        if (objInvoke != null && objInvoke2 != null) {
                                            Object objNewInstance = Access.this.nativeAction.newInstance(objInvoke, objInvoke2, obj3);
                                            this.lastClick = jElapsedRealtime;
                                            Access.this.prepareAction.invoke(objNewInstance, view);
                                            Access.this.runAction.invoke(objNewInstance, new Object[0]);
                                            HookEntry.log("listen quick entry native route invoked");
                                        }
                                    }
                                } catch (ReflectiveOperationException | RuntimeException e) {
                                    ListenQuickEntry.reportFailure("listen quick entry native route failed", e);
                                }
                            }
                        }
                    });
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
                    layoutParams.gravity = 16;
                    layoutParams.setMarginEnd(ListenQuickEntry.dp(linearLayout, 8));
                    linearLayout.addView(textView, Math.min(1, linearLayout.getChildCount()), layoutParams);
                }
                textView.setVisibility(zEligible ? 0 : 8);
                if (zEligible && ListenQuickEntry.REPORTED_VISIBLE.compareAndSet(false, true)) {
                    HookEntry.log("listen quick entry added beside native danmaku button");
                }
            }
        }

        private static Field field(Class<?> cls, String str) throws ReflectiveOperationException {
            Field declaredField = cls.getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField;
        }

        private static boolean nonEmpty(Object obj) {
            return (obj instanceof String) && !((String) obj).isEmpty();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dp(View view, int i) {
        return Math.round(i * view.getResources().getDisplayMetrics().density);
    }
}
