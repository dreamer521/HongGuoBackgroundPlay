package io.github.hongguo.backgroundplay;

/* JADX INFO: loaded from: classes.dex */
final class ComponentTrimPolicy {

    enum Kind {
        NONE,
        DANMAKU_INPUT
    }

    private ComponentTrimPolicy() {
    }

    static Kind match(String str, String str2, boolean z, boolean z2) {
        if (z2 || "apb".equals(str2)) {
            return Kind.NONE;
        }
        return ("com.dragon.read.component.shortvideo.danmaku.PublishDanmakuEntranceView".equals(str) && "h2f".equals(str2)) ? Kind.DANMAKU_INPUT : Kind.NONE;
    }

    static Kind matchForced(String str) {
        return "com.dragon.read.component.shortvideo.danmaku.PublishDanmakuEntranceView".equals(str) ? Kind.DANMAKU_INPUT : Kind.NONE;
    }

    static boolean protectedContent(String str) {
        return str.endsWith(".DanmakuView") || str.endsWith(".BarrageView") || str.endsWith(".DanmakuSurfaceView");
    }

    static final class Visibility {
        private int nativeValue;

        Visibility(int i) {
            this.nativeValue = i;
        }

        synchronized void nativeRequested(int i) {
            this.nativeValue = i;
        }

        synchronized int desired(boolean z) {
            return z ? 8 : this.nativeValue;
        }
    }
}
