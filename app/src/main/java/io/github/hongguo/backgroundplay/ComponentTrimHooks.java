package io.github.hongguo.backgroundplay;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import io.github.libxposed.api.XposedInterface;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
final class ComponentTrimHooks {
    private static final String MAIN_ACTIVITY = "com.dragon.read.pages.main.MainFragmentActivity";
    private static final String PLAYER_ACTIVITY = "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity";
    private static volatile HookEntry owner;
    private static Application registeredApplication;
    private static Application.ActivityLifecycleCallbacks registeredCallbacks;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean INSTALLED = new AtomicBoolean();
    private static final AtomicBoolean REPORTED_UNSAFE = new AtomicBoolean();
    private static final AtomicBoolean TRACE_REPORTED = new AtomicBoolean();
    private static final Map<View, Integer> CONSTRUCTED = new WeakHashMap();
    private static final Object LOCK = new Object();
    private static final Map<View, RootBinding> ROOTS = new WeakHashMap();
    private static final Map<View, ManagedView> MANAGED = new WeakHashMap();
    private static final ThreadLocal<Boolean> INTERNAL_WRITE = new ThreadLocal<>();
    private static volatile String resourcePackage = "";

    private static boolean accepted(Activity activity) {
        return true;
    }

    private ComponentTrimHooks() {
    }

    static void install(final HookEntry hookEntry, ClassLoader classLoader, Context context) throws ReflectiveOperationException {
        if (hookEntry == null || context == null) {
            return;
        }
        String packageName = context.getPackageName();
        if (HostTargets.isSupported(packageName)) {
            try {
                PackageInfo packageInfo = context.getPackageManager().getPackageInfo(packageName, 0);
                long longVersionCode = Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode;
                if (!HostTargets.supportsComponentTrim(packageName, longVersionCode)) {
                    HookEntry.log("component trim: unsupported host package=" + packageName + " versionCode=" + longVersionCode + "; native controls unchanged");
                    return;
                }
                if (!(context instanceof Application)) {
                    context = context.getApplicationContext();
                }
                if ((context instanceof Application) && INSTALLED.compareAndSet(false, true)) {
                    owner = hookEntry;
                    resourcePackage = HostTargets.resourcePackage(packageName);
                    try {
                        try {
                            Method declaredMethod = View.class.getDeclaredMethod("setVisibility", Integer.TYPE);
                            try {
                                hookEntry.deoptimize(declaredMethod);
                            } catch (LinkageError | RuntimeException e) {
                                HookEntry.log("component trim: visibility deopt unavailable", e);
                            }
                            hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ComponentTrimHooks$$ExternalSyntheticLambda0
                                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                    return ComponentTrimHooks.lambda$install$0(chain);
                                }
                            });
                            registeredApplication = (Application) context;
                            Application.ActivityLifecycleCallbacks activityLifecycleCallbacks = new Application.ActivityLifecycleCallbacks() { // from class: io.github.hongguo.backgroundplay.ComponentTrimHooks.1
                                @Override // android.app.Application.ActivityLifecycleCallbacks
                                public void onActivityPaused(Activity activity) {
                                }

                                @Override // android.app.Application.ActivityLifecycleCallbacks
                                public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
                                }

                                @Override // android.app.Application.ActivityLifecycleCallbacks
                                public void onActivityStopped(Activity activity) {
                                }

                                @Override // android.app.Application.ActivityLifecycleCallbacks
                                public void onActivityCreated(Activity activity, Bundle bundle) {
                                    ComponentTrimHooks.attachIfCurrent(activity, hookEntry);
                                }

                                @Override // android.app.Application.ActivityLifecycleCallbacks
                                public void onActivityStarted(Activity activity) {
                                    ComponentTrimHooks.attachIfCurrent(activity, hookEntry);
                                }

                                @Override // android.app.Application.ActivityLifecycleCallbacks
                                public void onActivityResumed(Activity activity) {
                                    ComponentTrimHooks.attachIfCurrent(activity, hookEntry);
                                }

                                @Override // android.app.Application.ActivityLifecycleCallbacks
                                public void onActivityDestroyed(Activity activity) {
                                    if (ComponentTrimHooks.owner != hookEntry) {
                                        return;
                                    }
                                    for (RootBinding rootBinding : ComponentTrimHooks.roots()) {
                                        if (rootBinding.activity.get() == activity) {
                                            rootBinding.close();
                                        }
                                    }
                                }
                            };
                            registeredCallbacks = activityLifecycleCallbacks;
                            registeredApplication.registerActivityLifecycleCallbacks(activityLifecycleCallbacks);
                            installConstructionHooks(hookEntry, classLoader);
                            HookEntry.log("component trim installed host=" + packageName + " versionCode=verified; preserves navigation, all native right actions, episode, seek, danmaku rendering and timer");
                            HookEntry.log("component trim skips reward overlays; no verified host view mapping");
                        } catch (ReflectiveOperationException e2) {
                            HookEntry.log("component trim: visibility tracking unavailable; feature skipped", e2);
                            owner = null;
                            INSTALLED.set(false);
                        }
                    } catch (LinkageError e3) {
                        HookEntry.log("component trim: visibility tracking unavailable; feature skipped", e3);
                        owner = null;
                        INSTALLED.set(false);
                    } catch (RuntimeException e4) {
                        HookEntry.log("component trim: visibility tracking unavailable; feature skipped", e4);
                        owner = null;
                        INSTALLED.set(false);
                    }
                }
            } catch (Exception e5) {
                HookEntry.log("component trim: host version unavailable", e5);
            }
        }
    }

    static /* synthetic */ Object lambda$install$0(XposedInterface.Chain chain) throws Throwable {
        ManagedView managedView;
        if (Boolean.TRUE.equals(INTERNAL_WRITE.get())) {
            return chain.proceed();
        }
        View view = (View) chain.getThisObject();
        synchronized (LOCK) {
            managedView = MANAGED.get(view);
        }
        if (managedView == null) {
            return chain.proceed();
        }
        int iIntValue = ((Integer) chain.getArgs().get(0)).intValue();
        managedView.visibility.nativeRequested(iIntValue);
        if ((managedView.root == null || managedView.root.valid()) && isEnabled(managedView.kind) && iIntValue != 8) {
            writeVisibility(view, 8);
            return null;
        }
        return chain.proceed();
    }

    static void refreshAll() {
        final HookEntry hookEntry = owner;
        if (hookEntry == null) {
            return;
        }
        MAIN.post(new Runnable() { // from class: io.github.hongguo.backgroundplay.ComponentTrimHooks$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                ComponentTrimHooks.lambda$refreshAll$1(hookEntry);
            }
        });
    }

    static /* synthetic */ void lambda$refreshAll$1(HookEntry hookEntry) {
        if (owner != hookEntry) {
            return;
        }
        Iterator<RootBinding> it = roots().iterator();
        while (it.hasNext()) {
            it.next().schedule();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static ArrayList<View> windowRoots() {
        ArrayList<View> arrayList = new ArrayList<>();
        try {
            Class<?> cls = Class.forName("android.view.WindowManagerGlobal");
            Method declaredMethod = cls.getDeclaredMethod("getInstance", new Class[0]);
            declaredMethod.setAccessible(true);
            Object objInvoke = declaredMethod.invoke(null, new Object[0]);
            if (objInvoke == null) {
                return arrayList;
            }
            String[] strArr = {"mViews", "mRoots"};
            for (int i = 0; i < 2; i++) {
                try {
                    Field declaredField = cls.getDeclaredField(strArr[i]);
                    declaredField.setAccessible(true);
                    Object obj = declaredField.get(objInvoke);
                    if (obj instanceof List) {
                        for (Object obj2 : (List) obj) {
                            View view = obj2 instanceof View ? (View) obj2 : null;
                            if (view != null) {
                                arrayList.add(view);
                            }
                        }
                        if (!arrayList.isEmpty()) {
                            return arrayList;
                        }
                    }
                } catch (NoSuchFieldException | RuntimeException unused) {
                }
            }
        } catch (LinkageError | ReflectiveOperationException | RuntimeException unused2) {
        }
        return arrayList;
    }

    private static void installConstructionHooks(HookEntry hookEntry, ClassLoader classLoader) {
        try {
            int i = 0;
            for (Constructor<?> constructor : Class.forName("com.dragon.read.component.shortvideo.danmaku.PublishDanmakuEntranceView", false, classLoader).getDeclaredConstructors()) {
                try {
                    constructor.setAccessible(true);
                    hookEntry.deoptimize(constructor);
                    hookEntry.hook(constructor).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ComponentTrimHooks$$ExternalSyntheticLambda1
                        public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                            return ComponentTrimHooks.lambda$installConstructionHooks$2(chain);
                        }
                    });
                    i++;
                } catch (LinkageError | RuntimeException e) {
                    HookEntry.log("component trim: danmaku entrance constructor unavailable", e);
                }
            }
            HookEntry.log("component trim: danmaku entrance construction hooks=" + i);
        } catch (ClassNotFoundException | LinkageError unused) {
            HookEntry.log("component trim: danmaku entrance class absent on this host");
        }
    }

    static /* synthetic */ Object lambda$installConstructionHooks$2(XposedInterface.Chain chain) throws Throwable {
        ComponentTrimPolicy.Kind kindMatchForced;
        Object objProceed = chain.proceed();
        if (!(objProceed instanceof View)) {
            return objProceed;
        }
        View view = (View) objProceed;
        Object obj = LOCK;
        synchronized (obj) {
            CONSTRUCTED.put(view, 1);
        }
        if (!ModuleFeatures.componentsEnabled() || (kindMatchForced = ComponentTrimPolicy.matchForced(view.getClass().getName())) == ComponentTrimPolicy.Kind.NONE) {
            return objProceed;
        }
        synchronized (obj) {
            MANAGED.put(view, new ManagedView(null, kindMatchForced, view.getVisibility()));
        }
        writeVisibility(view, 8);
        return objProceed;
    }

    static boolean close(HookEntry hookEntry) {
        ArrayList<Map.Entry> arrayList;
        boolean z = true;
        if (owner != hookEntry) {
            return true;
        }
        Application application = registeredApplication;
        Application.ActivityLifecycleCallbacks activityLifecycleCallbacks = registeredCallbacks;
        if (application != null && activityLifecycleCallbacks != null) {
            try {
                application.unregisterActivityLifecycleCallbacks(activityLifecycleCallbacks);
                registeredCallbacks = null;
                registeredApplication = null;
            } catch (LinkageError | RuntimeException unused) {
                z = false;
            }
        }
        try {
            MAIN.removeCallbacksAndMessages(null);
        } catch (LinkageError | RuntimeException unused2) {
            z = false;
        }
        Iterator<RootBinding> it = roots().iterator();
        while (it.hasNext()) {
            try {
                it.next().close();
            } catch (LinkageError | RuntimeException unused3) {
                z = false;
            }
        }
        synchronized (LOCK) {
            arrayList = new ArrayList(MANAGED.entrySet());
        }
        for (Map.Entry entry : arrayList) {
            if (entry.getKey() != null) {
                try {
                    restore((View) entry.getKey(), (ManagedView) entry.getValue());
                } catch (LinkageError | RuntimeException unused4) {
                    z = false;
                }
            }
        }
        if (z) {
            synchronized (LOCK) {
                ROOTS.clear();
                MANAGED.clear();
            }
            INTERNAL_WRITE.remove();
            owner = null;
            INSTALLED.set(false);
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void attachIfCurrent(Activity activity, HookEntry hookEntry) {
        if (owner == hookEntry && ModuleFeatures.componentsEnabled()) {
            attach(activity);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static ArrayList<RootBinding> roots() {
        ArrayList<RootBinding> arrayList;
        synchronized (LOCK) {
            arrayList = new ArrayList<>(ROOTS.values());
        }
        return arrayList;
    }

    private static void attach(Activity activity) {
        RootBinding rootBinding;
        if (owner == null || !accepted(activity) || activity.isDestroyed() || activity.isFinishing() || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        synchronized (LOCK) {
            Map<View, RootBinding> map = ROOTS;
            rootBinding = map.get(decorView);
            if (rootBinding == null) {
                rootBinding = new RootBinding(activity, decorView);
                map.put(decorView, rootBinding);
                decorView.addOnAttachStateChangeListener(rootBinding);
            }
        }
        rootBinding.observe();
        rootBinding.schedule();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isEnabled(ComponentTrimPolicy.Kind kind) {
        return kind != ComponentTrimPolicy.Kind.NONE && ModuleFeatures.componentsEnabled();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String entryName(View view) {
        if (view.getId() == -1) {
            return "";
        }
        String str = resourcePackage;
        if (str.isEmpty()) {
            return "";
        }
        try {
            return str.equals(view.getResources().getResourcePackageName(view.getId())) ? view.getResources().getResourceEntryName(view.getId()) : "";
        } catch (RuntimeException unused) {
            return "";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean inRightArea(View view) {
        ViewParent parent = view.getParent();
        for (int i = 0; (parent instanceof View) && i < 6; i++) {
            String name = parent.getClass().getName();
            if ("dd5.z".equals(name) || "com.dragon.read.component.shortvideo.impl.rightview.LimitHeightByChildrenConstraintLayout".equals(name)) {
                return true;
            }
            parent = parent.getParent();
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean containsProtectedContent(View view) {
        ArrayDeque arrayDeque = new ArrayDeque();
        arrayDeque.add(view);
        int i = 0;
        while (!arrayDeque.isEmpty()) {
            i++;
            if (i > 512) {
                return true;
            }
            View view2 = (View) arrayDeque.removeFirst();
            if ((view2 instanceof SurfaceView) || (view2 instanceof TextureView) || ComponentTrimPolicy.protectedContent(view2.getClass().getName())) {
                return true;
            }
            if (view2 instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view2;
                for (int i2 = 0; i2 < viewGroup.getChildCount(); i2++) {
                    arrayDeque.addLast(viewGroup.getChildAt(i2));
                }
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void writeVisibility(View view, int i) {
        if (view.getVisibility() == i) {
            return;
        }
        ThreadLocal<Boolean> threadLocal = INTERNAL_WRITE;
        Boolean bool = threadLocal.get();
        threadLocal.set(true);
        try {
            view.setVisibility(i);
        } finally {
            threadLocal = INTERNAL_WRITE;
            if (bool == null) {
                threadLocal.remove();
            } else {
                threadLocal.set(bool);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void restore(View view, ManagedView managedView) {
        Object obj = LOCK;
        synchronized (obj) {
            Map<View, ManagedView> map = MANAGED;
            if (map.get(view) != managedView) {
                return;
            }
            writeVisibility(view, managedView.visibility.desired(false));
            synchronized (obj) {
                if (map.get(view) == managedView) {
                    map.remove(view);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class ManagedView {
        final ComponentTrimPolicy.Kind kind;
        final RootBinding root;
        final ComponentTrimPolicy.Visibility visibility;

        ManagedView(RootBinding rootBinding, ComponentTrimPolicy.Kind kind, int i) {
            this.root = rootBinding;
            this.kind = kind;
            this.visibility = new ComponentTrimPolicy.Visibility(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class RootBinding implements ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {
        final WeakReference<Activity> activity;
        boolean closed;
        final WeakReference<View> decor;
        final boolean mainPage;
        WeakReference<ViewTreeObserver> observer = new WeakReference<>(null);
        boolean queued;

        RootBinding(Activity activity, View view) {
            this.activity = new WeakReference<>(activity);
            this.decor = new WeakReference<>(view);
            this.mainPage = ComponentTrimHooks.MAIN_ACTIVITY.equals(activity.getClass().getName());
        }

        boolean valid() {
            Activity activity = this.activity.get();
            return (ComponentTrimHooks.owner == null || this.closed || activity == null || activity.isDestroyed() || activity.isFinishing()) ? false : true;
        }

        void observe() {
            ViewTreeObserver viewTreeObserver;
            View view = this.decor.get();
            if (!valid() || view == null || this.observer.get() == (viewTreeObserver = view.getViewTreeObserver())) {
                return;
            }
            unobserve();
            if (viewTreeObserver.isAlive()) {
                viewTreeObserver.addOnGlobalLayoutListener(this);
                this.observer = new WeakReference<>(viewTreeObserver);
            }
        }

        void unobserve() {
            ViewTreeObserver viewTreeObserver = this.observer.get();
            if (viewTreeObserver != null && viewTreeObserver.isAlive()) {
                viewTreeObserver.removeOnGlobalLayoutListener(this);
            }
            this.observer.clear();
        }

        void schedule() {
            if (!valid() || this.queued) {
                return;
            }
            this.queued = true;
            ComponentTrimHooks.MAIN.post(new Runnable() { // from class: io.github.hongguo.backgroundplay.ComponentTrimHooks$RootBinding$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    RootBinding.this.m0x292e328();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$schedule$0$io-github-hongguo-backgroundplay-ComponentTrimHooks$RootBinding, reason: not valid java name */
        /* synthetic */ void m0x292e328() {
            this.queued = false;
            if (valid()) {
                apply();
            }
        }

        void apply() {
            ArrayList<Map.Entry> arrayList;
            ManagedView managedView;
            View view = this.decor.get();
            if (view == null) {
                return;
            }
            synchronized (ComponentTrimHooks.LOCK) {
                arrayList = new ArrayList(ComponentTrimHooks.MANAGED.entrySet());
            }
            for (Map.Entry entry : arrayList) {
                View view2 = (View) entry.getKey();
                ManagedView managedView2 = (ManagedView) entry.getValue();
                if (view2 != null && managedView2.root == this && (!ComponentTrimHooks.isEnabled(managedView2.kind) || view2.getRootView() != view)) {
                    ComponentTrimHooks.restore(view2, managedView2);
                }
            }
            if (ComponentTrimHooks.isEnabled(ComponentTrimPolicy.Kind.DANMAKU_INPUT)) {
                ArrayList<View> arrayList2 = new ArrayList();
                arrayList2.add(view);
                for (View view3 : ComponentTrimHooks.windowRoots()) {
                    if (view3 != view) {
                        arrayList2.add(view3);
                    }
                }
                StringBuilder sb = new StringBuilder();
                int i = 0;
                int i2 = 0;
                int i3 = 0;
                for (View view4 : arrayList2) {
                    ArrayDeque arrayDeque = new ArrayDeque();
                    arrayDeque.add(view4);
                    while (!arrayDeque.isEmpty()) {
                        View view5 = (View) arrayDeque.removeFirst();
                        i2++;
                        String name = view5.getClass().getName();
                        String strEntryName = ComponentTrimHooks.entryName(view5);
                        String strSubstring = name.substring(name.lastIndexOf(46) + 1);
                        if ((strSubstring.contains("Danmaku") || strSubstring.contains("Publish") || strEntryName.startsWith("h2f")) && sb.length() < 900) {
                            sb.append(strSubstring).append('[').append(strEntryName).append(",vis=").append(view5.getVisibility()).append(",right=").append(ComponentTrimHooks.inRightArea(view5)).append("] ");
                        }
                        ComponentTrimPolicy.Kind kindMatch = ComponentTrimPolicy.match(name, strEntryName, this.mainPage, ComponentTrimHooks.inRightArea(view5));
                        if (ComponentTrimHooks.isEnabled(kindMatch)) {
                            i3++;
                            if (ComponentTrimHooks.containsProtectedContent(view5)) {
                                synchronized (ComponentTrimHooks.LOCK) {
                                    managedView = (ManagedView) ComponentTrimHooks.MANAGED.get(view5);
                                }
                                if (managedView != null) {
                                    ComponentTrimHooks.restore(view5, managedView);
                                }
                                if (ComponentTrimHooks.REPORTED_UNSAFE.compareAndSet(false, true)) {
                                    HookEntry.log("component trim: candidate with protected content left native");
                                }
                            } else {
                                synchronized (ComponentTrimHooks.LOCK) {
                                    if (!ComponentTrimHooks.MANAGED.containsKey(view5)) {
                                        ComponentTrimHooks.MANAGED.put(view5, new ManagedView(this, kindMatch, view5.getVisibility()));
                                    }
                                }
                                ComponentTrimHooks.writeVisibility(view5, 8);
                                i++;
                            }
                        }
                        if (view5 instanceof ViewGroup) {
                            ViewGroup viewGroup = (ViewGroup) view5;
                            for (int i4 = 0; i4 < viewGroup.getChildCount(); i4++) {
                                arrayDeque.addLast(viewGroup.getChildAt(i4));
                            }
                        }
                    }
                }
                if (i > 0 || ComponentTrimHooks.TRACE_REPORTED.compareAndSet(false, true)) {
                    HookEntry.log("component trim scan: scanned=" + i2 + " matched=" + i3 + " hidden=" + i + " roots=" + arrayList2.size() + " mainPage=" + this.mainPage);
                    HookEntry.log("component trim danmaku views: " + ((Object) sb));
                }
            }
        }

        void close() {
            ArrayList<Map.Entry> arrayList;
            this.closed = true;
            unobserve();
            View view = this.decor.get();
            if (view != null) {
                view.removeOnAttachStateChangeListener(this);
                synchronized (ComponentTrimHooks.LOCK) {
                    ComponentTrimHooks.ROOTS.remove(view);
                }
            }
            synchronized (ComponentTrimHooks.LOCK) {
                arrayList = new ArrayList(ComponentTrimHooks.MANAGED.entrySet());
            }
            for (Map.Entry entry : arrayList) {
                if (entry.getKey() != null && ((ManagedView) entry.getValue()).root == this) {
                    ComponentTrimHooks.restore((View) entry.getKey(), (ManagedView) entry.getValue());
                }
            }
        }

        @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
        public void onGlobalLayout() {
            schedule();
        }

        @Override // android.view.View.OnAttachStateChangeListener
        public void onViewAttachedToWindow(View view) {
            observe();
            schedule();
        }

        @Override // android.view.View.OnAttachStateChangeListener
        public void onViewDetachedFromWindow(View view) {
            unobserve();
        }
    }
}
