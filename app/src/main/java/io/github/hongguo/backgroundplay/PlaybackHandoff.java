package io.github.hongguo.backgroundplay;

/* JADX INFO: loaded from: classes.dex */
final class PlaybackHandoff {
    private Object deferredActivity;
    private Object deferredEngine;
    private Object leavingActivity;
    private long protectionDeadline;

    PlaybackHandoff() {
    }

    synchronized void beginPause(Object obj, long j) {
        this.leavingActivity = obj;
        this.protectionDeadline = j + 3000;
    }

    synchronized boolean deferPause(Object obj, long j) {
        Object obj2 = this.leavingActivity;
        if (obj2 != null && j <= this.protectionDeadline) {
            if (this.deferredEngine != obj) {
                this.deferredEngine = obj;
                this.deferredActivity = obj2;
            }
            return true;
        }
        return false;
    }

    synchronized Object foreground(Object obj, boolean z) {
        this.leavingActivity = null;
        if (this.deferredEngine == null) {
            return null;
        }
        if (this.deferredActivity != obj) {
            return takeDeferredPause();
        }
        if (z) {
            takeDeferredPause();
        }
        return null;
    }

    synchronized Object beforePlay(Object obj) {
        return this.deferredEngine != obj ? takeDeferredPause() : null;
    }

    synchronized void paused(Object obj) {
        if (this.deferredEngine == obj) {
            takeDeferredPause();
        }
    }

    synchronized void reset() {
        this.leavingActivity = null;
        this.deferredActivity = null;
        this.deferredEngine = null;
        this.protectionDeadline = 0L;
    }

    private Object takeDeferredPause() {
        Object obj = this.deferredEngine;
        this.deferredEngine = null;
        this.deferredActivity = null;
        return obj;
    }
}
