package com.txttext.taczlabs.hud.crosshair;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.modifier.custom.InaccuracyModifier;
import com.tacz.guns.resource.pojo.data.gun.InaccuracyType;
import com.txttext.taczlabs.compat.xbob.CrosshairTransformResolver;
import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import com.txttext.taczlabs.hud.crosshair.crosshairs.AbstractCrosshair;
import com.txttext.taczlabs.hud.crosshair.crosshairs.ArcCrosshair;
import com.txttext.taczlabs.hud.crosshair.crosshairs.Crosshair;
import com.txttext.taczlabs.hud.crosshair.crosshairs.PointCrosshair;
import com.txttext.taczlabs.hud.crosshair.crosshairs.RectCrosshair;
import com.txttext.taczlabs.hud.crosshair.crosshairs.RightAngleCrosshair;
import com.txttext.taczlabs.hud.crosshair.crosshairs.RulerCrosshair;
import com.txttext.taczlabs.hud.render.CrosshairBatch;
import com.txttext.taczlabs.util.CrosshairShootManager;
import com.txttext.taczlabs.util.DeltaTime;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.EnumMap;
import java.util.Map;

import static com.txttext.taczlabs.config.fileconfig.HudConfig.*;

/**
 * Dynamic crosshair spread solver and batched renderer.
 * Fixes upstream per-frame allocations, missing POINT support, double shoot-penalty,
 * FPS-dependent smoothing, and PoseStack matrix neglect.
 */
public class CrosshairRender {
    private static final float LIE_GUN_SPREAD = 0.5f;
    private static final float SNEAK_GUN_SPREAD = 0.7f;
    private static final float VISUAL_SCALE = 2.0f;

    private static final DeltaTime DELTA_TIME = new DeltaTime();
    private static final EnumMap<CrosshairType, AbstractCrosshair> CROSSHAIR_CACHE = new EnumMap<>(CrosshairType.class);

    private static float lastSpread = 0f;
    private static float currentVisualSpread = 5f;
    private static ResourceLocation lastHeldGunId = null;

    static {
        CROSSHAIR_CACHE.put(CrosshairType.CROSSHAIR, new Crosshair());
        CROSSHAIR_CACHE.put(CrosshairType.RECT, new RectCrosshair());
        CROSSHAIR_CACHE.put(CrosshairType.RIGHT_ANGLE, new RightAngleCrosshair());
        CROSSHAIR_CACHE.put(CrosshairType.ARC, new ArcCrosshair());
        CROSSHAIR_CACHE.put(CrosshairType.RULER, new RulerCrosshair());
        CROSSHAIR_CACHE.put(CrosshairType.POINT, new PointCrosshair());
    }

    public enum SpreadType {
        REAL,
        VIRTUAL,
        SPEED
    }

    public static void renderCrosshair(
            GuiGraphics graphics,
            CrosshairType type,
            float x,
            float y,
            ClientGunIndex gunIndex,
            LocalPlayer player,
            float alphaMultiplier
    ) {
        if (alphaMultiplier <= 0.005f) {
            return;
        }

        // Reset stale recoil/spread when switching firearms
        ItemStack mainHand = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(mainHand);
        ResourceLocation gunId = iGun != null ? iGun.getGunId(mainHand) : null;
        if (gunId != null && !gunId.equals(lastHeldGunId)) {
            lastHeldGunId = gunId;
            CrosshairShootManager.reset();
            lastSpread = getRadius(type);
        }

        AbstractCrosshair crosshair = CROSSHAIR_CACHE.getOrDefault(type, CROSSHAIR_CACHE.get(CrosshairType.CROSSHAIR));
        float spread = type == CrosshairType.POINT
                ? 0f
                : Math.max(getSpread(type, gunIndex, player), crosshair.getMinRadius());
        currentVisualSpread = spread;

        Matrix4f renderMatrix = CrosshairTransformResolver.resolve(
                graphics.pose().last().pose(),
                x,
                y,
                CompatConfig.bobbingFollowMode.get(),
                CompatConfig.bobbingFollowIntensity.get().floatValue()
        );

        try (CrosshairBatch batch = CrosshairBatch.begin(renderMatrix)) {
            crosshair.render(batch, x, y, spread, alphaMultiplier);
        }
    }

    public static void resetState() {
        lastSpread = 0f;
        currentVisualSpread = 5f;
        lastHeldGunId = null;
        DELTA_TIME.reset();
        CrosshairShootManager.reset();
    }

    public static float getCurrentVisualSpread() {
        return currentVisualSpread;
    }

    private static float getSpread(CrosshairType type, ClientGunIndex gunIndex, LocalPlayer player) {
        return switch (spreadTypes.get()) {
            case REAL -> getRealSpread(type, gunIndex, player);
            case VIRTUAL -> getVirtualSpread(type, player);
            case SPEED -> getSpeedSpread(type, player);
        };
    }

    public static float getRealSpread(CrosshairType type, ClientGunIndex gunIndex, LocalPlayer player) {
        IGunOperator operator = IGunOperator.fromLivingEntity(player);
        AttachmentCacheProperty cacheProperty = operator.getCacheProperty();

        float liveStand = 1.0f;
        float liveSneak = 1.0f;
        float liveLie = 1.0f;
        float liveAim = 0.1f;

        if (cacheProperty != null) {
            Map<InaccuracyType, Float> liveInaccuracyMap = cacheProperty.getCache(InaccuracyModifier.ID);
            if (liveInaccuracyMap != null) {
                liveStand = liveInaccuracyMap.getOrDefault(InaccuracyType.STAND, 1.0f);
                liveSneak = liveInaccuracyMap.getOrDefault(InaccuracyType.SNEAK, 1.0f);
                liveLie = liveInaccuracyMap.getOrDefault(InaccuracyType.LIE, 1.0f);
                liveAim = liveInaccuracyMap.getOrDefault(InaccuracyType.AIM, 0.1f);
            }
        }

        float currentStanceSpread;
        boolean moving = isMoving(player);

        if (!player.onGround()) {
            currentStanceSpread = liveStand * 1.8f;
        } else if (moving) {
            float moveInaccuracy = gunIndex.getGunData().getInaccuracy(InaccuracyType.MOVE);
            float staticStand = gunIndex.getGunData().getInaccuracy(InaccuracyType.STAND);
            float moveRatio = (staticStand > 0.001f && moveInaccuracy > 0.001f)
                    ? Mth.clamp(moveInaccuracy / staticStand, 1.0f, 2.5f)
                    : 1.3f;
            currentStanceSpread = liveStand * moveRatio;
        } else if (player.getPose() == Pose.SWIMMING || operator.getDataHolder().isCrawling) {
            currentStanceSpread = liveLie;
        } else if (player.isCrouching()) {
            currentStanceSpread = liveSneak;
        } else {
            currentStanceSpread = liveStand;
        }

        float stateRatio = currentStanceSpread / Math.max(0.001f, liveStand);
        float visualStanceRatio = Math.max(0.1f, 1.0f + (stateRatio - 1.0f) * VISUAL_SCALE);

        float aimProgress = operator.getSynAimingProgress();
        float finalBaseRatio = Mth.lerp(aimProgress, visualStanceRatio, liveAim);

        float defaultRadius = getRadius(type);
        float baseSpread = defaultRadius * finalBaseRatio;

        // Shoot penalty is added once inside lerpAndUpdateSpread (fixes upstream double-counting bug)
        return lerpAndUpdateSpread(baseSpread, defaultRadius);
    }

    private static float getVirtualSpread(CrosshairType type, LocalPlayer player) {
        InaccuracyType playerStatus = InaccuracyType.getInaccuracyType(player);
        float status = switch (playerStatus) {
            case SNEAK -> SNEAK_GUN_SPREAD;
            case LIE -> LIE_GUN_SPREAD;
            default -> 1f;
        };
        float speedFactor = isMoving(player) ? 2f : 1f;
        float radius = getRadius(type);
        float baseSpread = radius * status * speedFactor;
        return lerpAndUpdateSpread(baseSpread, radius);
    }

    private static float getSpeedSpread(CrosshairType type, LocalPlayer player) {
        InaccuracyType playerStatus = InaccuracyType.getInaccuracyType(player);
        float status = switch (playerStatus) {
            case SNEAK -> SNEAK_GUN_SPREAD;
            case LIE -> LIE_GUN_SPREAD;
            default -> 1f;
        };
        float speed = (float) player.getDeltaMovement().horizontalDistance();
        float speedFactor = Mth.clamp(speed, 0f, 1f) * 80f;
        float radius = getRadius(type);
        float baseSpread = radius * status + speedFactor;
        return lerpAndUpdateSpread(baseSpread, radius);
    }

    private static boolean isMoving(LocalPlayer player) {
        return player.getDeltaMovement().horizontalDistanceSqr() > 0.005;
    }

    private static float lerpAndUpdateSpread(float baseSpread, float radius) {
        float dt = DELTA_TIME.updateTimeAndGetDeltaSec();
        float smoothing = animSpeed.get();
        int maxAllowed = maxSpread.get();

        float fireSpread = CrosshairShootManager.currentShootPenalty;
        float clampedBase = maxAllowed <= 0 ? radius : Math.min(baseSpread, radius + maxAllowed);
        float targetSpread = clampedBase + fireSpread;

        // Frame-rate-independent decay & smoothing
        CrosshairShootManager.currentShootPenalty = CrosshairRuleResolver.expDecayToZero(fireSpread, smoothing, dt);
        float spread = CrosshairRuleResolver.expApproach(lastSpread, targetSpread, smoothing, dt);
        lastSpread = spread;
        return spread;
    }

    private static float getRadius(CrosshairType type) {
        return switch (type) {
            case CROSSHAIR -> (float) crosshairRadius.get();
            case RECT -> (float) rectCrosshairRadius.get();
            case RIGHT_ANGLE -> (float) rightAngleCrosshairRadius.get();
            case ARC -> (float) arcCrosshairRadius.get();
            case RULER -> 2.0f;
            default -> (float) crosshairRadius.get();
        };
    }
}
