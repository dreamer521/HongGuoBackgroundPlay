package io.github.hongguo.backgroundplay;

import android.graphics.Rect;
import android.graphics.Region;
import android.os.Build;
import android.view.MotionEvent;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.ToIntFunction;

/* JADX INFO: loaded from: classes.dex */
final class ListenControlsUi {
    private static final int LIST = 2131831025;
    private static final int BACK = 2131826511;
    private static final int PLAY = 2131820622;
    private static final int FORWARD = 2131826512;
    private static final int TIMER = 2131834097;
    private static final int MORE = 2131830388;
    private static final int[] IDS = {LIST, BACK, PLAY, FORWARD, TIMER, MORE};
    private static final String[] LABELS = {"选择剧集", "快退15秒", "播放或暂停", "快进15秒", "定时关闭", "更多播放设置"};

    private ListenControlsUi() {
    }

    static void attach(View view) {
        int i = 0;
        while (true) {
            int[] iArr = IDS;
            if (i >= iArr.length) {
                break;
            }
            View viewFindViewById = view.findViewById(iArr[i]);
            if (viewFindViewById != null) {
                if (viewFindViewById.getContentDescription() == null || viewFindViewById.getContentDescription().length() == 0) {
                    viewFindViewById.setContentDescription(LABELS[i]);
                }
                if (viewFindViewById.getTooltipText() == null) {
                    viewFindViewById.setTooltipText(LABELS[i]);
                }
                viewFindViewById.setImportantForAccessibility(1);
            }
            i++;
        }
        if (Build.VERSION.SDK_INT < 29 || !(view instanceof ViewGroup) || (view.getTouchDelegate() instanceof ControlsTouchDelegate) || view.getTouchDelegate() != null) {
            return;
        }
        view.setTouchDelegate(new ControlsTouchDelegate((ViewGroup) view));
    }

    static void install(HookEntry hookEntry, Class<?> cls) throws ReflectiveOperationException {
        Method declaredMethod = cls.getDeclaredMethod("a", Integer.TYPE);
        final Field declaredField = cls.getDeclaredField("f");
        declaredField.setAccessible(true);
        hookEntry.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: io.github.hongguo.backgroundplay.ListenControlsUi$$ExternalSyntheticLambda0
            public final Object intercept(XposedInterface.Chain chain) throws Throwable {
                return ListenControlsUi.lambda$install$0(declaredField, chain);
            }
        });
    }

    static /* synthetic */ Object lambda$install$0(Field field, XposedInterface.Chain chain) throws Throwable {
        String str;
        Object objProceed = chain.proceed();
        View viewFindViewById = ((View) chain.getThisObject()).findViewById(PLAY);
        if (viewFindViewById != null) {
            int i = field.getInt(chain.getThisObject());
            if (i == 0) {
                str = "暂停";
            } else {
                str = i == 2 ? "正在缓冲" : "播放";
            }
            viewFindViewById.setContentDescription(str);
            viewFindViewById.setTooltipText(str);
        }
        return objProceed;
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class ControlsTouchDelegate extends TouchDelegate {
        TouchDelegate active;
        final ViewGroup owner;
        final List<Target> targets;

        ControlsTouchDelegate(ViewGroup viewGroup) {
            super(new Rect(), viewGroup);
            this.targets = new ArrayList();
            this.owner = viewGroup;
        }

        void update() {
            this.targets.clear();
            int iRound = Math.round(this.owner.getResources().getDisplayMetrics().density * 22.0f);
            for (int i : ListenControlsUi.IDS) {
                View viewFindViewById = this.owner.findViewById(i);
                if (viewFindViewById != null && viewFindViewById.getVisibility() == 0 && viewFindViewById.isEnabled()) {
                    Rect rect = new Rect();
                    viewFindViewById.getDrawingRect(rect);
                    this.owner.offsetDescendantRectToMyCoords(viewFindViewById, rect);
                    if (!rect.isEmpty()) {
                        this.targets.add(new Target(viewFindViewById, rect));
                    }
                }
            }
            Collections.sort(this.targets, Comparator.comparingInt(new ToIntFunction() { // from class: io.github.hongguo.backgroundplay.ListenControlsUi$ControlsTouchDelegate$$ExternalSyntheticLambda0
                @Override // java.util.function.ToIntFunction
                public final int applyAsInt(Object obj) {
                    return ((ListenControlsUi.Target) obj).centerX;
                }
            }));
            int i2 = 0;
            while (i2 < this.targets.size()) {
                Target target = this.targets.get(i2);
                Rect rect2 = target.bounds;
                int iCenterY = rect2.centerY();
                rect2.left = Math.min(rect2.left, target.centerX - iRound);
                rect2.right = Math.max(rect2.right, target.centerX + iRound);
                rect2.top = Math.max(0, Math.min(rect2.top, iCenterY - iRound));
                rect2.bottom = Math.min(this.owner.getHeight(), Math.max(rect2.bottom, iCenterY + iRound));
                int i3 = i2 == 0 ? 0 : (this.targets.get(i2 - 1).centerX + target.centerX) / 2;
                int width = i2 == this.targets.size() + (-1) ? this.owner.getWidth() : (target.centerX + this.targets.get(i2 + 1).centerX) / 2;
                rect2.left = Math.max(i3, rect2.left);
                rect2.right = Math.min(width, rect2.right);
                target.delegate = new TouchDelegate(rect2, target.view);
                i2++;
            }
        }

        @Override // android.view.TouchDelegate
        public boolean onTouchEvent(MotionEvent motionEvent) {
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                update();
                this.active = null;
                for (Target target : this.targets) {
                    if (target.bounds.contains((int) motionEvent.getX(), (int) motionEvent.getY())) {
                        this.active = target.delegate;
                        break;
                    }
                }
            }
            TouchDelegate touchDelegate = this.active;
            if (touchDelegate == null) {
                return false;
            }
            MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
            boolean z = actionMasked == 5 || actionMasked == 6;
            if (z) {
                try {
                    motionEventObtain.setAction(3);
                } finally {
                    motionEventObtain.recycle();
                    if (z || actionMasked == 1 || actionMasked == 3) {
                        this.active = null;
                    }
                }
            }
            return touchDelegate.onTouchEvent(motionEventObtain);
        }

        @Override // android.view.TouchDelegate
        public AccessibilityNodeInfo.TouchDelegateInfo getTouchDelegateInfo() {
            update();
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            for (Target target : this.targets) {
                if (!target.bounds.isEmpty()) {
                    linkedHashMap.put(new Region(target.bounds), target.view);
                }
            }
            return linkedHashMap.isEmpty() ? super.getTouchDelegateInfo() : new AccessibilityNodeInfo.TouchDelegateInfo(linkedHashMap);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class Target {
        final Rect bounds;
        final int centerX;
        TouchDelegate delegate;
        final View view;

        Target(View view, Rect rect) {
            this.view = view;
            this.bounds = rect;
            this.centerX = rect.centerX();
        }
    }
}
