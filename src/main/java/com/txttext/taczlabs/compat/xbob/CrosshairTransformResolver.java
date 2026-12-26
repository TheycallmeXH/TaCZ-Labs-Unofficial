package com.txttext.taczlabs.compat.xbob;

import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Resolves and optionally decomposes external crosshair {@link Matrix4f} transforms
 * (such as those applied by CrosshairBobbingMod on {@code GuiGraphics.pose()}).
 * Pure JOML math with zero Minecraft runtime dependencies so it can be unit-tested directly.
 */
public final class CrosshairTransformResolver {
    private static volatile Boolean xbobLoaded;
    private static final Matrix4f LAST_EXTERNAL_CROSSHAIR_MATRIX = new Matrix4f();
    private static volatile boolean hasExternalSnapshot = false;

    private CrosshairTransformResolver() {
    }

    /**
     * Checks whether CrosshairBobbingMod classes are present at runtime.
     */
    public static boolean isCrosshairBobbingLoaded() {
        Boolean cached = xbobLoaded;
        if (cached != null) {
            return cached;
        }
        boolean found;
        try {
            Class.forName("krash220.xbob.game.api.bus.GuiBus", false, CrosshairTransformResolver.class.getClassLoader());
            found = true;
        } catch (Throwable ignored) {
            found = false;
        }
        xbobLoaded = found;
        return found;
    }

    /**
     * Captures the active PoseStack matrix during vanilla crosshair Pre pass for non-gun
     * external indicators (e.g., gd656killicon non-gun kill triggers).
     */
    public static void captureExternalCrosshairMatrix(Matrix4f pose) {
        if (pose != null) {
            LAST_EXTERNAL_CROSSHAIR_MATRIX.set(pose);
            hasExternalSnapshot = true;
        }
    }

    public static Matrix4f getLastExternalCrosshairMatrix() {
        return hasExternalSnapshot ? new Matrix4f(LAST_EXTERNAL_CROSSHAIR_MATRIX) : new Matrix4f();
    }

    public static void clearExternalSnapshot() {
        LAST_EXTERNAL_CROSSHAIR_MATRIX.identity();
        hasExternalSnapshot = false;
    }

    /**
     * Resolves the effective render {@link Matrix4f} for the crosshair or hit/kill indicator
     * from the incoming {@code GuiGraphics.pose().last().pose()}.
     *
     * @param incoming  the incoming PoseStack top matrix
     * @param centerX   screen GUI center X
     * @param centerY   screen GUI center Y
     * @param mode      desired follow strategy
     * @param intensity follow strength multiplier (0.0 ~ 2.0)
     * @return a new {@link Matrix4f} ready for {@code CrosshairBatch.begin(...)}
     */
    public static Matrix4f resolve(
            Matrix4f incoming,
            float centerX,
            float centerY,
            CompatConfig.BobbingFollowMode mode,
            float intensity
    ) {
        if (incoming == null || mode == null || mode == CompatConfig.BobbingFollowMode.NONE || intensity <= 1e-4f) {
            return new Matrix4f();
        }

        // Transform the screen center point through incoming to extract exact screen-space displacement
        Vector4f transformedCenter = new Vector4f(centerX, centerY, 0.0f, 1.0f).mul(incoming);
        float w = Math.abs(transformedCenter.w) > 1e-6f ? transformedCenter.w : 1.0f;
        float dx = (transformedCenter.x / w) - centerX;
        float dy = (transformedCenter.y / w) - centerY;

        if (!Float.isFinite(dx) || !Float.isFinite(dy)) {
            return new Matrix4f();
        }

        if (mode == CompatConfig.BobbingFollowMode.TRANSLATE_ONLY) {
            return new Matrix4f().translation(dx * intensity, dy * intensity, 0.0f);
        }

        // FULL mode
        if (Math.abs(intensity - 1.0f) < 1e-4f) {
            return new Matrix4f(incoming);
        }

        // Decompose 2D affine rotation & scale around screen center so arbitrary intensity blends cleanly
        float m00 = incoming.m00();
        float m01 = incoming.m01();
        float m10 = incoming.m10();
        float m11 = incoming.m11();

        float scaleX = (float) Math.hypot(m00, m01);
        float scaleY = (float) Math.hypot(m10, m11);
        if (!Float.isFinite(scaleX) || scaleX < 1e-4f) scaleX = 1.0f;
        if (!Float.isFinite(scaleY) || scaleY < 1e-4f) scaleY = 1.0f;

        float angleRad = (float) Math.atan2(m01, m00);
        if (!Float.isFinite(angleRad)) angleRad = 0.0f;

        float effDx = dx * intensity;
        float effDy = dy * intensity;
        float effAngle = angleRad * intensity;
        float effScaleX = Math.max(0.05f, 1.0f + (scaleX - 1.0f) * intensity);
        float effScaleY = Math.max(0.05f, 1.0f + (scaleY - 1.0f) * intensity);

        return new Matrix4f()
                .translate(centerX + effDx, centerY + effDy, 0.0f)
                .rotateZ(effAngle)
                .scale(effScaleX, effScaleY, 1.0f)
                .translate(-centerX, -centerY, 0.0f);
    }

    /**
     * Extracts just the screen-space bobbing displacement (dx, dy) of the screen center.
     */
    public static float[] extractCenterOffset(Matrix4f incoming, float centerX, float centerY) {
        if (incoming == null) {
            return new float[]{0f, 0f};
        }
        Vector4f transformed = new Vector4f(centerX, centerY, 0.0f, 1.0f).mul(incoming);
        float w = Math.abs(transformed.w) > 1e-6f ? transformed.w : 1.0f;
        float dx = (transformed.x / w) - centerX;
        float dy = (transformed.y / w) - centerY;
        if (!Float.isFinite(dx) || !Float.isFinite(dy)) {
            return new float[]{0f, 0f};
        }
        return new float[]{dx, dy};
    }
}
