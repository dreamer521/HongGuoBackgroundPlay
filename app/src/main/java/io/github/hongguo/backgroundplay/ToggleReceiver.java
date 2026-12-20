package io.github.hongguo.backgroundplay;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* JADX INFO: loaded from: classes.dex */
public final class ToggleReceiver extends BroadcastReceiver {
    public static final String ACTION_HOST_STATE = "io.github.hongguo.backgroundplay.HOST_STATE";
    public static final String ACTION_SET = "io.github.hongguo.backgroundplay.STORE_ENABLED";
    public static final String EXTRA_BACKGROUND = "background";
    public static final String EXTRA_ENABLED = "enabled";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (ACTION_SET.equals(intent.getAction())) {
            Config.setEnabled(context, intent.getBooleanExtra("enabled", false));
        }
    }
}
