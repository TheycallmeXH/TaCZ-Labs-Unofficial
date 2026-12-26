package com.txttext.taczlabs.hud.indicator;

/**
 * Tracks client-side hit and kill indicator state with cross-mod deduplication
 * (between TaCZ gun events, TaCZ timestamp fallbacks, and gd656killicon callbacks).
 * Supports injectable timestamps for deterministic unit testing.
 */
public final class IndicatorStateManager {
    public static final long CROSS_MOD_DEDUP_WINDOW_MS = 150L;
    public static final long FALLBACK_DEDUP_WINDOW_MS = 30L;
    private static final long STREAK_WINDOW_MS = 650L;
    private static final long KILL_SUPPRESS_GRACE_MS = 35L;

    private static final IndicatorStateManager INSTANCE = new IndicatorStateManager();

    private long lastHitTimeMs = -1L;
    private boolean lastHitHeadshot = false;
    private int lastHitEntityId = -1;
    private int hitStreak = 0;

    private long lastKillTimeMs = -1L;
    private boolean lastKillHeadshot = false;
    private int lastKillEntityId = -1;
    private boolean lastKillExternal = false;
    private int killStreak = 0;

    public IndicatorStateManager() {
    }

    public static IndicatorStateManager getInstance() {
        return INSTANCE;
    }

    public void reset() {
        lastHitTimeMs = -1L;
        lastHitHeadshot = false;
        lastHitEntityId = -1;
        hitStreak = 0;
        lastKillTimeMs = -1L;
        lastKillHeadshot = false;
        lastKillEntityId = -1;
        lastKillExternal = false;
        killStreak = 0;
    }

    /**
     * Records a hit from TaCZ's {@code EntityHurtByGunEvent.Post}.
     */
    public void recordTaCZHit(int entityId, boolean headshot, long nowMs) {
        if (lastHitTimeMs > 0 && nowMs - lastHitTimeMs <= STREAK_WINDOW_MS) {
            hitStreak = Math.min(hitStreak + 1, 10);
        } else {
            hitStreak = 1;
        }
        lastHitTimeMs = nowMs;
        lastHitHeadshot = headshot;
        lastHitEntityId = entityId;
    }

    /**
     * Records a hit triggered via TaCZ's static {@code RenderCrosshairEvent.markHitTimestamp()}
     * (used as fallback when addons invoke markHitTimestamp directly).
     */
    public void recordFallbackHit(long nowMs) {
        if (lastHitTimeMs > 0 && nowMs - lastHitTimeMs <= FALLBACK_DEDUP_WINDOW_MS) {
            return;
        }
        recordTaCZHit(-1, false, nowMs);
    }

    /**
     * Upgrades the most recent hit/kill to headshot when {@code markHeadShotTimestamp()} is invoked.
     */
    public void recordFallbackHeadshot(long nowMs) {
        if (lastKillTimeMs > 0 && nowMs - lastKillTimeMs <= FALLBACK_DEDUP_WINDOW_MS) {
            lastKillHeadshot = true;
        }
        if (lastHitTimeMs > 0 && nowMs - lastHitTimeMs <= FALLBACK_DEDUP_WINDOW_MS) {
            lastHitHeadshot = true;
        }
    }

    /**
     * Records a kill from TaCZ's {@code EntityKillByGunEvent}.
     */
    public void recordTaCZKill(int entityId, boolean headshot, long nowMs) {
        // If gd656killicon packet arrived just ahead of TaCZ client event for the same entity,
        // promote cleanly without re-snapping the animation mid-flight.
        if (lastKillExternal && isDuplicateKill(entityId, nowMs, CROSS_MOD_DEDUP_WINDOW_MS)) {
            lastKillExternal = false;
            if (headshot) {
                lastKillHeadshot = true;
            }
            if (entityId >= 0) {
                lastKillEntityId = entityId;
            }
            return;
        }

        if (lastKillTimeMs > 0 && nowMs - lastKillTimeMs <= 4000L) {
            killStreak++;
        } else {
            killStreak = 1;
        }
        lastKillTimeMs = nowMs;
        lastKillHeadshot = headshot;
        lastKillEntityId = entityId;
        lastKillExternal = false;
    }

    /**
     * Fallback hook from {@code RenderCrosshairEvent.markKillTimestamp()}.
     */
    public void recordFallbackKill(long nowMs) {
        if (lastKillTimeMs > 0 && nowMs - lastKillTimeMs <= FALLBACK_DEDUP_WINDOW_MS) {
            return;
        }
        recordTaCZKill(-1, false, nowMs);
    }

    /**
     * Records a kill confirmed by an external UI mod (such as gd656killicon).
     * Deduplicated against TaCZ gun kills within {@link #CROSS_MOD_DEDUP_WINDOW_MS}.
     *
     * @return true if this external kill was accepted and triggered a fresh indicator
     */
    public boolean recordExternalKill(int entityId, boolean headshot, long nowMs) {
        if (isDuplicateKill(entityId, nowMs, CROSS_MOD_DEDUP_WINDOW_MS)) {
            if (headshot && !lastKillHeadshot) {
                lastKillHeadshot = true;
            }
            return false;
        }
        if (lastKillTimeMs > 0 && nowMs - lastKillTimeMs <= 4000L) {
            killStreak++;
        } else {
            killStreak = 1;
        }
        lastKillTimeMs = nowMs;
        lastKillHeadshot = headshot;
        lastKillEntityId = entityId;
        lastKillExternal = true;
        return true;
    }

    private boolean isDuplicateKill(int entityId, long nowMs, long windowMs) {
        if (lastKillTimeMs < 0 || nowMs - lastKillTimeMs > windowMs) {
            return false;
        }
        // Same valid entity ID -> definitely the same kill
        if (entityId >= 0 && lastKillEntityId >= 0) {
            return entityId == lastKillEntityId;
        }
        // If either side lacked an entity ID, deduplicate tightly within window
        return true;
    }

    public boolean isKillActive(long nowMs, long killDurationMs) {
        return lastKillTimeMs > 0 && nowMs >= lastKillTimeMs && (nowMs - lastKillTimeMs) < killDurationMs;
    }

    public boolean isHitActive(long nowMs, long hitDurationMs) {
        return lastHitTimeMs > 0 && nowMs >= lastHitTimeMs && (nowMs - lastHitTimeMs) < hitDurationMs;
    }

    /**
     * Returns true when an active kill X should suppress the underlying hit marker
     * (i.e. same lethal shot), while still allowing subsequent hits on a new target after a short grace window.
     */
    public boolean shouldSuppressHit(long nowMs, long killDurationMs, boolean killOverridesHit) {
        if (!killOverridesHit || !isKillActive(nowMs, killDurationMs)) {
            return false;
        }
        // If a brand-new hit occurred meaningfully after the kill, let the player see feedback on the next enemy
        return lastHitTimeMs <= lastKillTimeMs + KILL_SUPPRESS_GRACE_MS;
    }

    public long getLastHitTimeMs() {
        return lastHitTimeMs;
    }

    public boolean isLastHitHeadshot() {
        return lastHitHeadshot;
    }

    public int getHitStreak() {
        return hitStreak;
    }

    public long getLastKillTimeMs() {
        return lastKillTimeMs;
    }

    public boolean isLastKillHeadshot() {
        return lastKillHeadshot;
    }

    public boolean isLastKillExternal() {
        return lastKillExternal;
    }

    public int getKillStreak() {
        return killStreak;
    }
}
