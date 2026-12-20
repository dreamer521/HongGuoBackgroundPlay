package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ListenSmallWindowParity {
    private static final String MORE = "com.dragon.read.component.shortvideo.ssbiz.panel.more.";
    private static final AtomicBoolean REPORTED_INSERTION = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();
    private static final ThreadLocal<Boolean> ASSEMBLING_PLAYBACK = new ThreadLocal<>();

    private ListenSmallWindowParity() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        final Access access = new Access(classLoader);
        hookEntry.hook(access.assemble).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenSmallWindowParity$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenSmallWindowParity.lambda$install$0(access, chain);
            }
        });
        HookEntry.log("listen native floating-window menu hook installed");
        ListenSmallWindowLifecycle.install(hookEntry, classLoader);
    }

    static /* synthetic */ Object lambda$install$0(Access access, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        Boolean bool = Boolean.TRUE;
        ThreadLocal<Boolean> threadLocal = ASSEMBLING_PLAYBACK;
        if (bool.equals(threadLocal.get())) {
            return objProceed;
        }
        List args = chain.getArgs();
        if (!args.isEmpty() && access.videoContext.isInstance(args.get(0)) && access.uiState.isInstance(objProceed)) {
            try {
                Object obj = args.get(0);
                if (access.listening.getBoolean(obj) && !"REPORT_ONLY".equals(String.valueOf(access.route.get(obj)))) {
                    Object thisObject = chain.getThisObject();
                    Object objPlaybackContext = access.playbackContext(obj);
                    threadLocal.set(Boolean.TRUE);
                    try {
                        Object objInvoke = access.assemble.invoke(thisObject, objPlaybackContext);
                        threadLocal.remove();
                        Object objWithNativeWindow = access.withNativeWindow(objProceed, objInvoke);
                        if (objWithNativeWindow != objProceed && REPORTED_INSERTION.compareAndSet(false, true)) {
                            HookEntry.log("listen menu reuses the host floating-window item");
                        }
                        return objWithNativeWindow;
                    } catch (Throwable th) {
                        ASSEMBLING_PLAYBACK.remove();
                        throw th;
                    }
                }
                return objProceed;
            } catch (ReflectiveOperationException | RuntimeException e) {
                if (REPORTED_FAILURE.compareAndSet(false, true)) {
                    HookEntry.log("listen native floating-window option unavailable", e);
                }
            }
        }
        return objProceed;
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Access {
        final Method assemble;
        final Field channels;
        final Constructor<?> contextConstructor;
        final Field[] contextFields;
        final Object floatingKey;
        final Method getKey;
        final Field[] groups;
        final Class<?> item;
        final Field layout;
        final Field listening;
        final Field route;
        final Constructor<?> stateConstructor;
        final Class<?> uiState;
        final Class<?> videoContext;

        Access(ClassLoader classLoader) throws ReflectiveOperationException {
            Class<?> cls = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.a", false, classLoader);
            Class<?> cls2 = Class.forName("zc5.m", false, classLoader);
            this.videoContext = cls2;
            Class<?> cls3 = Class.forName("zc5.l", false, classLoader);
            this.uiState = cls3;
            Class<?> cls4 = Class.forName("zc5.d", false, classLoader);
            this.item = cls4;
            Class<?> cls5 = Class.forName("com.dragon.read.component.shortvideo.ssbiz.panel.more.state.MoreItemKey", false, classLoader);
            Class<?> cls6 = Class.forName("zc5.j", false, classLoader);
            Method method = method(cls, "c", cls2);
            this.assemble = method;
            Method method2 = method(cls4, "c", new Class[0]);
            this.getKey = method2;
            Field field = field(cls2, "f");
            this.listening = field;
            Field field2 = field(cls2, "c");
            this.route = field2;
            Field[] fieldArr = {field(cls2, "a"), field(cls2, "b"), field2, field(cls2, "d"), field(cls2, "e"), field, field(cls2, "g"), field(cls2, "h"), field(cls2, "i"), field(cls2, "j")};
            this.contextFields = fieldArr;
            this.groups = new Field[]{field(cls3, "b"), field(cls3, "c"), field(cls3, "d"), field(cls3, "e")};
            this.channels = field(cls3, "a");
            this.layout = field(cls3, "f");
            this.floatingKey = Enum.valueOf(cls5.asSubclass(Enum.class), "FLOATING_WINDOW");
            this.contextConstructor = cls2.getConstructor(String.class, String.class, field2.getType(), Boolean.TYPE, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE);
            this.stateConstructor = cls3.getConstructor(List.class, List.class, List.class, List.class, List.class, cls6);
            if (method.getReturnType() != cls3 || method2.getReturnType() != cls5 || field.getType() != Boolean.TYPE || fieldArr[5].getType() != Boolean.TYPE) {
                throw new NoSuchMethodException("Unexpected native floating-window menu contract");
            }
        }

        Object playbackContext(Object obj) throws ReflectiveOperationException {
            Object[] objArr = new Object[this.contextFields.length];
            int i = 0;
            while (true) {
                Field[] fieldArr = this.contextFields;
                if (i < fieldArr.length) {
                    objArr[i] = fieldArr[i].get(obj);
                    i++;
                } else {
                    objArr[5] = Boolean.FALSE;
                    return this.contextConstructor.newInstance(objArr);
                }
            }
        }

        Object withNativeWindow(Object obj, Object obj2) throws ReflectiveOperationException {
            if (!this.uiState.isInstance(obj2)) {
                return obj;
            }
            int i = -1;
            int i2 = 0;
            Object obj3 = null;
            int i3 = -1;
            while (true) {
                Field[] fieldArr = this.groups;
                if (i2 >= fieldArr.length) {
                    break;
                }
                Object obj4 = fieldArr[i2].get(obj2);
                if (!(obj4 instanceof List)) {
                    throw new IllegalStateException("Host playback menu group is not a List");
                }
                List list = (List) obj4;
                for (int i4 = 0; i4 < list.size(); i4++) {
                    Object obj5 = list.get(i4);
                    if (!this.item.isInstance(obj5)) {
                        throw new IllegalStateException("Unexpected host playback menu item");
                    }
                    if (this.floatingKey.equals(this.getKey.invoke(obj5, new Object[0]))) {
                        i = i2;
                        i3 = i4;
                        obj3 = obj5;
                        break;
                    }
                }
                if (obj3 != null) {
                    break;
                }
                i2++;
            }
            if (obj3 == null) {
                return obj;
            }
            ArrayList arrayList = new ArrayList();
            for (Field field : this.groups) {
                Object obj6 = field.get(obj);
                if (!(obj6 instanceof List)) {
                    throw new IllegalStateException("Host listening menu group is not a List");
                }
                ArrayList arrayList2 = new ArrayList((List) obj6);
                for (Object obj7 : arrayList2) {
                    if (!this.item.isInstance(obj7)) {
                        throw new IllegalStateException("Unexpected host listening menu item");
                    }
                    if (this.floatingKey.equals(this.getKey.invoke(obj7, new Object[0]))) {
                        return obj;
                    }
                }
                arrayList.add(arrayList2);
            }
            List list2 = (List) arrayList.get(i);
            list2.add(Math.min(i3, list2.size()), obj3);
            return this.stateConstructor.newInstance(this.channels.get(obj), arrayList.get(0), arrayList.get(1), arrayList.get(2), arrayList.get(3), this.layout.get(obj));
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
