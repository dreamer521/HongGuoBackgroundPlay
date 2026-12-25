package io.github.hongguo.backgroundplay;

import android.content.Intent;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Method;

/**
 * Host notification / lock-screen media controls must be treated as explicit
 * user playback commands. Otherwise the background-playback pause guard
 * swallows the host's TTVideoEngine.pause() and the notification buttons stop
 * working.
 */
final class HostNotificationHooks {
    private static final String SERIES_NOTIFICATION_RECEIVER = "d75.g1$c";
    private static final String[] NOTIFICATION_ACTIONS = {
            "com.dragon.read.action.series.notification.listen.mode.toggle",
            "com.dragon.read.action.series.notification.listen.mode.pre",
            "com.dragon.read.action.series.notification.listen.mode.next",
            "com.dragon.read.action.series.notification.listen.mode.close",
            "com.dragon.read.action.series.notification.continue.play",
            "com.dragon.read.action.series.notification.close",
            "com.dragon.read.action.audio.notification.close"
    };

    private HostNotificationHooks() {
    }

    static void install(HookEntry hookEntry, ClassLoader classLoader) {
        if (hookEntry == null || classLoader == null) {
            return;
        }
        installReceiver(hookEntry, classLoader);
    }

    private static void installReceiver(HookEntry hookEntry, ClassLoader classLoader) {
        try {
            Class<?> cls = Class.forName(SERIES_NOTIFICATION_RECEIVER, false, classLoader);
            Method onReceive = cls.getDeclaredMethod("onReceive", android.content.Context.class, Intent.class);
            onReceive.setAccessible(true);
            try {
                hookEntry.deoptimize(onReceive);
            } catch (LinkageError | RuntimeException e) {
                HookEntry.log("host notification receiver deopt unavailable", e);
            }
            hookEntry.hook(onReceive).intercept(new XposedInterface.Hooker() {
                @Override
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    try {
                        Object argument = chain.getArgs().get(1);
                        Intent intent = argument instanceof Intent ? (Intent) argument : null;
                        String action = intent == null ? null : intent.getAction();
                        if (isPlaybackNotificationAction(action)) {
                            HookEntry.markUserPlaybackCommand("host-notification:" + action);
                        }
                    } catch (RuntimeException e) {
                        HookEntry.log("host notification command inspection failed", e);
                    }
                    return chain.proceed();
                }
            });
            HookEntry.log("host notification receiver hooks installed");
        } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
            HookEntry.log("host notification receiver hook unavailable", e);
        }
    }

    private static boolean isPlaybackNotificationAction(String action) {
        if (action == null) {
            return false;
        }
        for (String action2 : NOTIFICATION_ACTIONS) {
            if (action2.equals(action)) {
                return true;
            }
        }
        return action.startsWith("com.dragon.read.action.series.notification.")
                || action.startsWith("com.dragon.read.action.audio.notification.");
    }
}
