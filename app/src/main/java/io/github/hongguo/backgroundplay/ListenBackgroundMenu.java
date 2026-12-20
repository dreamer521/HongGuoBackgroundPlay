package io.github.hongguo.backgroundplay;

import android.content.Context;
import io.github.libxposed.api.XposedInterface;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenBackgroundMenu {
    private static final String MORE = "com.dragon.read.component.shortvideo.ssbiz.panel.more.";
    private static final List<WeakReference<Object>> MODULE_SOURCES = new ArrayList();
    private static final AtomicBoolean REPORTED_INSERTION = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_TIMER_ROUTE = new AtomicBoolean();

    private ListenBackgroundMenu() {
    }

    static void install(HookEntry hookEntry, final ClassLoader classLoader, Context context) throws ReflectiveOperationException {
        final Access access = new Access(classLoader);
        Context applicationContext = context.getApplicationContext();
        final Context resolvedContext = applicationContext != null ? applicationContext : context;
        hookEntry.hook(access.assemble).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenBackgroundMenu$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenBackgroundMenu.lambda$install$0(access, chain);
            }
        });
        hookEntry.hook(access.displayText).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenBackgroundMenu$$ExternalSyntheticLambda1
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenBackgroundMenu.lambda$install$1(access, chain);
            }
        });
        hookEntry.hook(access.openSecondary).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenBackgroundMenu$$ExternalSyntheticLambda2
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenBackgroundMenu.lambda$install$2(access, classLoader, chain);
            }
        });
        hookEntry.hook(access.dispatch).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenBackgroundMenu$$ExternalSyntheticLambda3
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenBackgroundMenu.lambda$install$3(access, resolvedContext, chain);
            }
        });
        HookEntry.log("listen native background-play menu hooks installed");
    }

    static /* synthetic */ Object lambda$install$0(Access access, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        List args = chain.getArgs();
        if (!args.isEmpty() && args.get(0) != null && access.uiState.isInstance(objProceed)) {
            try {
                Object obj = args.get(0);
                if (access.listening.getBoolean(obj) && !"REPORT_ONLY".equals(String.valueOf(access.route.get(obj)))) {
                    Object objWithModuleSwitch = access.withModuleSwitch(objProceed);
                    if (REPORTED_INSERTION.compareAndSet(false, true)) {
                        HookEntry.log("listen menu background-play switch inserted");
                    }
                    return objWithModuleSwitch;
                }
                return objProceed;
            } catch (ReflectiveOperationException | RuntimeException e) {
                reportFailure("listen menu switch insertion unavailable", e);
            }
        }
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$1(Access access, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        List args = chain.getArgs();
        if (!args.isEmpty() && access.item.isInstance(args.get(0))) {
            try {
                return marked(access.source.get(args.get(0))) ? "后台播放" : objProceed;
            } catch (IllegalAccessException | RuntimeException e) {
                reportFailure("listen menu switch title unavailable", e);
            }
        }
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$2(Access access, ClassLoader classLoader, XposedInterface.Chain chain) throws Throwable {
        List args = chain.getArgs();
        if (args.isEmpty() || args.get(0) != access.scheduledStopDialog) {
            return chain.proceed();
        }
        try {
            if (!ListenTimerParity.openNativeListenTimer(classLoader)) {
                return chain.proceed();
            }
            try {
                access.closePanel.invoke(chain.getThisObject(), access.closeAfterAction);
            } catch (ReflectiveOperationException | RuntimeException e) {
                reportFailure("listen menu close after timer open unavailable", e);
            }
            if (!REPORTED_TIMER_ROUTE.compareAndSet(false, true)) {
                return null;
            }
            HookEntry.log("listen menu timer routed to native listen timer");
            return null;
        } catch (ReflectiveOperationException | RuntimeException e2) {
            reportFailure("listen menu native timer unavailable", e2);
            return chain.proceed();
        }
    }

    static /* synthetic */ Object lambda$install$3(Access access, Context context, XposedInterface.Chain chain) throws Throwable {
        List args = chain.getArgs();
        if (args.isEmpty() || !access.switchEvent.isInstance(args.get(0))) {
            return chain.proceed();
        }
        try {
            Object obj = access.stateFlow.get(chain.getThisObject());
            if (!access.containsModuleSwitch(obj == null ? null : access.getValue.invoke(obj, new Object[0]))) {
                return chain.proceed();
            }
            try {
                boolean z = access.eventValue.getBoolean(args.get(0));
                HookEntry.setBackgroundPlaybackEnabled(context, z);
                access.update.invoke(chain.getThisObject(), access.switchKey, Boolean.valueOf(HookEntry.isBackgroundPlaybackEnabled()));
                HookEntry.log("listen menu background-play switch enabled=" + z);
            } catch (ReflectiveOperationException | RuntimeException e) {
                reportFailure("listen menu switch could not be applied", e);
            }
            return null;
        } catch (ReflectiveOperationException | RuntimeException e2) {
            reportFailure("listen menu switch context unavailable", e2);
            return chain.proceed();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void mark(Object obj) {
        List<WeakReference<Object>> list = MODULE_SOURCES;
        synchronized (list) {
            pruneSources();
            list.add(new WeakReference<>(obj));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean marked(Object obj) {
        boolean z = false;
        if (obj == null) {
            return false;
        }
        List<WeakReference<Object>> list = MODULE_SOURCES;
        synchronized (list) {
            Iterator<WeakReference<Object>> it = list.iterator();
            while (it.hasNext()) {
                Object obj2 = it.next().get();
                if (obj2 == null) {
                    it.remove();
                } else if (obj2 == obj) {
                    z = true;
                }
            }
        }
        return z;
    }

    private static void pruneSources() {
        Iterator<WeakReference<Object>> it = MODULE_SOURCES.iterator();
        while (it.hasNext()) {
            if (it.next().get() == null) {
                it.remove();
            }
        }
    }

    private static void reportFailure(String str, Throwable th) {
        if (REPORTED_FAILURE.compareAndSet(false, true)) {
            HookEntry.log(str, th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Access {
        final Method assemble;
        final Field channels;
        final Object closeAfterAction;
        final Method closePanel;
        final Method dispatch;
        final Method displayText;
        final Field eventValue;
        final Method getKey;
        final Method getValue;
        final Class<?> item;
        final Constructor<?> itemConstructor;
        final Field[] itemGroups;
        final Field layout;
        final Field listening;
        final Method openSecondary;
        final Field route;
        final Object scheduledStopDialog;
        final Object scheduledStopKey;
        final Field source;
        final Constructor<?> sourceConstructor;
        final Constructor<?> stateConstructor;
        final Field stateFlow;
        final Class<?> switchEvent;
        final Object switchKey;
        final Class<?> uiState;
        final Method update;

        Access(ClassLoader classLoader) throws ReflectiveOperationException {
            Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.a", false, classLoader);
            Class<?> cls2 = Class.forName("zc5.m", false, classLoader);
            Class<?> cls3 = Class.forName("zc5.l", false, classLoader);
            this.uiState = cls3;
            Class<?> cls4 = Class.forName("zc5.d", false, classLoader);
            this.item = cls4;
            Class<?> cls5 = Class.forName("zc5.f", false, classLoader);
            Class<?> cls6 = Class.forName("zc5.f$a", false, classLoader);
            Class<?> cls7 = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.state.MoreItemKey", false, classLoader);
            Class<?> cls8 = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.state.MorePanelDislikeScene", false, classLoader);
            Class<?> cls9 = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.b0", false, classLoader);
            Class<?> cls10 = Class.forName("zc5.b", false, classLoader);
            Class<?> cls11 = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.state.MorePanelSecondaryDialog", false, classLoader);
            Class<?> cls12 = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.state.MorePanelCloseReason", false, classLoader);
            Class<?> cls13 = Class.forName("zc5.j", false, classLoader);
            Class<?> cls14 = Class.forName("androidx.compose.runtime.Composer", false, classLoader);
            Class<?> cls15 = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.ui.u", false, classLoader);
            Class<?> cls16 = Class.forName("zc5.b$c0", false, classLoader);
            this.switchEvent = cls16;
            this.switchKey = Enum.valueOf(cls7.asSubclass(Enum.class), "SUPPORT_LISTEN_EXIT");
            this.scheduledStopKey = Enum.valueOf(cls7.asSubclass(Enum.class), "SCHEDULED_STOP");
            Method method = method(cls, "c", cls2);
            this.assemble = method;
            Method method2 = method(cls15, "a", cls4, Boolean.TYPE, cls14, Integer.TYPE);
            this.displayText = method2;
            Method method3 = method(cls9, "e", cls10);
            this.dispatch = method3;
            this.openSecondary = method(cls9, "f", cls11);
            this.closePanel = method(cls9, "a", cls12);
            this.scheduledStopDialog = Enum.valueOf(cls11.asSubclass(Enum.class), "SCHEDULED_STOP");
            this.closeAfterAction = Enum.valueOf(cls12.asSubclass(Enum.class), "ITEM_CLICKED");
            Method method4 = method(cls9, "c", cls7, Boolean.TYPE);
            this.update = method4;
            this.stateFlow = field(cls9, "d");
            Method method5 = Class.forName("kotlinx.coroutines.flow.StateFlow", false, classLoader).getMethod("getValue", new Class[0]);
            this.getValue = method5;
            method5.setAccessible(true);
            Method method6 = method(cls4, "c", new Class[0]);
            this.getKey = method6;
            Field field = field(cls2, "f");
            this.listening = field;
            this.route = field(cls2, "c");
            Field field2 = field(cls4, "a");
            this.source = field2;
            Field field3 = field(cls16, "a");
            this.eventValue = field3;
            this.channels = field(cls3, "a");
            this.layout = field(cls3, "f");
            this.itemGroups = new Field[]{field(cls3, "b"), field(cls3, "c"), field(cls3, "d"), field(cls3, "e")};
            this.sourceConstructor = cls6.getConstructor(cls7);
            this.itemConstructor = cls4.getConstructor(cls5, Boolean.TYPE, Boolean.TYPE, cls8, Boolean.TYPE, List.class, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE, String.class, Boolean.TYPE);
            this.stateConstructor = cls3.getConstructor(List.class, List.class, List.class, List.class, List.class, cls13);
            if (method.getReturnType() != cls3 || method2.getReturnType() != String.class || method3.getReturnType() != Void.TYPE || method4.getReturnType() != Void.TYPE || field.getType() != Boolean.TYPE || field3.getType() != Boolean.TYPE || method6.getReturnType() != cls7 || field2.getType() != cls5) {
                throw new NoSuchMethodException("Unexpected listen background-menu contract");
            }
        }

        Object withModuleSwitch(Object obj) throws ReflectiveOperationException {
            ArrayList arrayList = new ArrayList();
            boolean z = false;
            for (Field field : this.itemGroups) {
                Object obj2 = field.get(obj);
                if (!(obj2 instanceof List)) {
                    throw new IllegalStateException("Native menu items are not a List");
                }
                ArrayList arrayList2 = new ArrayList();
                for (Object obj3 : (List) obj2) {
                    if (!this.item.isInstance(obj3)) {
                        throw new IllegalStateException("Unexpected native menu item");
                    }
                    Object objInvoke = this.getKey.invoke(obj3, new Object[0]);
                    if (this.scheduledStopKey.equals(objInvoke)) {
                        z = true;
                    }
                    if (!this.switchKey.equals(objInvoke)) {
                        arrayList2.add(obj3);
                    }
                }
                arrayList.add(arrayList2);
            }
            if (!z) {
                ((List) arrayList.get(0)).add(this.itemConstructor.newInstance(this.sourceConstructor.newInstance(this.scheduledStopKey), true, false, null, false, Collections.emptyList(), false, false, false, "", false));
            }
            Object objNewInstance = this.sourceConstructor.newInstance(this.switchKey);
            ((List) arrayList.get(0)).add(this.itemConstructor.newInstance(objNewInstance, Boolean.TRUE, false, null, Boolean.valueOf(HookEntry.isBackgroundPlaybackEnabled()), Collections.emptyList(), false, false, false, "", false));
            Object objNewInstance2 = this.stateConstructor.newInstance(this.channels.get(obj), arrayList.get(0), arrayList.get(1), arrayList.get(2), arrayList.get(3), this.layout.get(obj));
            ListenBackgroundMenu.mark(objNewInstance);
            return objNewInstance2;
        }

        boolean containsModuleSwitch(Object obj) throws ReflectiveOperationException {
            if (!this.uiState.isInstance(obj)) {
                return false;
            }
            for (Field field : this.itemGroups) {
                Object obj2 = field.get(obj);
                if (obj2 instanceof List) {
                    for (Object obj3 : (List) obj2) {
                        if (this.item.isInstance(obj3) && ListenBackgroundMenu.marked(this.source.get(obj3))) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }

        private static Method method(Class<?> cls, String str, Class<?>... clsArr) throws NoSuchMethodException {
            Method declaredMethod = cls.getDeclaredMethod(str, clsArr);
            declaredMethod.setAccessible(true);
            return declaredMethod;
        }

        private static Field field(Class<?> cls, String str) throws NoSuchFieldException {
            Field declaredField = cls.getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField;
        }
    }
}
