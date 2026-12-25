package io.github.hongguo.backgroundplay;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: classes.dex */
final class PlaybackOwnership {
    private Object currentEngine;
    private long nextGeneration;
    private final Map<Object, Record> engines = new WeakHashMap();
    private final Map<Object, WeakReference<Object>> lastOwnerEngines = new WeakHashMap();
    private WeakReference<Object> selectedOwner = new WeakReference<>(null);

    PlaybackOwnership() {
    }

    synchronized void activateOwner(Object obj) {
        if (obj != null) {
            if (this.selectedOwner.get() != obj) {
                this.selectedOwner = new WeakReference<>(obj);
                WeakReference<Object> weakReference = this.lastOwnerEngines.get(obj);
                Record record = this.engines.get(weakReference == null ? null : weakReference.get());
                if (record != null && !record.released && record.owner.get() == obj) {
                    record.retired = false;
                }
            }
        }
    }

    synchronized void bind(Object obj, Object obj2) {
        if (obj == null || obj2 == null) {
            return;
        }
        Record record = record(obj);
        if (record.owner.get() != obj2) {
            long j = this.nextGeneration + 1;
            this.nextGeneration = j;
            record.generation = j;
        }
        record.owner = new WeakReference<>(obj2);
        if (obj == this.currentEngine && !record.released) {
            rememberOwnerEngine(obj, obj2);
        }
    }

    synchronized void rebind(Object obj, Object obj2) {
        if (obj == null || obj2 == null) {
            return;
        }
        Record record = record(obj);
        record.owner = new WeakReference<>(obj2);
        long j = this.nextGeneration + 1;
        this.nextGeneration = j;
        record.generation = j;
        if (this.selectedOwner.get() == obj2) {
            record.retired = false;
            record.released = false;
        }
    }

    synchronized void resetForForeground(Object owner, Object activeEngine) {
        this.engines.clear();
        this.lastOwnerEngines.clear();
        this.currentEngine = null;
        this.selectedOwner = new WeakReference<>(owner);
        this.nextGeneration++;
        if (activeEngine != null) {
            Record record = record(activeEngine);
            record.owner = new WeakReference<>(owner);
            this.currentEngine = activeEngine;
            rememberOwnerEngine(activeEngine, owner);
        }
    }

    synchronized Decision forceAcquire(Object obj) {
        if (obj == null) {
            return new Decision(false, null, "null-engine");
        }
        Record record = record(obj);
        Object owner = this.selectedOwner.get();
        if (owner != null) {
            record.owner = new WeakReference<>(owner);
        }
        record.released = false;
        record.retired = false;
        Object previous = this.currentEngine;
        if (previous == obj) {
            return new Decision(true, null, "user-current");
        }
        if (previous != null) {
            record(previous).retired = true;
        }
        this.currentEngine = obj;
        rememberOwnerEngine(obj, record.owner.get());
        return new Decision(true, previous, previous == null ? "user-first" : "user-handoff");
    }

    synchronized void sourceChanged(Object obj, String str) {
        if (obj != null && str != null) {
            if (!str.isEmpty()) {
                Record record = record(obj);
                if (!str.equals(record.source)) {
                    record.source = str;
                    if (!record.released) {
                        long j = this.nextGeneration + 1;
                        this.nextGeneration = j;
                        record.generation = j;
                        record.retired = false;
                    }
                }
            }
        }
    }

    synchronized Decision acquire(Object obj) {
        try {
            if (obj == null) {
                return new Decision(false, null, "null-engine");
            }
            Record record = record(obj);
            Object obj2 = record.owner.get();
            Object obj3 = this.selectedOwner.get();
            if (obj2 != null && obj2 != obj3) {
                return new Decision(false, null, "inactive-owner");
            }
            if (record.released) {
                return new Decision(false, null, "released");
            }
            if (obj == this.currentEngine) {
                rememberOwnerEngine(obj, obj2);
                return new Decision(true, null, "current");
            }
            if (record.retired) {
                return new Decision(false, null, "retired");
            }
            if (obj2 == null && obj3 != null && this.currentEngine != null) {
                Object currentOwner = ownerOf(this.currentEngine);
                if (currentOwner == null || currentOwner == obj3) {
                    return new Decision(false, null, "unbound");
                }
                // The previous engine still belongs to the activity that is leaving.
                // The new engine's asynchronous play() can run after the new activity
                // became the selected owner but before the native attach hook binds it.
                // Adopt it for the currently selected owner instead of leaving the host
                // stuck in its buffering state until the user taps the screen.
                record.owner = new WeakReference<>(obj3);
                obj2 = obj3;
                HookEntry.log("single player: adopted unbound engine for active owner=" + obj3.getClass().getSimpleName());
            }
            Object obj4 = this.currentEngine;
            if (obj4 != null) {
                record(obj4).retired = true;
            }
            this.currentEngine = obj;
            rememberOwnerEngine(obj, obj2);
            return new Decision(true, obj4, obj4 == null ? "first" : "handoff");
        } catch (Throwable th) {
            throw th;
        }
    }

    synchronized void failedAcquire(Object obj, Object obj2) {
        if (obj != null) {
            if (this.currentEngine == obj) {
                this.currentEngine = obj2;
                if (obj2 != null) {
                    Record record = record(obj2);
                    if (record.released) {
                        this.currentEngine = null;
                    } else {
                        record.retired = false;
                        rememberOwnerEngine(obj2, record.owner.get());
                    }
                }
            }
        }
    }

    synchronized long beginRelease(Object obj) {
        return obj == null ? 0L : record(obj).generation;
    }

    synchronized boolean released(Object obj, long j) {
        Record record = this.engines.get(obj);
        if (record != null && record.generation == j) {
            Object obj2 = record.owner.get();
            WeakReference<Object> weakReference = this.lastOwnerEngines.get(obj2);
            if (weakReference != null && weakReference.get() == obj) {
                this.lastOwnerEngines.remove(obj2);
            }
            record.owner = new WeakReference<>(null);
            record.source = null;
            record.retired = true;
            record.released = true;
            long j2 = this.nextGeneration + 1;
            this.nextGeneration = j2;
            record.generation = j2;
            if (this.currentEngine == obj) {
                this.currentEngine = null;
            }
            return true;
        }
        return false;
    }

    synchronized void released(Object obj) {
        if (obj == null) {
            return;
        }
        released(obj, beginRelease(obj));
    }

    synchronized Object current() {
        return this.currentEngine;
    }

    synchronized Object ownerOf(Object obj) {
        Record record;
        record = this.engines.get(obj);
        return record == null ? null : record.owner.get();
    }

    private void rememberOwnerEngine(Object obj, Object obj2) {
        if (obj2 != null) {
            this.lastOwnerEngines.put(obj2, new WeakReference<>(obj));
        }
    }

    private Record record(Object obj) {
        Record record = this.engines.get(obj);
        if (record != null) {
            return record;
        }
        Record record2 = new Record();
        long j = this.nextGeneration + 1;
        this.nextGeneration = j;
        record2.generation = j;
        this.engines.put(obj, record2);
        return record2;
    }

    private static final class Record {
        long generation;
        WeakReference<Object> owner;
        boolean released;
        boolean retired;
        String source;

        private Record() {
            this.owner = new WeakReference<>(null);
        }
    }

    static final class Decision {
        final boolean allowed;
        final Object previous;
        final String reason;

        Decision(boolean z, Object obj, String str) {
            this.allowed = z;
            this.previous = obj;
            this.reason = str;
        }
    }
}
