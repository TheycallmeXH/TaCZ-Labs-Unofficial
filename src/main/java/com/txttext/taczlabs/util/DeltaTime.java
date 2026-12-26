package com.txttext.taczlabs.util;

/**
 * Clamped frame delta-time tracker for frame-rate-independent HUD animations.
 */
public class DeltaTime {
    private static final float MAX_DELTA_SEC = 0.05f;

    private float deltaSec;
    private long lastTimeNanos;

    public DeltaTime() {
        this.lastTimeNanos = System.nanoTime();
    }

    public void updateTime() {
        long now = System.nanoTime();
        float raw = (now - lastTimeNanos) / 1_000_000_000f;
        this.lastTimeNanos = now;
        if (raw < 0f || !Float.isFinite(raw)) {
            this.deltaSec = 0f;
        } else {
            this.deltaSec = Math.min(raw, MAX_DELTA_SEC);
        }
    }

    public float updateTimeAndGetDeltaSec() {
        this.updateTime();
        return this.deltaSec;
    }

    public void reset() {
        this.lastTimeNanos = System.nanoTime();
        this.deltaSec = 0f;
    }

    public float getDeltaDec() {
        return deltaSec;
    }

    public long getLastTime() {
        return lastTimeNanos;
    }
}
