package com.txttext.taczlabs.hud.indicator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IndicatorDedupTest {

    @Test
    void deduplicatesGd656ExternalKillAfterTaCZKillForSameEntity() {
        IndicatorStateManager manager = new IndicatorStateManager();

        manager.recordTaCZKill(42, false, 1000L);
        boolean accepted = manager.recordExternalKill(42, true, 1060L);

        assertFalse(accepted, "Duplicate external kill within 150ms must be deduplicated");
        assertEquals(1000L, manager.getLastKillTimeMs());
        assertEquals(1, manager.getKillStreak());
        assertFalse(manager.isLastKillExternal());
        // Headshot metadata from gd656 still enriches if TaCZ missed it
        assertTrue(manager.isLastKillHeadshot());
    }

    @Test
    void allowsDifferentEntityMultiKillWithinWindow() {
        IndicatorStateManager manager = new IndicatorStateManager();

        manager.recordTaCZKill(42, false, 1000L);
        boolean accepted = manager.recordExternalKill(99, false, 1080L);

        assertTrue(accepted, "Kill on a different entity ID should trigger fresh confirmation");
        assertEquals(1080L, manager.getLastKillTimeMs());
        assertEquals(2, manager.getKillStreak());
        assertTrue(manager.isLastKillExternal());
    }

    @Test
    void upgradesExternalKillToTaCZWithoutResettingAnimation() {
        IndicatorStateManager manager = new IndicatorStateManager();

        assertTrue(manager.recordExternalKill(77, false, 2000L));
        manager.recordTaCZKill(77, true, 2040L);

        assertEquals(2000L, manager.getLastKillTimeMs());
        assertEquals(1, manager.getKillStreak());
        assertFalse(manager.isLastKillExternal());
        assertTrue(manager.isLastKillHeadshot());
    }

    @Test
    void killSuppressesSameShotHitButAllowsNextTargetHit() {
        IndicatorStateManager manager = new IndicatorStateManager();

        manager.recordTaCZHit(10, false, 5000L);
        manager.recordTaCZKill(10, false, 5005L);
        assertTrue(manager.shouldSuppressHit(5050L, 420L, true));

        // 80ms later player starts shooting a second enemy
        manager.recordTaCZHit(11, false, 5085L);
        assertFalse(manager.shouldSuppressHit(5100L, 420L, true));
    }
}
