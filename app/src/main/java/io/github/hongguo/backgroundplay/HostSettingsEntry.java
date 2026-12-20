package io.github.hongguo.backgroundplay;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import io.github.libxposed.api.XposedInterface;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes.dex */
final class HostSettingsEntry {
    private static final String KEY = "hongguo_module_settings";
    private static final String LABEL = "红果模块设置";
    private static final String PACKAGE = "com.phoenix.read";
    private static final String PREFIX = "com.dragon.read.component.biz.impl.mine.settings.";
    private static final String[] ACTIVITIES = {"com.dragon.read.component.biz.impl.mine.settings.SettingsActivity", "com.dragon.read.component.biz.impl.mine.settings.KmpRootSettingsActivity", "com.dragon.read.component.biz.impl.mine.settings.KmpSettingsActivity"};
    private static final Map<Object, RowBinding> ROWS = new WeakHashMap();
    private static final Map<TextView, HeaderBinding> HEADERS = new WeakHashMap();
    private static final List<GeneratedList> LISTS = new ArrayList();
    private static final AtomicBoolean REPORTED_FAILURE = new AtomicBoolean();
    private static volatile WeakReference<Activity> currentSettings = new WeakReference<>(null);

    private HostSettingsEntry() {
    }

    static boolean isSupportedHost(Context context) {
        if (context != null && HostTargets.isSupported(context.getPackageName())) {
            String packageName = context.getPackageName();
            try {
                PackageInfo packageInfo = context.getPackageManager().getPackageInfo(packageName, 0);
                return HostTargets.isSupportedVersion(packageName, Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode);
            } catch (PackageManager.NameNotFoundException | RuntimeException unused) {
            }
        }
        return false;
    }

    static void install(final HookEntry hookEntry, final ClassLoader classLoader, Context context) throws ReflectiveOperationException {
        if (!isSupportedHost(context)) {
            HookEntry.log("native settings entry skipped: unsupported host contract");
            return;
        }
        if (HostTargets.isShared(context.getPackageName())) {
            installSharedEntry(hookEntry, classLoader, context);
            return;
        }
        for (String str : ACTIVITIES) {
            try {
                Class<?> cls = Class.forName(str, false, classLoader);
                Method declaredMethod = cls.getDeclaredMethod("onCreate", Bundle.class);
                Method declaredMethod2 = cls.getDeclaredMethod("onResume", new Class[0]);
                Method declaredMethod3 = cls.getDeclaredMethod("onDestroy", new Class[0]);
                hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda0
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return HostSettingsEntry.lambda$install$0(hookEntry, classLoader, chain);
                    }
                });
                hookEntry.hook(declaredMethod2).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda1
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return HostSettingsEntry.lambda$install$1(hookEntry, classLoader, chain);
                    }
                });
                hookEntry.hook(declaredMethod3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda2
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return HostSettingsEntry.lambda$install$2(chain);
                    }
                });
            } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                HookEntry.log("native legacy settings entry unavailable=" + str, e);
            }
        }
        try {
            installKmpRow(hookEntry, classLoader);
        } catch (LinkageError | ReflectiveOperationException | RuntimeException e2) {
            HookEntry.log("native KMP settings entry unavailable", e2);
        }
        HookEntry.log("native module settings entry hooks installed host=74332");
    }

    static /* synthetic */ Object lambda$install$0(HookEntry hookEntry, ClassLoader classLoader, XposedInterface.Chain chain) throws Throwable {
        Activity activity = (Activity) chain.getThisObject();
        if (isSettings(activity)) {
            currentSettings = new WeakReference<>(activity);
        }
        Object objProceed = chain.proceed();
        attachNativeHeader(activity, hookEntry, classLoader);
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$1(HookEntry hookEntry, ClassLoader classLoader, XposedInterface.Chain chain) throws Throwable {
        Activity activity = (Activity) chain.getThisObject();
        if (isSettings(activity)) {
            currentSettings = new WeakReference<>(activity);
        }
        Object objProceed = chain.proceed();
        attachNativeHeader(activity, hookEntry, classLoader);
        return objProceed;
    }

    static /* synthetic */ Object lambda$install$2(XposedInterface.Chain chain) throws Throwable {
        Activity activity = (Activity) chain.getThisObject();
        try {
            return chain.proceed();
        } finally {
            if (currentSettings.get() == activity) {
                currentSettings.clear();
            }
        }
    }

    private static void installSharedEntry(HookEntry hookEntry, ClassLoader classLoader, Context context) throws ReflectiveOperationException {
        String[] strArr = {"com.dragon.read.component.biz.impl.mine.settings.SettingsActivity", "com.dragon.read.component.biz.impl.mine.settings.KmpRootSettingsActivity", "com.dragon.read.component.biz.impl.mine.settings.KmpSettingsActivity"};
        int i = 0;
        for (int i2 = 0; i2 < 3; i2++) {
            String str = strArr[i2];
            try {
                hookEntry.hook(Class.forName(str, false, classLoader).getDeclaredMethod("onResume", new Class[0])).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda3
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return HostSettingsEntry.lambda$installSharedEntry$3(chain);
                    }
                });
                i++;
            } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                HookEntry.log("shared settings activity unavailable=" + str, e);
            }
        }
        HookEntry.log("shared native settings hooks installed=" + i + " package=" + context.getPackageName());
    }

    static /* synthetic */ Object lambda$installSharedEntry$3(XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        Activity activity = (Activity) chain.getThisObject();
        if (isSharedSettings(activity)) {
            currentSettings = new WeakReference<>(activity);
            attachSharedHeader(activity);
        }
        return objProceed;
    }

    private static boolean isSharedSettings(Activity activity) {
        if (activity == null || !HostTargets.isShared(activity.getPackageName()) || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        String name = activity.getClass().getName();
        return name.endsWith("SettingsActivity") || name.endsWith("KmpRootSettingsActivity") || name.endsWith("KmpSettingsActivity");
    }

    private static void attachSharedHeader(Activity activity) {
        try {
            TextView textViewResolveSettingsTitle = resolveSettingsTitle(activity);
            if (textViewResolveSettingsTitle == null) {
                report("shared module settings title not found", null);
                return;
            }
            if (textViewResolveSettingsTitle.isLongClickable()) {
                return;
            }
            final WeakReference weakReference = new WeakReference(activity);
            textViewResolveSettingsTitle.setOnLongClickListener(new View.OnLongClickListener() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda7
                @Override // android.view.View.OnLongClickListener
                public final boolean onLongClick(View view) {
                    return HostSettingsEntry.lambda$attachSharedHeader$4(weakReference, view);
                }
            });
            textViewResolveSettingsTitle.setLongClickable(true);
            textViewResolveSettingsTitle.setTooltipText("长按打开模块设置");
            HookEntry.log("shared module settings long-press attached package=" + activity.getPackageName());
        } catch (LinkageError | RuntimeException e) {
            report("shared module settings entry unavailable", e);
        }
    }

    static /* synthetic */ boolean lambda$attachSharedHeader$4(WeakReference weakReference, View view) {
        Activity activity = (Activity) weakReference.get();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            try {
                CleanupSettings.show(activity);
                return true;
            } catch (LinkageError | RuntimeException e) {
                report("shared module settings dialog unavailable", e);
            }
        }
        return false;
    }

    private static TextView resolveSettingsTitle(Activity activity) {
        TextView textView;
        CharSequence text;
        int identifier = activity.getResources().getIdentifier("kfs", "id", activity.getPackageName());
        if (identifier != 0) {
            View viewFindViewById = activity.findViewById(identifier);
            if (viewFindViewById instanceof TextView) {
                return (TextView) viewFindViewById;
            }
        }
        TextView textView2 = null;
        View decorView = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decorView == null) {
            return null;
        }
        ArrayDeque arrayDeque = new ArrayDeque();
        arrayDeque.add(decorView);
        int iRound = Math.round(activity.getResources().getDisplayMetrics().density * 220.0f);
        while (!arrayDeque.isEmpty()) {
            View view = (View) arrayDeque.removeFirst();
            if ((view instanceof TextView) && view.getVisibility() == 0 && (text = (textView = (TextView) view).getText()) != null && text.length() > 0 && text.length() <= 12) {
                int[] iArr = new int[2];
                textView.getLocationOnScreen(iArr);
                int i = iArr[1];
                boolean z = i >= 0 && i <= iRound;
                if (z && "设置".contentEquals(text)) {
                    return textView;
                }
                if (z && textView2 == null) {
                    textView2 = textView;
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                for (int i2 = 0; i2 < viewGroup.getChildCount(); i2++) {
                    arrayDeque.addLast(viewGroup.getChildAt(i2));
                }
            }
        }
        return textView2;
    }

    private static boolean isSettings(Activity activity) {
        if (activity != null && PACKAGE.equals(activity.getPackageName())) {
            String name = activity.getClass().getName();
            for (String str : ACTIVITIES) {
                if (str.equals(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void installKmpRow(final HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        Class<?> cls = Class.forName("com.dragon.read.kmp.mine.settings.ui.KmpSettingsPageKt", false, classLoader);
        Class<?> cls2 = Class.forName("m36.e", false, classLoader);
        Class<?> cls3 = Class.forName("m36.a", false, classLoader);
        Class<?> cls4 = Class.forName("q86.a", false, classLoader);
        final Class<?> cls5 = Class.forName("q86.c", false, classLoader);
        Class<?> cls6 = Class.forName("com.dragon.read.kmp.mine.settings.ui.KmpSettingsPageKt$h", false, classLoader);
        Method declaredMethod = cls.getDeclaredMethod("q", cls2, cls3);
        final Method declaredMethod2 = cls3.getDeclaredMethod("c", new Class[0]);
        Method declaredMethod3 = cls4.getDeclaredMethod("d", cls6);
        final Method declaredMethod4 = cls2.getDeclaredMethod("i", new Class[0]);
        final Field declaredField = cls5.getDeclaredField("a");
        final Constructor<?> declaredConstructor = cls4.getDeclaredConstructor(String.class, String.class, String.class, String.class, String.class, String.class, Boolean.TYPE, Integer.TYPE, Boolean.TYPE, Boolean.TYPE, Integer.TYPE);
        if (!Modifier.isStatic(declaredMethod.getModifiers()) || declaredMethod.getReturnType() != List.class || declaredMethod2.getReturnType() != String.class || declaredMethod3.getReturnType() != Void.TYPE || declaredMethod4.getReturnType() != Void.TYPE || declaredField.getType() != String.class || !cls5.isAssignableFrom(cls4)) {
            throw new NoSuchMethodException("Unexpected native settings row contract");
        }
        declaredMethod.setAccessible(true);
        declaredMethod2.setAccessible(true);
        declaredMethod3.setAccessible(true);
        declaredMethod4.setAccessible(true);
        declaredField.setAccessible(true);
        declaredConstructor.setAccessible(true);
        hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda4
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return HostSettingsEntry.lambda$installKmpRow$6(declaredMethod2, cls5, declaredField, declaredConstructor, hookEntry, declaredMethod4, chain);
            }
        });
        hookEntry.hook(declaredMethod3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda5
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return HostSettingsEntry.lambda$installKmpRow$7(hookEntry, chain);
            }
        });
        hookEntry.deoptimize(declaredMethod);
        hookEntry.deoptimize(declaredMethod3);
    }

    static /* synthetic */ Object lambda$installKmpRow$6(Method method, Class cls, Field field, Constructor constructor, HookEntry hookEntry, Method method2, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        Activity activity = currentSettings.get();
        if (isSettings(activity) && !activity.isFinishing() && !activity.isDestroyed() && (objProceed instanceof List) && chain.getArgs().size() == 2) {
            try {
                if (!"settings_root".equals(method.invoke(chain.getArgs().get(1), new Object[0]))) {
                    return objProceed;
                }
                Field declaredField = activity.getClass().getDeclaredField("a");
                declaredField.setAccessible(true);
                if (declaredField.get(activity) != chain.getArgs().get(0)) {
                    return objProceed;
                }
                List list = (List) objProceed;
                for (Object obj : list) {
                    if (cls.isInstance(obj) && KEY.equals(field.get(obj))) {
                        return objProceed;
                    }
                }
                Object objNewInstance = constructor.newInstance(KEY, KEY, KEY, LABEL, "去广告、组件精简、后台播放和本地会员", null, true, 3, true, false, 0);
                RowBinding rowBinding = new RowBinding(hookEntry, activity, chain.getArgs().get(0), method2);
                ArrayList arrayList = new ArrayList(list.size() + 1);
                arrayList.add(objNewInstance);
                arrayList.addAll(list);
                Map<Object, RowBinding> map = ROWS;
                synchronized (map) {
                    map.put(objNewInstance, rowBinding);
                }
                List<GeneratedList> list2 = LISTS;
                synchronized (list2) {
                    list2.removeIf(new Predicate() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda8
                        @Override // java.util.function.Predicate
                        public final boolean test(Object obj2) {
                            return HostSettingsEntry.lambda$installKmpRow$5((HostSettingsEntry.GeneratedList) obj2);
                        }
                    });
                    list2.add(new GeneratedList(hookEntry, arrayList, objNewInstance));
                }
                HookEntry.log("native KMP module settings row inserted");
                return arrayList;
            } catch (ReflectiveOperationException | RuntimeException e) {
                report("native KMP module settings row unavailable", e);
            }
        }
        return objProceed;
    }

    static /* synthetic */ boolean lambda$installKmpRow$5(GeneratedList generatedList) {
        return generatedList.list.get() == null;
    }

    static /* synthetic */ Object lambda$installKmpRow$7(HookEntry hookEntry, XposedInterface.Chain chain) throws Throwable {
        RowBinding rowBinding;
        Map<Object, RowBinding> map = ROWS;
        synchronized (map) {
            rowBinding = map.get(chain.getThisObject());
        }
        if (rowBinding == null || rowBinding.component != hookEntry) {
            return chain.proceed();
        }
        Activity activity = rowBinding.activity.get();
        if (!isSettings(activity) || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        try {
            CleanupSettings.show(activity);
            return null;
        } catch (RuntimeException e) {
            report("native module settings dialog unavailable", e);
            return null;
        }
    }

    private static void attachNativeHeader(Activity activity, HookEntry hookEntry, ClassLoader classLoader) {
        if (!isSettings(activity) || !"com.dragon.read.component.biz.impl.mine.settings.SettingsActivity".equals(activity.getClass().getName()) || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            View viewFindViewById = activity.findViewById(2131820714);
            if (viewFindViewById != null && "com.dragon.read.widget.CommonTitleBar".equals(viewFindViewById.getClass().getName())) {
                Object objInvoke = viewFindViewById.getClass().getMethod("getRightActionText", new Class[0]).invoke(viewFindViewById, new Object[0]);
                if (objInvoke instanceof TextView) {
                    TextView textView = (TextView) objInvoke;
                    Map<TextView, HeaderBinding> map = HEADERS;
                    synchronized (map) {
                        if (map.containsKey(textView)) {
                            return;
                        }
                        if (textView.getVisibility() == 0 || textView.hasOnClickListeners()) {
                            return;
                        }
                        if (textView.getText() == null || textView.getText().length() == 0) {
                            final WeakReference weakReference = new WeakReference(activity);
                            View.OnClickListener onClickListener = new View.OnClickListener() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda9
                                @Override // android.view.View.OnClickListener
                                public final void onClick(View view) {
                                    HostSettingsEntry.lambda$attachNativeHeader$8(weakReference, view);
                                }
                            };
                            HeaderBinding headerBinding = new HeaderBinding(hookEntry, textView, onClickListener);
                            textView.setText(LABEL);
                            textView.setVisibility(0);
                            textView.setOnClickListener(onClickListener);
                            synchronized (map) {
                                map.put(textView, headerBinding);
                            }
                            HookEntry.log("native legacy module settings header entry attached");
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            report("native legacy module settings entry unavailable", e);
        }
    }

    static /* synthetic */ void lambda$attachNativeHeader$8(WeakReference weakReference, View view) {
        Activity activity = (Activity) weakReference.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            CleanupSettings.show(activity);
        } catch (RuntimeException e) {
            report("native module settings dialog unavailable", e);
        }
    }

    static boolean closeForReload(HookEntry hookEntry) {
        ArrayList<RowBinding> arrayList = new ArrayList();
        List<GeneratedList> list = LISTS;
        synchronized (list) {
            Iterator<GeneratedList> it = list.iterator();
            while (it.hasNext()) {
                final GeneratedList next = it.next();
                if (next.component == hookEntry) {
                    List<Object> list2 = next.list.get();
                    if (list2 != null) {
                        list2.removeIf(new Predicate() { // from class: io.github.hongguo.backgroundplay.HostSettingsEntry$$ExternalSyntheticLambda6
                            @Override // java.util.function.Predicate
                            public final boolean test(Object obj) {
                                return HostSettingsEntry.lambda$closeForReload$9(next, obj);
                            }
                        });
                    }
                    it.remove();
                }
            }
        }
        Map<Object, RowBinding> map = ROWS;
        synchronized (map) {
            Iterator<Map.Entry<Object, RowBinding>> it2 = map.entrySet().iterator();
            while (it2.hasNext()) {
                Map.Entry<Object, RowBinding> next2 = it2.next();
                if (next2.getValue().component == hookEntry) {
                    arrayList.add(next2.getValue());
                    it2.remove();
                }
            }
        }
        boolean z = true;
        for (RowBinding rowBinding : arrayList) {
            Object obj = rowBinding.state.get();
            Activity activity = rowBinding.activity.get();
            if (obj != null && activity != null && !activity.isDestroyed()) {
                try {
                    rowBinding.invalidate.invoke(obj, new Object[0]);
                } catch (ReflectiveOperationException | RuntimeException unused) {
                    z = false;
                }
            }
        }
        Map<TextView, HeaderBinding> map2 = HEADERS;
        synchronized (map2) {
            Iterator<Map.Entry<TextView, HeaderBinding>> it3 = map2.entrySet().iterator();
            while (it3.hasNext()) {
                Map.Entry<TextView, HeaderBinding> next3 = it3.next();
                TextView key = next3.getKey();
                HeaderBinding value = next3.getValue();
                if (value.component == hookEntry) {
                    try {
                        Field declaredField = View.class.getDeclaredField("mListenerInfo");
                        declaredField.setAccessible(true);
                        Object obj2 = declaredField.get(key);
                        Field declaredField2 = obj2.getClass().getDeclaredField("mOnClickListener");
                        declaredField2.setAccessible(true);
                        if (declaredField2.get(obj2) == value.listener) {
                            key.setOnClickListener(null);
                            key.setText(value.text);
                            key.setVisibility(value.visibility);
                            key.setClickable(value.clickable);
                        }
                        it3.remove();
                    } catch (ReflectiveOperationException | RuntimeException unused2) {
                        z = false;
                    }
                }
            }
        }
        if (arrayList.size() > 0) {
            currentSettings.clear();
        }
        return z;
    }

    static /* synthetic */ boolean lambda$closeForReload$9(GeneratedList generatedList, Object obj) {
        return obj == generatedList.row.get();
    }

    private static void report(String str, Throwable th) {
        if (REPORTED_FAILURE.compareAndSet(false, true)) {
            HookEntry.log(str, th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class RowBinding {
        final WeakReference<Activity> activity;
        final HookEntry component;
        final Method invalidate;
        final WeakReference<Object> state;

        RowBinding(HookEntry hookEntry, Activity activity, Object obj, Method method) {
            this.component = hookEntry;
            this.activity = new WeakReference<>(activity);
            this.state = new WeakReference<>(obj);
            this.invalidate = method;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class GeneratedList {
        final HookEntry component;
        final WeakReference<List<Object>> list;
        final WeakReference<Object> row;

        GeneratedList(HookEntry hookEntry, List<Object> list, Object obj) {
            this.component = hookEntry;
            this.list = new WeakReference<>(list);
            this.row = new WeakReference<>(obj);
        }
    }

    private static final class HeaderBinding {
        final boolean clickable;
        final HookEntry component;
        final View.OnClickListener listener;
        final CharSequence text;
        final int visibility;

        HeaderBinding(HookEntry hookEntry, TextView textView, View.OnClickListener onClickListener) {
            this.component = hookEntry;
            this.listener = onClickListener;
            this.text = textView.getText();
            this.visibility = textView.getVisibility();
            this.clickable = textView.isClickable();
        }
    }
}
