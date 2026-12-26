package com.txttext.taczlabs.hud.crosshair;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SpreadAndCustomCrosshairTest {

    @Test
    void resolvesPerGunCustomCrosshairsCaseInsensitively() {
        List<String> rules = List.of(
                "tacz:ak47 = crosshair",
                "TACZ:M870=RECT",
                "tacz:deagle=point",
                "invalid_entry_without_equals",
                "tacz:bad=NON_EXISTENT"
        );

        assertEquals(CrosshairType.CROSSHAIR, CrosshairRuleResolver.resolveCustomOverride("tacz:ak47", rules));
        assertEquals(CrosshairType.RECT, CrosshairRuleResolver.resolveCustomOverride("tacz:m870", rules));
        assertEquals(CrosshairType.POINT, CrosshairRuleResolver.resolveCustomOverride("tacz:deagle", rules));
        assertNull(CrosshairRuleResolver.resolveCustomOverride("tacz:bad", rules));
        assertNull(CrosshairRuleResolver.resolveCustomOverride("tacz:glock_17", rules));
    }

    @Test
    void exponentialSmoothingIsFrameRateIndependent() {
        float speed = 15.0f;

        // Simulate 0.25s at 30 FPS vs 240 FPS
        float v30 = 20.0f;
        for (int i = 0; i < 8; i++) {
            v30 = CrosshairRuleResolver.expDecayToZero(v30, speed, 0.25f / 8.0f);
        }

        float v240 = 20.0f;
        for (int i = 0; i < 60; i++) {
            v240 = CrosshairRuleResolver.expDecayToZero(v240, speed, 0.25f / 60.0f);
        }

        assertEquals(v30, v240, 1e-3f, "Decay over identical wall-clock duration must match across framerates");
    }
}
