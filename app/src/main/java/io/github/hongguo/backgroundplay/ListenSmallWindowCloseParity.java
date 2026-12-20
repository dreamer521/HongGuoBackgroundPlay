package io.github.hongguo.backgroundplay;

import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/* JADX INFO: loaded from: classes.dex */
final class ListenSmallWindowCloseParity {
    private static final ThreadLocal<Integer> STOP_DEPTH = new ThreadLocal<>();

    private ListenSmallWindowCloseParity() {
    }

    static boolean isNativeStop() {
        Integer num = STOP_DEPTH.get();
        return num != null && num.intValue() > 0;
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) throws ReflectiveOperationException {
        Method declaredMethod = Class.forName("com.dragon.read.component.shortvideo.impl.floatwindow.a", false, classLoader).getDeclaredMethod("c", Integer.TYPE);
        int modifiers = declaredMethod.getModifiers();
        if (declaredMethod.getReturnType() != Void.TYPE || Modifier.isStatic(modifiers) || !Modifier.isPublic(modifiers) || !Modifier.isFinal(modifiers)) {
            throw new NoSuchMethodException("Unexpected native floating-window close contract");
        }
        declaredMethod.setAccessible(true);
        hookEntry.deoptimize(declaredMethod);
        hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenSmallWindowCloseParity$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenSmallWindowCloseParity.lambda$install$0(chain);
            }
        });
        HookEntry.log("listen native floating-window close preserves host pause");
    }

    static /* synthetic */ Object lambda$install$0(XposedInterface.Chain chain) throws Throwable {
        if (chain.getArgs().size() == 1) {
            Integer num = 1;
            if (num.equals(chain.getArgs().get(0))) {
                ThreadLocal<Integer> threadLocal = STOP_DEPTH;
                Integer num2 = threadLocal.get();
                threadLocal.set(Integer.valueOf(num2 != null ? 1 + num2.intValue() : 1));
                try {
                    return chain.proceed();
                } finally {
                    threadLocal = STOP_DEPTH;
                    if (num2 == null) {
                        threadLocal.remove();
                    } else {
                        threadLocal.set(num2);
                    }
                }
            }
        }
        return chain.proceed();
    }
}
