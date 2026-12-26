package com.txttext.taczlabs.hud.indicator;

import com.mojang.blaze3d.platform.Window;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.txttext.taczlabs.compat.tacztweaks.TaCZTweaksCompat;
import com.txttext.taczlabs.compat.xbob.CrosshairTransformResolver;
import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import com.txttext.taczlabs.config.fileconfig.HudConfig;
import com.txttext.taczlabs.config.fileconfig.IndicatorConfig;
import com.txttext.taczlabs.hud.crosshair.CrosshairRender;
import com.txttext.taczlabs.hud.render.CrosshairBatch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import org.joml.Matrix4f;

/**
 * Renders the enhanced Hit Indicator and Rainbow Six Siege style Kill Indicator.
 * Supports feathered sharp-tipped R6S blades, configurable inward convergence speed,
 * unified hot-core headshot emphasis, CrosshairBobbingMod sync in hipfire,
 * and true 3D optic / iron-sight tracking during ADS.
 */
public final class HitKillIndicatorRenderer {
    private static final float DIAG = (float) (Math.sqrt(2.0) * 0.5);
    private static final float[][] DIAG_DIRS = {
            {-DIAG, -DIAG},
            {DIAG, -DIAG},
            {-DIAG, DIAG},
            {DIAG, DIAG}
    };
    private static final int HEADSHOT_HOT_CORE_COLOR = 0xFFFFD6D6;

    private HitKillIndicatorRenderer() {
    }

    public static void renderInTaCZPass(GuiGraphics graphics, Window window) {
        if (shouldBlockRendering()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float aimProgress = resolveAimProgress(mc.player, mc.getFrameTime());
        renderInternal(graphics.pose().last().pose(), window, aimProgress, false);
    }

    public static void renderExternalPass(Matrix4f capturedPose, Window window) {
        if (shouldBlockRendering()) {
            return;
        }
        renderInternal(capturedPose, window, 0.0f, true);
    }

    private static boolean shouldBlockRendering() {
        if (!IndicatorConfig.enableCustomIndicator.get()) {
            return true;
        }
        if (TaCZTweaksCompat.shouldHideHitMarkers()) {
            return true;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) {
            return true;
        }
        return HudConfig.hideWhenScreenOpen.get() && mc.screen != null;
    }

    private static float resolveAimProgress(LocalPlayer player, float partialTick) {
        if (player == null) {
            return 0.0f;
        }
        try {
            return IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(partialTick);
        } catch (Throwable ignored) {
            return 0.0f;
        }
    }

    private static void renderInternal(Matrix4f incomingPose, Window window, float aimProgress, boolean externalOnly) {
        long nowMs = System.currentTimeMillis();
        IndicatorStateManager state = IndicatorStateManager.getInstance();

        long hitDuration = IndicatorConfig.hitDurationMs.get();
        long killDuration = IndicatorConfig.killDurationMs.get();

        boolean killActive = state.isKillActive(nowMs, killDuration);
        if (externalOnly && (!killActive || !state.isLastKillExternal())) {
            return;
        }

        boolean hitActive = !externalOnly
                && state.isHitActive(nowMs, hitDuration)
                && !state.shouldSuppressHit(nowMs, killDuration, IndicatorConfig.killOverridesHit.get());

        if (!hitActive && !killActive) {
            return;
        }

        float guiWidth = window.getGuiScaledWidth();
        float guiHeight = window.getGuiScaledHeight();
        float cx = guiWidth * 0.5f;
        float cy = guiHeight * 0.5f;

        boolean useAdsTracking = !externalOnly
                && IndicatorConfig.adsTrackTrueSight.get()
                && AdsSightTracker.hasFreshProjection(nowMs);
        float adsWeight = useAdsTracking ? AdsSightTracker.computeAdsBlendWeight(aimProgress) : 0.0f;

        CompatConfig.BobbingFollowMode followMode = CompatConfig.indicatorFollowBobbing.get()
                ? CompatConfig.bobbingFollowMode.get()
                : CompatConfig.BobbingFollowMode.NONE;
        float xbobIntensity = CompatConfig.indicatorBobbingIntensity.get().floatValue() * (1.0f - adsWeight);

        Matrix4f renderMatrix = CrosshairTransformResolver.resolve(incomingPose, cx, cy, followMode, xbobIntensity);

        if (adsWeight > 1e-4f) {
            float[] adsOffset = AdsSightTracker.getAdsGuiOffset(
                    guiWidth,
                    guiHeight,
                    IndicatorConfig.adsSightFollowStrength.get().floatValue(),
                    nowMs
            );
            renderMatrix.translate(adsOffset[0] * adsWeight, adsOffset[1] * adsWeight, 0.0f);
        }

        try (CrosshairBatch batch = CrosshairBatch.begin(renderMatrix)) {
            if (hitActive) {
                renderHit(batch, cx, cy, nowMs - state.getLastHitTimeMs(), hitDuration,
                        state.isLastHitHeadshot(), state.getHitStreak(), aimProgress);
            }
            if (killActive) {
                renderKill(batch, cx, cy, nowMs - state.getLastKillTimeMs(), killDuration,
                        state.isLastKillHeadshot(), aimProgress);
            }
        }
    }

    private static void renderHit(
            CrosshairBatch batch,
            float cx,
            float cy,
            long elapsedMs,
            long durationMs,
            boolean headshot,
            int hitStreak,
            float aimProgress
    ) {
        boolean adaptCrosshair = IndicatorConfig.hitAdaptToCrosshair.get()
                && !HudConfig.indicatorOnlyMode.get()
                && HudConfig.ENABLE_TL_CROSSHAIR.get();
        IndicatorAnimation.HitFrame frame = IndicatorAnimation.evaluateHit(
                elapsedMs,
                durationMs,
                headshot,
                hitStreak,
                IndicatorConfig.hitBaseGap.get().floatValue(),
                IndicatorConfig.hitArmLength.get().floatValue(),
                IndicatorConfig.hitThickness.get().floatValue(),
                IndicatorConfig.hitPunchAmount.get().floatValue(),
                adaptCrosshair,
                CrosshairRender.getCurrentVisualSpread(),
                IndicatorConfig.hitCrosshairAdaptRatio.get().floatValue(),
                aimProgress,
                IndicatorConfig.hitAdsScale.get().floatValue()
        );
        if (!frame.active() || frame.alpha() <= 0.004f) {
            return;
        }

        int mainColor = headshot ? IndicatorConfig.headshotHitColor.get() : IndicatorConfig.hitColor.get();
        boolean outline = IndicatorConfig.hitOutlineEnabled.get();
        int outlineAlpha = IndicatorConfig.hitOutlineAlpha.get() & 0xFF;

        if (outline && outlineAlpha > 0) {
            int outlineColor = outlineAlpha << 24;
            drawFeatheredCross(
                    batch, cx, cy,
                    Math.max(0.0f, frame.innerGap() - 0.50f),
                    frame.armLength() + 1.0f,
                    frame.thickness() + 1.05f,
                    0.65f,
                    false,
                    outlineColor,
                    frame.alpha()
            );
        }

        drawFeatheredCross(
                batch, cx, cy,
                frame.innerGap(),
                frame.armLength(),
                frame.thickness(),
                0.45f,
                false,
                mainColor,
                frame.alpha()
        );
    }

    private static void renderKill(
            CrosshairBatch batch,
            float cx,
            float cy,
            long elapsedMs,
            long durationMs,
            boolean headshot,
            float aimProgress
    ) {
        IndicatorConfig.KillIndicatorStyle style = IndicatorConfig.killStyle.get();
        IndicatorAnimation.KillFrame frame = IndicatorAnimation.evaluateKill(
                elapsedMs,
                durationMs,
                IndicatorConfig.killConvergeDurationMs.get(),
                headshot,
                style,
                IndicatorConfig.killAnimDirection.get(),
                IndicatorConfig.killConvergeDistance.get().floatValue(),
                IndicatorConfig.killInnerGap.get().floatValue(),
                IndicatorConfig.killArmLength.get().floatValue(),
                IndicatorConfig.killThickness.get().floatValue(),
                aimProgress,
                IndicatorConfig.killAdsScale.get().floatValue(),
                IndicatorConfig.killImpactEcho.get()
        );
        if (!frame.active() || frame.alpha() <= 0.004f) {
            return;
        }

        boolean useHeadshotColor = headshot && style == IndicatorConfig.KillIndicatorStyle.R6S_ENHANCED_HEADSHOT;
        int mainColor = useHeadshotColor ? IndicatorConfig.headshotKillColor.get() : IndicatorConfig.killColor.get();
        boolean outline = IndicatorConfig.killOutlineEnabled.get();
        int outlineAlpha = IndicatorConfig.killOutlineAlpha.get() & 0xFF;
        float softness = IndicatorConfig.killEdgeSoftness.get().floatValue();
        boolean sharpTips = IndicatorConfig.killSharpTips.get();

        // 1. Optional R6S convergence / impact soft crimson trail behind main cross
        if (frame.echoAlpha() > 0.01f) {
            drawFeatheredCross(
                    batch, cx, cy,
                    frame.echoInnerGap(),
                    frame.echoArmLength(),
                    frame.echoThickness(),
                    Math.max(softness * 1.35f, 0.9f),
                    sharpTips,
                    mainColor,
                    frame.echoAlpha()
            );
        }

        // 2. Soft dark backdrop shadow behind the crimson X for high legibility
        if (outline && outlineAlpha > 0) {
            int outlineColor = outlineAlpha << 24;
            float outlineFeather = Math.max(softness * 1.15f, 0.85f);
            drawFeatheredCross(
                    batch, cx, cy,
                    Math.max(0.0f, frame.innerGap() - 0.55f),
                    frame.armLength() + 1.25f,
                    frame.thickness() + 1.10f,
                    outlineFeather,
                    sharpTips,
                    outlineColor,
                    frame.alpha()
            );
        }

        // 3. Extra soft scarlet outer bloom on headshot kills (keeps clean unified X shape, no corner arrows)
        if (frame.headshotHotCore() && frame.hotCoreAlpha() > 0.01f) {
            drawFeatheredCross(
                    batch, cx, cy,
                    Math.max(0.0f, frame.innerGap() - 0.25f),
                    frame.armLength() * 1.05f,
                    frame.thickness() * 1.32f,
                    Math.max(softness * 1.65f, 1.35f),
                    sharpTips,
                    mainColor,
                    frame.alpha() * 0.42f
            );
        }

        // 4. Main R6S soft-feathered, sharp-tipped crimson red X
        drawFeatheredCross(
                batch, cx, cy,
                frame.innerGap(),
                frame.armLength(),
                frame.thickness(),
                softness,
                sharpTips,
                mainColor,
                frame.alpha()
        );

        // 5. Sleek luminous inner hot-core spine along the same 4 blades on headshot kills
        if (frame.headshotHotCore() && frame.hotCoreAlpha() > 0.01f) {
            drawFeatheredCross(
                    batch, cx, cy,
                    frame.innerGap() + 0.35f,
                    frame.armLength() * 0.78f,
                    Math.max(0.55f, frame.thickness() * 0.38f),
                    Math.max(0.35f, softness * 0.45f),
                    sharpTips,
                    HEADSHOT_HOT_CORE_COLOR,
                    frame.hotCoreAlpha() * 0.78f
            );
        }
    }

    private static void drawFeatheredCross(
            CrosshairBatch batch,
            float cx,
            float cy,
            float innerGap,
            float armLength,
            float thickness,
            float edgeSoftness,
            boolean sharpOuterTips,
            int argb,
            float alphaMultiplier
    ) {
        if (armLength <= 0.05f || alphaMultiplier <= 0.002f) {
            return;
        }
        for (float[] dir : DIAG_DIRS) {
            batch.featheredBlade(
                    cx, cy,
                    dir[0], dir[1],
                    innerGap,
                    armLength,
                    thickness,
                    edgeSoftness,
                    sharpOuterTips,
                    argb,
                    alphaMultiplier
            );
        }
    }
}
