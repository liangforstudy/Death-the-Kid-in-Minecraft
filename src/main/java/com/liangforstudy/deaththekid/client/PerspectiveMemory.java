package com.liangforstudy.deaththekid.client;

/**
 * Remembers the camera perspective from before Meister Mode, so turning Meister Mode off
 * restores it (docs/spec.md, Phase C1). Generic and free of client classes so it can be
 * unit-tested; {@link MeisterCamera} uses it with Minecraft's CameraType.
 */
public final class PerspectiveMemory<T> {
    private T saved;

    /** Meister Mode turned on: remember {@code current} (once) and return the view to switch to. */
    public T enter(T current, T meisterView) {
        if (saved == null) saved = current;
        return meisterView;
    }

    /** Meister Mode turned off: return the remembered view, or {@code current} if none. */
    public T exit(T current) {
        T restore = saved != null ? saved : current;
        saved = null;
        return restore;
    }

    public void clear() {
        saved = null;
    }
}
