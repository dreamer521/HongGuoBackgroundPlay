package io.github.hongguo.backgroundplay;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenClearScreenParity {
    private static volatile Access ACCESS = null;
    private static final String CLEAR_ACTION = "com.dragon.read.component.shortvideo.impl.moredialog.action.a";
    private static final int CONTROL_ICON_ALPHA = 170;
    private static final int ENTER_CLEAR_SCREEN = 2130844584;
    private static final int EXIT_CLEAR_SCREEN = 2130844308;
    private static final int MORE = 2131830388;
    private static final Map<ImageView, OriginalButton> ORIGINAL_BUTTONS = Collections.synchronizedMap(new WeakHashMap());
    private static final AtomicBoolean REPORTED_CLICK = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();

    private ListenClearScreenParity() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        final Access access = new Access(classLoader);
        hookEntry.hook(access.click).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenClearScreenParity$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenClearScreenParity.lambda$install$0(access, chain);
            }
        });
        ACCESS = access;
        HookEntry.log("listen clear screen control hook installed");
    }

    static /* synthetic */ Object lambda$install$0(Access access, XposedInterface.Chain chain) throws Throwable {
        try {
            Binding bindingResolve = access.resolve(chain.getThisObject());
            if (bindingResolve == null || !bindingResolve.listening || bindingResolve.button == null) {
                return chain.proceed();
            }
            rememberOriginal(bindingResolve.button);
            boolean zIsActive = access.isActive(bindingResolve.controller);
            try {
                access.performAction.invoke(access.actionConstructor.newInstance(bindingResolve.controller), bindingResolve.button);
                boolean zIsActive2 = access.isActive(bindingResolve.controller);
                setButtonState(bindingResolve.button, zIsActive2);
                if (REPORTED_CLICK.compareAndSet(false, true)) {
                    HookEntry.log("listen clear screen: native state action invoked active=" + zIsActive2);
                }
                return null;
            } catch (Throwable th) {
                boolean active = access.readActive(bindingResolve.controller, zIsActive);
                if (active != zIsActive) {
                    setButtonState(bindingResolve.button, active);
                    reportFailure("listen clear screen action completed with host feedback error", th);
                    return null;
                }
                restoreOriginal(bindingResolve.button);
                reportFailure("listen clear screen action unavailable; keeping native More", th);
                return chain.proceed();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure("listen clear screen context unavailable", e);
            return chain.proceed();
        }
    }

    static void attach(View view, Object obj) {
        Access access = ACCESS;
        if (access == null || view == null) {
            return;
        }
        try {
            Binding bindingResolve = access.resolve(obj);
            if (bindingResolve != null && bindingResolve.listening && bindingResolve.button != null && view.findViewById(MORE) == bindingResolve.button) {
                rememberOriginal(bindingResolve.button);
                setButtonState(bindingResolve.button, access.isActive(bindingResolve.controller));
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            reportFailure("listen clear screen button styling unavailable", e);
        }
    }

    private static void rememberOriginal(ImageView imageView) {
        Map<ImageView, OriginalButton> map = ORIGINAL_BUTTONS;
        synchronized (map) {
            if (map.containsKey(imageView)) {
                return;
            }
            map.put(imageView, new OriginalButton(imageView.getDrawable(), imageView.getContentDescription(), imageView.getTooltipText(), imageView.getImportantForAccessibility(), imageView.getImageAlpha()));
        }
    }

    private static void setButtonState(ImageView imageView, boolean z) {
        imageView.setImageResource(z ? EXIT_CLEAR_SCREEN : ENTER_CLEAR_SCREEN);
        imageView.setImageAlpha(CONTROL_ICON_ALPHA);
        String str = z ? "退出清屏播放" : "清屏播放";
        imageView.setContentDescription(str);
        imageView.setTooltipText(str);
        imageView.setImportantForAccessibility(1);
    }

    private static void restoreOriginal(ImageView imageView) {
        OriginalButton originalButton;
        Map<ImageView, OriginalButton> map = ORIGINAL_BUTTONS;
        synchronized (map) {
            originalButton = map.get(imageView);
        }
        if (originalButton == null) {
            return;
        }
        imageView.setImageDrawable(originalButton.drawable);
        imageView.setContentDescription(originalButton.description);
        imageView.setTooltipText(originalButton.tooltip);
        imageView.setImportantForAccessibility(originalButton.importance);
        imageView.setImageAlpha(originalButton.imageAlpha);
    }

    private static void reportFailure(String str, Throwable th) {
        if (REPORTED_FAILURE.compareAndSet(false, true)) {
            HookEntry.log(str, th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Access {
        final Constructor<?> actionConstructor;
        final Method click;
        final Field contextController;
        final Field controlsView;
        final Method getController;
        final Method getFragment;
        final Method isClearScreen;
        final Method isListening;
        final Field listenerAgency;
        final Method performAction;
        final Field playerContext;

        Access(ClassLoader classLoader) throws ReflectiveOperationException {
            Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.impl.inject.view.h4", false, classLoader);
            Class<?> cls2 = Class.forName("com.dragon.read.component.shortvideo.impl.inject.view.f4", false, classLoader);
            Class<?> cls3 = Class.forName("fq4.c", false, classLoader);
            this.listenerAgency = field(cls, "a");
            this.controlsView = field(cls2, "o");
            Field field = field(cls3, "i");
            this.playerContext = field;
            Field field2 = field(field.getType(), "a");
            this.contextController = field2;
            Class<?> type = field2.getType();
            Method method = method(type, "n");
            this.getController = method;
            Method method2 = method(type, "i");
            this.getFragment = method2;
            Method method3 = method(method2.getReturnType(), "L7");
            this.isListening = method3;
            Class<?> returnType = method.getReturnType();
            Method method4 = method(returnType, "T");
            this.isClearScreen = method4;
            Method method5 = returnType.getMethod("H1", Boolean.TYPE);
            method5.setAccessible(true);
            Class<?> cls4 = Class.forName(ListenClearScreenParity.CLEAR_ACTION, false, classLoader);
            this.actionConstructor = cls4.getConstructor(returnType);
            Method method6 = cls4.getMethod("d", View.class);
            this.performAction = method6;
            Method declaredMethod = cls.getDeclaredMethod("f", new Class[0]);
            this.click = declaredMethod;
            declaredMethod.setAccessible(true);
            if (declaredMethod.getReturnType() != Void.TYPE || method3.getReturnType() != Boolean.TYPE || method4.getReturnType() != Boolean.TYPE || method5.getReturnType() != Void.TYPE || method6.getReturnType() != Void.TYPE) {
                throw new NoSuchMethodException("Unexpected native clear-screen contract");
            }
        }

        Binding resolve(Object obj) throws ReflectiveOperationException {
            Object obj2;
            Object obj3;
            if (obj == null || !this.listenerAgency.getDeclaringClass().isInstance(obj) || (obj2 = this.listenerAgency.get(obj)) == null) {
                return null;
            }
            Object obj4 = this.controlsView.get(obj2);
            Object obj5 = this.playerContext.get(obj2);
            if (!(obj4 instanceof ViewGroup) || obj5 == null || (obj3 = this.contextController.get(obj5)) == null) {
                return null;
            }
            Object objInvoke = this.getController.invoke(obj3, new Object[0]);
            Object objInvoke2 = this.getFragment.invoke(obj3, new Object[0]);
            if (objInvoke != null && objInvoke2 != null) {
                boolean zEquals = Boolean.TRUE.equals(this.isListening.invoke(objInvoke2, new Object[0]));
                View viewFindViewById = ((ViewGroup) obj4).findViewById(ListenClearScreenParity.MORE);
                return new Binding(objInvoke, viewFindViewById instanceof ImageView ? (ImageView) viewFindViewById : null, zEquals);
            }
            return null;
        }

        boolean isActive(Object obj) throws ReflectiveOperationException {
            return Boolean.TRUE.equals(this.isClearScreen.invoke(obj, new Object[0]));
        }

        boolean readActive(Object obj, boolean z) {
            try {
                return isActive(obj);
            } catch (ReflectiveOperationException | RuntimeException unused) {
                return z;
            }
        }

        private static Method method(Class<?> cls, String str) throws ReflectiveOperationException {
            Method method = cls.getMethod(str, new Class[0]);
            method.setAccessible(true);
            return method;
        }

        private static Field field(Class<?> cls, String str) throws ReflectiveOperationException {
            Field declaredField = cls.getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Binding {
        final ImageView button;
        final Object controller;
        final boolean listening;

        Binding(Object obj, ImageView imageView, boolean z) {
            this.controller = obj;
            this.button = imageView;
            this.listening = z;
        }
    }

    private static final class OriginalButton {
        final CharSequence description;
        final Drawable drawable;
        final int imageAlpha;
        final int importance;
        final CharSequence tooltip;

        OriginalButton(Drawable drawable, CharSequence charSequence, CharSequence charSequence2, int i, int i2) {
            this.drawable = drawable;
            this.description = charSequence;
            this.tooltip = charSequence2;
            this.importance = i;
            this.imageAlpha = i2;
        }
    }
}
