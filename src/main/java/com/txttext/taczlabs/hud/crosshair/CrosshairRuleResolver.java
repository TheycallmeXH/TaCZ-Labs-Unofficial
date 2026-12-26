package com.txttext.taczlabs.hud.crosshair;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/**
 * Pure helper for resolving per-gun custom crosshair overrides and spread smoothing math.
 * Designed with no Minecraft runtime dependencies so it can be unit tested directly.
 */
public final class CrosshairRuleResolver {
    private CrosshairRuleResolver() {
    }

    /**
     * Looks up a custom crosshair override for a given gun ID (e.g. "tacz:ak47").
     * Entries follow the syntax "namespace:path=CROSSHAIR_TYPE".
     */
    @Nullable
    public static CrosshairType resolveCustomOverride(@Nullable String gunId, @Nullable List<? extends String> rules) {
        if (gunId == null || gunId.isEmpty() || rules == null || rules.isEmpty()) {
            return null;
        }
        String normalizedGunId = gunId.trim().toLowerCase(Locale.ROOT);
        for (String rawRule : rules) {
            if (rawRule == null) {
                continue;
            }
            int eq = rawRule.indexOf('=');
            if (eq <= 0 || eq >= rawRule.length() - 1) {
                continue;
            }
            String ruleGunId = rawRule.substring(0, eq).trim().toLowerCase(Locale.ROOT);
            if (!ruleGunId.equals(normalizedGunId)) {
                continue;
            }
            String typeToken = rawRule.substring(eq + 1).trim().toUpperCase(Locale.ROOT);
            try {
                return CrosshairType.valueOf(typeToken);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * Frame-rate-independent exponential smoothing factor: 1 - exp(-speed * dt).
     */
    public static float expSmoothingAlpha(float speed, float deltaSec) {
        if (deltaSec <= 0f || speed <= 0f) {
            return 0f;
        }
        float clampedDt = Math.min(deltaSec, 0.05f);
        return 1.0f - (float) Math.exp(-speed * clampedDt);
    }

    /**
     * Frame-rate-independent exponential decay towards zero.
     */
    public static float expDecayToZero(float value, float speed, float deltaSec) {
        if (Math.abs(value) < 1e-4f) {
            return 0f;
        }
        float alpha = expSmoothingAlpha(speed, deltaSec);
        float next = value + (0f - value) * alpha;
        return Math.abs(next) < 1e-3f ? 0f : next;
    }

    /**
     * Frame-rate-independent exponential approach from current to target.
     */
    public static float expApproach(float current, float target, float speed, float deltaSec) {
        float alpha = expSmoothingAlpha(speed, deltaSec);
        return current + (target - current) * alpha;
    }
}
