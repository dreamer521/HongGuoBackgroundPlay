package io.github.hongguo.backgroundplay;

import android.app.Application;
import io.github.libxposed.service.XposedService;
import io.github.libxposed.service.XposedServiceHelper;

/* JADX INFO: loaded from: classes.dex */
public final class HongGuoApplication extends Application implements XposedServiceHelper.OnServiceListener {
    private static volatile XposedService service;

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        XposedServiceHelper.registerListener(this);
    }

    @Override // io.github.libxposed.service.XposedServiceHelper.OnServiceListener
    public void onServiceBind(XposedService xposedService) {
        service = xposedService;
        Config.syncRemote(Config.enabled(this));
    }

    @Override // io.github.libxposed.service.XposedServiceHelper.OnServiceListener
    public void onServiceDied(XposedService xposedService) {
        if (service == xposedService) {
            service = null;
        }
    }

    static XposedService getService() {
        return service;
    }
}
