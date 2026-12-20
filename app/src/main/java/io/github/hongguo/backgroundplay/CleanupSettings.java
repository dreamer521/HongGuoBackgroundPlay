package io.github.hongguo.backgroundplay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Map;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: classes.dex */
final class CleanupSettings {
    private static final Map<View, View.OnLongClickListener> TITLES = new WeakHashMap();
    private static final String TOOLTIP = "长按打开模块设置";

    private CleanupSettings() {
    }

    static void attachToTitle(Object obj) {
        if (obj instanceof View) {
            View view = (View) obj;
            if (HostSettingsEntry.isSupportedHost(view.getContext())) {
                int identifier = view.getResources().getIdentifier("kfs", "id", view.getContext().getPackageName());
                View viewFindViewById = identifier == 0 ? null : view.findViewById(identifier);
                if (viewFindViewById instanceof TextView) {
                    TextView textView = (TextView) viewFindViewById;
                    Map<View, View.OnLongClickListener> map = TITLES;
                    synchronized (map) {
                        if (map.containsKey(textView)) {
                            return;
                        }
                        if (textView.isLongClickable()) {
                            return;
                        }
                        View.OnLongClickListener onLongClickListener = new View.OnLongClickListener() { // from class: io.github.hongguo.backgroundplay.CleanupSettings$$ExternalSyntheticLambda1
                            @Override // android.view.View.OnLongClickListener
                            public final boolean onLongClick(View view2) {
                                return CleanupSettings.lambda$attachToTitle$0(view2);
                            }
                        };
                        textView.setOnLongClickListener(onLongClickListener);
                        textView.setTooltipText(TOOLTIP);
                        synchronized (map) {
                            map.put(textView, onLongClickListener);
                        }
                    }
                }
            }
        }
    }

    static /* synthetic */ boolean lambda$attachToTitle$0(View view) {
        Activity activity = activity(view.getContext());
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            try {
                show(activity);
                return true;
            } catch (LinkageError | RuntimeException e) {
                HookEntry.log("module settings dialog unavailable", e);
            }
        }
        return false;
    }

    static void show(final Activity activity) {
        String str;
        if (HostSettingsEntry.isSupportedHost(activity)) {
            ModuleFeatures.initialize(activity.getApplicationContext());
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            int iRound = Math.round(activity.getResources().getDisplayMetrics().density * 20.0f);
            int i = iRound / 2;
            linearLayout.setPadding(iRound, i, iRound, i);
            final String strDisplayName = HostTargets.displayName(activity.getPackageName());
            final boolean zComponentsAvailable = ModuleFeatures.componentsAvailable(activity);
            StringBuilder sbAppend = new StringBuilder("设置保存在").append(strDisplayName).append("本机；去广告、后台播放和本地会员分别控制。");
            if (zComponentsAvailable) {
                str = "组件精简对已验证的宿主版本生效。";
            } else {
                str = "当前宿主版本未适配组件精简。";
            }
            text(linearLayout, sbAppend.append(str).toString(), 14);
            section(linearLayout, "去广告");
            final CheckBox checkBoxFeature = feature(linearLayout, "启用去广告", ModuleFeatures.adsEnabled());
            text(linearLayout, "控制已适配的广告决策与 SDK 广告配置。保存后新的广告配置请求会读取此开关。", 12);
            section(linearLayout, "组件精简");
            final CheckBox checkBoxFeature2 = feature(linearLayout, "启用组件精简", ModuleFeatures.componentsEnabled());
            checkBoxFeature2.setEnabled(zComponentsAvailable);
            if (zComponentsAvailable) {
                text(linearLayout, "仅控制已验证播放页的弹幕输入入口；更改后请重新进入页面。", 12);
            } else {
                text(linearLayout, "此主机版本尚未验证组件映射，开关暂时不可用；其他原生播放控件保持不变。", 12);
            }
            section(linearLayout, "后台播放");
            final CheckBox checkBoxFeature3 = feature(linearLayout, "允许切到后台后继续播放", HookEntry.isBackgroundPlaybackEnabled());
            section(linearLayout, "本地会员");
            final CheckBox checkBoxFeature4 = feature(linearLayout, "启用本机会员（VIP）", ModuleFeatures.vipEnabled());
            text(linearLayout, "只改写本机内存中的会员判断：会员到期显示、免广告、下载/离线/听书特权。不修改服务端账号数据，不涉及支付；服务端强校验的内容仍以服务端为准。", 12);
            ScrollView scrollView = new ScrollView(activity);
            scrollView.addView(linearLayout);
            final AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setTitle(strDisplayName + "模块设置 · 1.1.12-multihost").setView(scrollView).setPositiveButton("保存", (DialogInterface.OnClickListener) null).setNeutralButton("恢复默认", (DialogInterface.OnClickListener) null).setNegativeButton("取消", (DialogInterface.OnClickListener) null).create();
            alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: io.github.hongguo.backgroundplay.CleanupSettings$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnShowListener
                public final void onShow(DialogInterface dialogInterface) {
                    CleanupSettings.lambda$show$3(alertDialogCreate, activity, checkBoxFeature, zComponentsAvailable, checkBoxFeature2, checkBoxFeature4, checkBoxFeature3, strDisplayName, dialogInterface);
                }
            });
            alertDialogCreate.show();
        }
    }

    static /* synthetic */ void lambda$show$3(final AlertDialog alertDialog, final Activity activity, final CheckBox checkBox, final boolean z, final CheckBox checkBox2, final CheckBox checkBox3, final CheckBox checkBox4, final String str, DialogInterface dialogInterface) {
        alertDialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: io.github.hongguo.backgroundplay.CleanupSettings$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CleanupSettings.lambda$show$1(activity, checkBox, z, checkBox2, checkBox3, checkBox4, str, alertDialog, view);
            }
        });
        alertDialog.getButton(-3).setOnClickListener(new View.OnClickListener() { // from class: io.github.hongguo.backgroundplay.CleanupSettings$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CleanupSettings.lambda$show$2(activity, str, alertDialog, view);
            }
        });
    }

    static /* synthetic */ void lambda$show$1(Activity activity, CheckBox checkBox, boolean z, CheckBox checkBox2, CheckBox checkBox3, CheckBox checkBox4, String str, AlertDialog alertDialog, View view) {
        try {
            ModuleFeatures.setAll(activity, checkBox.isChecked(), z && checkBox2.isChecked(), checkBox3.isChecked());
            HookEntry.setBackgroundPlaybackEnabled(activity, checkBox4.isChecked());
            ComponentTrimHooks.refreshAll();
            ModuleFeatures.refreshVisibleViews();
            Toast.makeText(activity, "模块设置已保存；重启" + str + "后完整应用设置", 1).show();
            alertDialog.dismiss();
        } catch (LinkageError | RuntimeException e) {
            HookEntry.log("module settings save failed", e);
            Toast.makeText(activity, "保存未完成，请重试", 1).show();
        }
    }

    static /* synthetic */ void lambda$show$2(Activity activity, String str, AlertDialog alertDialog, View view) {
        try {
            ModuleFeatures.reset(activity);
            HookEntry.setBackgroundPlaybackEnabled(activity, true);
            ComponentTrimHooks.refreshAll();
            ModuleFeatures.refreshVisibleViews();
            Toast.makeText(activity, "已恢复默认设置；请重启" + str, 0).show();
            alertDialog.dismiss();
        } catch (LinkageError | RuntimeException e) {
            HookEntry.log("module settings reset failed", e);
            Toast.makeText(activity, "恢复未完成，请重试", 1).show();
        }
    }

    private static CheckBox feature(LinearLayout linearLayout, String str, boolean z) {
        CheckBox checkBox = new CheckBox(linearLayout.getContext());
        checkBox.setText(str);
        checkBox.setTextSize(15.0f);
        checkBox.setChecked(z);
        linearLayout.addView(checkBox, new LinearLayout.LayoutParams(-1, -2));
        return checkBox;
    }

    private static void section(LinearLayout linearLayout, String str) {
        TextView textView = new TextView(linearLayout.getContext());
        textView.setText(str);
        textView.setTextSize(16.0f);
        textView.setTypeface(textView.getTypeface(), 1);
        textView.setPadding(0, Math.round(linearLayout.getResources().getDisplayMetrics().density * 12.0f), 0, 0);
        linearLayout.addView(textView);
    }

    private static void text(LinearLayout linearLayout, String str, int i) {
        TextView textView = new TextView(linearLayout.getContext());
        textView.setText(str);
        textView.setTextSize(i);
        linearLayout.addView(textView);
    }

    private static Activity activity(Context context) {
        Context baseContext;
        int i = 0;
        while (i < 12 && context != null) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            if (!(context instanceof ContextWrapper) || (baseContext = ((ContextWrapper) context).getBaseContext()) == context) {
                return null;
            }
            i++;
            context = baseContext;
        }
        return null;
    }
}
