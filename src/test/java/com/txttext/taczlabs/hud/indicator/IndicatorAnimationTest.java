package com.txttext.taczlabs.hud.indicator;

import com.txttext.taczlabs.config.fileconfig.IndicatorConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IndicatorAnimationTest {

    @Test
    void hitIndicatorAnimatesImpactHoldAndFadeOut() {
        long duration = 260L;

        IndicatorAnimation.HitFrame start = IndicatorAnimation.evaluateHit(
                0, duration, false, 1, 3.0f, 5.0f, 1.25f, 2.6f, true, 12.0f, 0.35f, 0.0f, 0.85f
        );
        IndicatorAnimation.HitFrame hold = IndicatorAnimation.evaluateHit(
                80, duration, false, 1, 3.0f, 5.0f, 1.25f, 2.6f, true, 12.0f, 0.35f, 0.0f, 0.85f
        );
        IndicatorAnimation.HitFrame fading = IndicatorAnimation.evaluateHit(
                220, duration, false, 1, 3.0f, 5.0f, 1.25f, 2.6f, true, 12.0f, 0.35f, 0.0f, 0.85f
        );
        IndicatorAnimation.HitFrame done = IndicatorAnimation.evaluateHit(
                260, duration, false, 1, 3.0f, 5.0f, 1.25f, 2.6f, true, 12.0f, 0.35f, 0.0f, 0.85f
        );

        assertTrue(start.active());
        assertTrue(hold.active());
        assertTrue(fading.active());
        assertFalse(done.active());

        assertTrue(start.armLength() > hold.armLength());
        assertEquals(1.0f, hold.alpha(), 1e-4f);
        assertTrue(fading.alpha() > 0.0f && fading.alpha() < 0.5f);
    }

    @Test
    void hitIndicatorAdaptsToCrosshairSpreadAndTightensInAds() {
        IndicatorAnimation.HitFrame hipWide = IndicatorAnimation.evaluateHit(
                80, 260, false, 1, 3.0f, 5.0f, 1.25f, 2.6f, true, 20.0f, 0.35f, 0.0f, 0.85f
        );
        IndicatorAnimation.HitFrame hipTight = IndicatorAnimation.evaluateHit(
                80, 260, false, 1, 3.0f, 5.0f, 1.25f, 2.6f, true, 4.0f, 0.35f, 0.0f, 0.85f
        );
        IndicatorAnimation.HitFrame ads = IndicatorAnimation.evaluateHit(
                80, 260, false, 1, 3.0f, 5.0f, 1.25f, 2.6f, true, 20.0f, 0.35f, 1.0f, 0.85f
        );

        assertTrue(hipWide.innerGap() > hipTight.innerGap());
        assertTrue(ads.innerGap() < hipWide.innerGap());
        assertTrue(ads.armLength() < hipWide.armLength());
    }

    @Test
    void r6sKillConvergesInwardAtConfigurableDuration() {
        long duration = 460L;

        // Slower convergence (200ms) vs faster convergence (60ms) at t = 65ms
        IndicatorAnimation.KillFrame slowAt65 = IndicatorAnimation.evaluateKill(
                65, duration, 200, false,
                IndicatorConfig.KillIndicatorStyle.R6S_CLASSIC_UNIFIED,
                IndicatorConfig.KillAnimDirection.CONVERGE_INWARD,
                9.0f, 1.8f, 8.5f, 2.0f, 0.0f, 0.92f, true
        );
        IndicatorAnimation.KillFrame fastAt65 = IndicatorAnimation.evaluateKill(
                65, duration, 60, false,
                IndicatorConfig.KillIndicatorStyle.R6S_CLASSIC_UNIFIED,
                IndicatorConfig.KillAnimDirection.CONVERGE_INWARD,
                9.0f, 1.8f, 8.5f, 2.0f, 0.0f, 0.92f, true
        );
        IndicatorAnimation.KillFrame slowLocked = IndicatorAnimation.evaluateKill(
                220, duration, 200, false,
                IndicatorConfig.KillIndicatorStyle.R6S_CLASSIC_UNIFIED,
                IndicatorConfig.KillAnimDirection.CONVERGE_INWARD,
                9.0f, 1.8f, 8.5f, 2.0f, 0.0f, 0.92f, true
        );

        assertTrue(slowAt65.active());
        assertTrue(slowAt65.innerGap() > fastAt65.innerGap() + 2.0f,
                "Longer convergeDurationMs must keep blades visibly further out mid-sweep");
        assertEquals(1.8f, fastAt65.innerGap(), 1e-3f);
        assertEquals(1.8f, slowLocked.innerGap(), 1e-3f);
        assertEquals(1.0f, slowLocked.alpha(), 1e-4f);
    }

    @Test
    void r6sKillSupportsOutwardBurstAndUnifiedHeadshotHotCore() {
        long duration = 460L;

        IndicatorAnimation.KillFrame outwardStart = IndicatorAnimation.evaluateKill(
                0, duration, 135, true,
                IndicatorConfig.KillIndicatorStyle.R6S_ENHANCED_HEADSHOT,
                IndicatorConfig.KillAnimDirection.EXPAND_OUTWARD,
                9.0f, 1.8f, 8.5f, 2.0f, 0.0f, 0.92f, true
        );
        IndicatorAnimation.KillFrame outwardHold = IndicatorAnimation.evaluateKill(
                180, duration, 135, true,
                IndicatorConfig.KillIndicatorStyle.R6S_ENHANCED_HEADSHOT,
                IndicatorConfig.KillAnimDirection.EXPAND_OUTWARD,
                9.0f, 1.8f, 8.5f, 2.0f, 0.0f, 0.92f, true
        );
        IndicatorAnimation.KillFrame unified = IndicatorAnimation.evaluateKill(
                180, duration, 135, true,
                IndicatorConfig.KillIndicatorStyle.R6S_CLASSIC_UNIFIED,
                IndicatorConfig.KillAnimDirection.CONVERGE_INWARD,
                9.0f, 1.8f, 8.5f, 2.0f, 0.0f, 0.92f, true
        );
        IndicatorAnimation.KillFrame fadeEnd = IndicatorAnimation.evaluateKill(
                460, duration, 135, true,
                IndicatorConfig.KillIndicatorStyle.R6S_ENHANCED_HEADSHOT,
                IndicatorConfig.KillAnimDirection.CONVERGE_INWARD,
                9.0f, 1.8f, 8.5f, 2.0f, 0.0f, 0.92f, true
        );

        assertTrue(outwardHold.innerGap() > outwardStart.innerGap());
        assertTrue(outwardHold.headshotHotCore());
        assertTrue(outwardHold.hotCoreAlpha() > 0.5f);
        assertFalse(unified.headshotHotCore());
        assertTrue(outwardHold.armLength() > unified.armLength());
        assertFalse(fadeEnd.active());
    }
}
