package io.github.hongguo.backgroundplay;

import android.content.Context;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
final class VipUnlockHooks {
    private static final String ACCT_MANAGER = "com.dragon.read.user.AcctManager";
    private static final String EXPIRE = "4102415999";
    private static final String LEFT = "100000000";
    private static final String NS_VIP = "com.dragon.read.component.biz.impl.NsVipImpl";
    private static final String PRIVILEGE_INFO = "com.dragon.read.user.model.PrivilegeInfoModel";
    private static final String PRIVILEGE_MANAGER = "com.dragon.read.component.biz.impl.privilege.PrivilegeManager";
    private static final String TAG_LABEL = "vip";
    private static final String VIP_MODEL = "com.dragon.read.user.model.VipInfoModel";
    private static final String VIP_RPC = "com.dragon.read.rpc.model.VipInfo";
    private static final String VIP_SUB = "com.dragon.read.rpc.model.VipCommonSubType";

    /* JADX INFO: Access modifiers changed from: private */
    interface ThrowingRunnable {
        void run() throws Throwable;
    }

    private VipUnlockHooks() {
    }

    static void install(final HookEntry hookEntry, final ClassLoader classLoader, Context context) {
        if (hookEntry == null || classLoader == null) {
            return;
        }
        if (!HostSettingsEntry.isSupportedHost(context)) {
            HookEntry.log("vip: unsupported host contract, hooks skipped");
            return;
        }
        HookEntry.log("vip: hooks installed=" + (guard("VipInfoModel", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda10
            @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
            public final void run() throws Exception {
                VipUnlockHooks.hookVipInfoModel(hookEntry, classLoader);
            }
        }) + guard("PrivilegeManager", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda12
            @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
            public final void run() throws Exception {
                VipUnlockHooks.hookPrivilegeManager(hookEntry, classLoader);
            }
        }) + guard("AcctManager", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda13
            @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
            public final void run() throws Exception {
                VipUnlockHooks.hookAcctManager(hookEntry, classLoader);
            }
        }) + guard("NsVipImpl", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda14
            @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
            public final void run() throws Exception {
                VipUnlockHooks.hookNsVipImpl(hookEntry, classLoader);
            }
        }) + guard("PrivilegeInfoModel", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda15
            @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
            public final void run() throws Exception {
                VipUnlockHooks.hookPrivilegeInfoModel(hookEntry, classLoader);
            }
        })) + "/5 host=74332");
        startDelayedRefresh(hookEntry, classLoader);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hookVipInfoModel(HookEntry hookEntry, ClassLoader classLoader) throws Exception {
        Class<?> cls = Class.forName(VIP_MODEL, false, classLoader);
        final Object objFieldValue = fieldValue(Class.forName(VIP_SUB, false, classLoader), null, "Default");
        for (Constructor<?> constructor : cls.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 8 && parameterTypes[0] == String.class && parameterTypes[1] == String.class && parameterTypes[2] == String.class && parameterTypes[3] == Boolean.TYPE && parameterTypes[4] == Boolean.TYPE && parameterTypes[5] == Integer.TYPE && parameterTypes[6] == Boolean.TYPE) {
                constructor.setAccessible(true);
                hookEntry.hook(constructor).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda32
                    public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return VipUnlockHooks.lambda$hookVipInfoModel$5(objFieldValue, chain);
                    }
                });
                HookEntry.log("vip: VipInfoModel constructor hooked");
                return;
            }
        }
        throw new NoSuchMethodException("VipInfoModel 8-arg constructor");
    }

    static /* synthetic */ Object lambda$hookVipInfoModel$5(Object obj, XposedInterface.Chain chain) throws Throwable {
        if (!ModuleFeatures.vipEnabled()) {
            return chain.proceed();
        }
        if (chain.getArgs().get(7) != null) {
            obj = chain.getArgs().get(7);
        }
        return chain.proceed(new Object[]{EXPIRE, "1", LEFT, true, true, 1, true, obj});
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hookPrivilegeManager(final HookEntry hookEntry, final ClassLoader classLoader) throws Exception {
        Class<?> cls = Class.forName(PRIVILEGE_MANAGER, false, classLoader);
        String[] strArr = {"isVip", "isAnyVip", "hasNoAdPrivilege", "hasNoAdFollAllScene", "hasNoAdForShortSeries", "hasNoAdReadConsumptionPrivilege", "isForeverNoAd", "hasReadPaidBookPrivilege", "hasTtsPrivilege", "hasTtsConsumptionPrivilege", "hasTtsNaturePrivilege", "hasTtsNewUserPrivilege", "hasOfflineReadingPrivilege", "hasVipShortSeriesPrivilege", "hasAutoPagePrivilege", "hasInspireBookPrivilege", "canReadShortStory", "adVipAvailable", "hasNewUserFreeDownloadPrivilege"};
        for (int i = 0; i < 19; i++) {
            hookBoolean(hookEntry, cls, strArr[i], true, 0);
        }
        String[] strArr2 = {"hasPrivilege", "hasBookDownloadPrivilege", "hasLocalOfflineReadPrivilege", "gotLocalOfflineReadPrivilege", "isNoAd"};
        for (int i2 = 0; i2 < 5; i2++) {
            hookBoolean(hookEntry, cls, strArr2[i2], true, -1);
        }
        hookBoolean(hookEntry, cls, "showPayVipEntranceInChapterEnd", false, 0);
        hookBoolean(hookEntry, cls, "isFakeVipActive", false, 0);
        for (final Method method : cls.getDeclaredMethods()) {
            if (method.getName().equals("b")) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 1 && parameterTypes[0].getName().endsWith("VipCommonSubType") && method.getReturnType() == Boolean.TYPE) {
                    method.setAccessible(true);
                    guard("pm.b", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda19
                        @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                        public final void run() {
                            hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda22
                                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                    return VipUnlockHooks.lambda$hookPrivilegeManager$6(chain);
                                }
                            });
                        }
                    });
                }
            }
        }
        for (final Method method2 : cls.getDeclaredMethods()) {
            if (method2.getName().equals("isBookAdFree") && method2.getParameterTypes().length == 1 && method2.getReturnType() == Integer.TYPE) {
                method2.setAccessible(true);
                guard("pm.isBookAdFree", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda20
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method2).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda11
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookPrivilegeManager$8(chain);
                            }
                        });
                    }
                });
            }
        }
        for (final Method method3 : cls.getDeclaredMethods()) {
            if (method3.getName().equals("getOfflineReadTime") && method3.getReturnType() == Long.TYPE) {
                method3.setAccessible(true);
                guard("pm.getOfflineReadTime", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda21
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method3).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda16
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookPrivilegeManager$10(chain);
                            }
                        });
                    }
                });
            }
        }
        for (final Method method4 : cls.getDeclaredMethods()) {
            if (method4.getName().equals("setFakeVipActive")) {
                method4.setAccessible(true);
                guard("pm.setFakeVipActive", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda23
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method4).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda1
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookPrivilegeManager$12(chain);
                            }
                        });
                    }
                });
            }
        }
        for (final Method method5 : cls.getDeclaredMethods()) {
            if (method5.getName().equals("getVipInfo") && method5.getReturnType().getName().endsWith("VipInfoModel")) {
                method5.setAccessible(true);
                guard("pm.getVipInfo", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda24
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method5).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda9
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookPrivilegeManager$14(classLoader, chain);
                            }
                        });
                    }
                });
            }
        }
        for (final Method method6 : cls.getDeclaredMethods()) {
            if (method6.getName().equals("getAllVipInfo") && method6.getParameterTypes().length == 0) {
                method6.setAccessible(true);
                guard("pm.getAllVipInfo", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda25
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method6).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda0
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookPrivilegeManager$16(classLoader, chain);
                            }
                        });
                    }
                });
            }
        }
        for (final Method method7 : cls.getDeclaredMethods()) {
            String name = method7.getName();
            if ("updateVipInfo".equals(name) || "updateVipInfoList".equals(name)) {
                method7.setAccessible(true);
                guard("pm." + name, new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda26
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method7).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda29
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookPrivilegeManager$18(chain);
                            }
                        });
                    }
                });
            }
        }
        for (final Constructor<?> constructor : cls.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            guard("pm.ctor", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda27
                @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                public final void run() {
                    hookEntry.hook(constructor).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda35
                        public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                            return VipUnlockHooks.lambda$hookPrivilegeManager$20(chain);
                        }
                    });
                }
            });
        }
        for (final Method method8 : cls.getDeclaredMethods()) {
            if (method8.getName().equals("getInstance") && Modifier.isStatic(method8.getModifiers())) {
                method8.setAccessible(true);
                guard("pm.getInstance", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda28
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method8).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda36
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookPrivilegeManager$22(chain);
                            }
                        });
                    }
                });
            }
        }
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$6(XposedInterface.Chain chain) throws Throwable {
        return ModuleFeatures.vipEnabled() ? Boolean.TRUE : chain.proceed();
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$8(XposedInterface.Chain chain) throws Throwable {
        if (ModuleFeatures.vipEnabled()) {
            return 1;
        }
        return chain.proceed();
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$10(XposedInterface.Chain chain) throws Throwable {
        if (ModuleFeatures.vipEnabled()) {
            return 315360000L;
        }
        return chain.proceed();
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$12(XposedInterface.Chain chain) throws Throwable {
        if (ModuleFeatures.vipEnabled()) {
            return null;
        }
        return chain.proceed();
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$14(ClassLoader classLoader, XposedInterface.Chain chain) throws Throwable {
        if (!ModuleFeatures.vipEnabled()) {
            return chain.proceed();
        }
        Object objProceed = chain.proceed();
        if (objProceed != null) {
            return objProceed;
        }
        return newVipModel(classLoader, chain.getArgs().isEmpty() ? defaultSubType(classLoader) : chain.getArgs().get(0));
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$16(ClassLoader classLoader, XposedInterface.Chain chain) throws Throwable {
        return ModuleFeatures.vipEnabled() ? buildVipList(classLoader) : chain.proceed();
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$18(XposedInterface.Chain chain) throws Throwable {
        if (!ModuleFeatures.vipEnabled()) {
            return chain.proceed();
        }
        ensureVipState(chain.getThisObject());
        return null;
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$20(XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        if (ModuleFeatures.vipEnabled()) {
            ensureVipState(chain.getThisObject());
        }
        return objProceed;
    }

    static /* synthetic */ Object lambda$hookPrivilegeManager$22(XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        if (ModuleFeatures.vipEnabled()) {
            ensureVipState(objProceed);
        }
        return objProceed;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hookAcctManager(final HookEntry hookEntry, final ClassLoader classLoader) throws Exception {
        Class<?> cls = Class.forName(ACCT_MANAGER, false, classLoader);
        hookBoolean(hookEntry, cls, "adVipAvailable", true, 0);
        hookBoolean(hookEntry, cls, "isFreeAd", true, 0);
        for (final Method method : cls.getDeclaredMethods()) {
            String name = method.getName();
            if ("getVipInfo".equals(name) && method.getParameterTypes().length == 0) {
                method.setAccessible(true);
                guard("acct.getVipInfo", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda6
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda18
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookAcctManager$24(classLoader, chain);
                            }
                        });
                    }
                });
            }
            if ("h".equals(name) || "getUserInfo".equals(name)) {
                method.setAccessible(true);
                guard("acct." + name, new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda7
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda3
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookAcctManager$26(classLoader, chain);
                            }
                        });
                    }
                });
            }
        }
    }

    static /* synthetic */ Object lambda$hookAcctManager$24(ClassLoader classLoader, XposedInterface.Chain chain) throws Throwable {
        if (!ModuleFeatures.vipEnabled()) {
            return chain.proceed();
        }
        Object objProceed = chain.proceed();
        return isVipMarked(objProceed) ? objProceed : newRpcVipInfo(classLoader);
    }

    static /* synthetic */ Object lambda$hookAcctManager$26(ClassLoader classLoader, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        if (ModuleFeatures.vipEnabled()) {
            ensureAcctState(classLoader);
        }
        return objProceed;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hookNsVipImpl(final HookEntry hookEntry, ClassLoader classLoader) throws Exception {
        Class<?> cls = Class.forName(NS_VIP, false, classLoader);
        hookBoolean(hookEntry, cls, "isAnyVip", true, 0);
        hookBoolean(hookEntry, cls, "isNormalUser", false, 0);
        hookBoolean(hookEntry, cls, "getDirShowLock", false, 0);
        hookBoolean(hookEntry, cls, "isDisableVipInGoogle", false, 0);
        for (final Method method : cls.getDeclaredMethods()) {
            String name = method.getName();
            if ((("isVip".equals(name) && method.getParameterTypes().length == 1) || "canReadPaidBook".equals(name) || "canListenPaidBook".equals(name) || "canReadPaidBookEnhance".equals(name)) && method.getReturnType() == Boolean.TYPE) {
                method.setAccessible(true);
                guard("ns." + name, new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda2
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda5
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookNsVipImpl$28(chain);
                            }
                        });
                    }
                });
            }
        }
    }

    static /* synthetic */ Object lambda$hookNsVipImpl$28(XposedInterface.Chain chain) throws Throwable {
        return ModuleFeatures.vipEnabled() ? Boolean.TRUE : chain.proceed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hookPrivilegeInfoModel(final HookEntry hookEntry, ClassLoader classLoader) throws Exception {
        Class<?> cls = Class.forName(PRIVILEGE_INFO, false, classLoader);
        hookBoolean(hookEntry, cls, "available", true, 0);
        hookBoolean(hookEntry, cls, "isForever", true, 0);
        hookBoolean(hookEntry, cls, "isCustomizeType", false, 0);
        for (final Method method : cls.getDeclaredMethods()) {
            if (method.getParameterTypes().length == 0) {
                if ("getLeftTime".equals(method.getName()) && method.getReturnType() == Long.TYPE) {
                    method.setAccessible(true);
                    guard("pim.getLeftTime", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda30
                        @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                        public final void run() {
                            hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda33
                                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                    return VipUnlockHooks.lambda$hookPrivilegeInfoModel$30(chain);
                                }
                            });
                        }
                    });
                }
                if ("getExpireTime".equals(method.getName()) && method.getReturnType() == Long.TYPE) {
                    method.setAccessible(true);
                    guard("pim.getExpireTime", new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda31
                        @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                        public final void run() {
                            hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda8
                                public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                    return VipUnlockHooks.lambda$hookPrivilegeInfoModel$32(chain);
                                }
                            });
                        }
                    });
                }
            }
        }
    }

    static /* synthetic */ Object lambda$hookPrivilegeInfoModel$30(XposedInterface.Chain chain) throws Throwable {
        if (ModuleFeatures.vipEnabled()) {
            return 315360000L;
        }
        return chain.proceed();
    }

    static /* synthetic */ Object lambda$hookPrivilegeInfoModel$32(XposedInterface.Chain chain) throws Throwable {
        if (ModuleFeatures.vipEnabled()) {
            return 4102415999L;
        }
        return chain.proceed();
    }

    private static void startDelayedRefresh(HookEntry hookEntry, final ClassLoader classLoader) {
        Thread thread = new Thread(new Runnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda34
            @Override // java.lang.Runnable
            public final void run() {
                VipUnlockHooks.lambda$startDelayedRefresh$34(classLoader);
            }
        }, "HongGuoVip-Init");
        thread.setDaemon(true);
        thread.start();
    }

    static /* synthetic */ void lambda$startDelayedRefresh$34(ClassLoader classLoader) {
        for (int i = 0; i < 15; i++) {
            try {
                Thread.sleep(1000L);
                if (ModuleFeatures.vipEnabled()) {
                    Method declaredMethod = Class.forName(PRIVILEGE_MANAGER, false, classLoader).getDeclaredMethod("getInstance", new Class[0]);
                    declaredMethod.setAccessible(true);
                    Object objInvoke = declaredMethod.invoke(null, new Object[0]);
                    if (objInvoke != null) {
                        ensureVipState(objInvoke);
                        ensureAcctState(classLoader);
                        selfCheck(objInvoke);
                        return;
                    }
                }
            } catch (InterruptedException unused) {
                Thread.currentThread().interrupt();
                return;
            } catch (Throwable th) {
                if (i == 14) {
                    HookEntry.log("vip: delayed refresh failed", th);
                }
            }
        }
    }

    private static void selfCheck(Object obj) {
        try {
            HookEntry.log("vip SELFCHECK isVip=" + call(obj, "isVip") + " isAnyVip=" + call(obj, "isAnyVip") + " hasNoAd=" + call(obj, "hasNoAdPrivilege") + " vipInfo=" + call(obj, "getVipInfo"));
        } catch (Throwable th) {
            HookEntry.log("vip SELFCHECK failed", th);
        }
    }

    private static Object call(Object obj, String str) throws Exception {
        Method declaredMethod = obj.getClass().getDeclaredMethod(str, new Class[0]);
        declaredMethod.setAccessible(true);
        return declaredMethod.invoke(obj, new Object[0]);
    }

    private static void ensureVipState(Object obj) {
        if (obj == null) {
            return;
        }
        try {
            ClassLoader classLoader = obj.getClass().getClassLoader();
            ArrayList arrayList = new ArrayList();
            Object obj2 = null;
            for (Object obj3 : allSubTypes(classLoader)) {
                Object objNewVipModel = newVipModel(classLoader, obj3);
                arrayList.add(objNewVipModel);
                if ((obj3 instanceof Enum) && "Default".equals(((Enum) obj3).name())) {
                    obj2 = objNewVipModel;
                }
            }
            Field fieldFindListField = findListField(obj.getClass());
            if (fieldFindListField != null) {
                fieldFindListField.setAccessible(true);
                fieldFindListField.set(obj, arrayList);
            }
            Field fieldFindFieldByType = findFieldByType(obj.getClass(), VIP_MODEL);
            if (fieldFindFieldByType == null || obj2 == null) {
                return;
            }
            fieldFindFieldByType.setAccessible(true);
            fieldFindFieldByType.set(obj, obj2);
        } catch (Throwable th) {
            HookEntry.log("vip: ensureVipState failed", th);
        }
    }

    private static void ensureAcctState(ClassLoader classLoader) {
        try {
            Class<?> cls = Class.forName(ACCT_MANAGER, false, classLoader);
            Method declaredMethod = cls.getDeclaredMethod("g", new Class[0]);
            declaredMethod.setAccessible(true);
            Object objInvoke = declaredMethod.invoke(null, new Object[0]);
            if (objInvoke == null) {
                return;
            }
            Field declaredField = cls.getDeclaredField("userModel");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(objInvoke);
            if (obj == null) {
                return;
            }
            Field declaredField2 = obj.getClass().getDeclaredField("vipInfo");
            declaredField2.setAccessible(true);
            if (!isVipMarked(declaredField2.get(obj))) {
                declaredField2.set(obj, newRpcVipInfo(classLoader));
            }
            setBooleanField(obj, "adVipAvailable", true);
            try {
                Field declaredField3 = obj.getClass().getDeclaredField("vipInfoList");
                declaredField3.setAccessible(true);
                declaredField3.set(obj, Arrays.asList(declaredField2.get(obj)));
            } catch (NoSuchFieldException unused) {
            }
        } catch (Throwable th) {
            HookEntry.log("vip: ensureAcctState failed", th);
        }
    }

    private static boolean isVipMarked(Object obj) {
        if (obj == null) {
            return false;
        }
        try {
            Field declaredField = obj.getClass().getDeclaredField("isVip");
            declaredField.setAccessible(true);
            return "1".equals(declaredField.get(obj));
        } catch (Throwable unused) {
            return false;
        }
    }

    private static Object[] allSubTypes(ClassLoader classLoader) throws Exception {
        Method declaredMethod = Class.forName(VIP_SUB, false, classLoader).getDeclaredMethod("values", new Class[0]);
        declaredMethod.setAccessible(true);
        return (Object[]) declaredMethod.invoke(null, new Object[0]);
    }

    private static Object defaultSubType(ClassLoader classLoader) throws Exception {
        return fieldValue(Class.forName(VIP_SUB, false, classLoader), null, "Default");
    }

    private static Object newVipModel(ClassLoader classLoader, Object obj) throws Exception {
        Constructor<?> declaredConstructor = Class.forName(VIP_MODEL, false, classLoader).getDeclaredConstructor(String.class, String.class, String.class, Boolean.TYPE, Boolean.TYPE, Integer.TYPE, Boolean.TYPE, Class.forName(VIP_SUB, false, classLoader));
        declaredConstructor.setAccessible(true);
        return declaredConstructor.newInstance(EXPIRE, "1", LEFT, true, true, 1, true, obj);
    }

    private static Object newRpcVipInfo(ClassLoader classLoader) throws Exception {
        Constructor<?> declaredConstructor = Class.forName(VIP_RPC, false, classLoader).getDeclaredConstructor(new Class[0]);
        declaredConstructor.setAccessible(true);
        Object objNewInstance = declaredConstructor.newInstance(new Object[0]);
        setField(objNewInstance, "isVip", "1");
        setField(objNewInstance, "expireTime", EXPIRE);
        setField(objNewInstance, "leftTime", LEFT);
        setField(objNewInstance, "continueMonth", true);
        setField(objNewInstance, "continueMonthBuy", true);
        setField(objNewInstance, "isUnionVip", true);
        setField(objNewInstance, "unionSource", 1);
        setField(objNewInstance, "isAdVip", true);
        setField(objNewInstance, "autoRenew", true);
        try {
            setField(objNewInstance, "subType", defaultSubType(classLoader));
        } catch (Throwable unused) {
        }
        return objNewInstance;
    }

    private static List<Object> buildVipList(ClassLoader classLoader) throws Exception {
        ArrayList arrayList = new ArrayList();
        for (Object obj : allSubTypes(classLoader)) {
            arrayList.add(newVipModel(classLoader, obj));
        }
        return arrayList;
    }

    private static void hookBoolean(final HookEntry hookEntry, Class<?> cls, String str, final boolean z, int i) {
        for (final Method method : cls.getDeclaredMethods()) {
            if (method.getName().equals(str) && ((i < 0 || method.getParameterTypes().length == i) && (method.getReturnType() == Boolean.TYPE || method.getReturnType() == Boolean.class))) {
                method.setAccessible(true);
                guard(str, new ThrowingRunnable() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda4
                    @Override // io.github.hongguo.backgroundplay.VipUnlockHooks.ThrowingRunnable
                    public final void run() {
                        hookEntry.hook(method).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.VipUnlockHooks$$ExternalSyntheticLambda17
                            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                                return VipUnlockHooks.lambda$hookBoolean$35(z, chain);
                            }
                        });
                    }
                });
            }
        }
    }

    static /* synthetic */ Object lambda$hookBoolean$35(boolean z, XposedInterface.Chain chain) throws Throwable {
        return ModuleFeatures.vipEnabled() ? Boolean.valueOf(z) : chain.proceed();
    }

    private static Object fieldValue(Class<?> cls, Object obj, String str) throws Exception {
        Field declaredField = cls.getDeclaredField(str);
        declaredField.setAccessible(true);
        return declaredField.get(obj);
    }

    private static void setField(Object obj, String str, Object obj2) {
        try {
            Field declaredField = obj.getClass().getDeclaredField(str);
            declaredField.setAccessible(true);
            declaredField.set(obj, obj2);
        } catch (Throwable unused) {
        }
    }

    private static void setBooleanField(Object obj, String str, boolean z) {
        try {
            Field declaredField = obj.getClass().getDeclaredField(str);
            declaredField.setAccessible(true);
            declaredField.setBoolean(obj, z);
        } catch (Throwable unused) {
        }
    }

    private static Field findFieldByType(Class<?> cls, String str) {
        while (cls != null && cls != Object.class) {
            for (Field field : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && field.getType().getName().equals(str)) {
                    return field;
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static Field findListField(Class<?> cls) {
        while (cls != null && cls != Object.class) {
            for (Field field : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && List.class.isAssignableFrom(field.getType()) && field.getGenericType().toString().contains("VipInfoModel")) {
                    return field;
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static int guard(String str, ThrowingRunnable throwingRunnable) {
        try {
            throwingRunnable.run();
            return 1;
        } catch (Throwable th) {
            HookEntry.log("vip: hook unavailable=" + str, th);
            return 0;
        }
    }
}
