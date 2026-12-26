package com.txttext.taczlabs.mixin.crosshair;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.animation.statemachine.AnimationStateContext;
import com.tacz.guns.api.client.animation.statemachine.LuaAnimationStateMachine;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.event.RenderCrosshairEvent;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.compat.shouldersurfing.ShoulderSurfingCompat;
import com.txttext.taczlabs.compat.tacztweaks.TaCZTweaksCompat;
import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import com.txttext.taczlabs.config.fileconfig.HudConfig;
import com.txttext.taczlabs.config.fileconfig.IndicatorConfig;
import com.txttext.taczlabs.hud.crosshair.CrosshairRender;
import com.txttext.taczlabs.hud.crosshair.CrosshairRuleResolver;
import com.txttext.taczlabs.hud.crosshair.CrosshairType;
import com.txttext.taczlabs.hud.indicator.HitKillIndicatorRenderer;
import com.txttext.taczlabs.hud.indicator.IndicatorStateManager;
import com.txttext.taczlabs.util.TLUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

import static com.txttext.taczlabs.config.fileconfig.HudConfig.*;

/**
 * Priority 1100 ensures this mixin runs AFTER TaCZ Tweaks (default priority 1000),
 * so TaCZ Tweaks' {@code hideHitMarkers} HEAD cancellation always takes precedence.
 */
@Mixin(value = RenderCrosshairEvent.class, priority = 1100)
public class RenderCrosshairEventMixin {

    @Inject(
            method = "renderCrosshair",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/Window;getGuiScaledWidth()I"
            ),
            cancellable = true
    )
    private static void taczlabs$renderCrosshair(GuiGraphics graphics, Window window, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (HudConfig.hideWhenScreenOpen.get() && mc.screen != null) {
            ci.cancel();
            return;
        }
        if (HudConfig.indicatorOnlyMode.get()) {
            ci.cancel();
            return;
        }
        if (!HudConfig.ENABLE_TL_CROSSHAIR.get()) {
            return;
        }

        LocalPlayer player = mc.player;
        if (player == null) {
            ci.cancel();
            return;
        }

        ItemStack gunStack = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gunStack);
        ClientGunIndex gunIndex = TLUtil.getClientGunIndex(gunStack);
        if (iGun == null || gunIndex == null) {
            ci.cancel();
            return;
        }

        // Resolve per-gun custom override first, then fallback to weapon type
        ResourceLocation gunId = iGun.getGunId(gunStack);
        CrosshairType currentType = CrosshairRuleResolver.resolveCustomOverride(
                gunId != null ? gunId.toString() : null,
                HudConfig.customCrosshairs.get()
        );
        if (currentType == null) {
            String type = gunIndex.getType();
            currentType = switch (type) {
                case "pistol" -> pistolCrosshair.get();
                case "smg" -> smgCrosshair.get();
                case "rifle" -> rifleCrosshair.get();
                case "mg" -> mgCrosshair.get();
                case "shotgun" -> shotgunCrosshair.get();
                case "sniper" -> sniperCrosshair.get();
                case "rpg" -> rpgCrosshair.get();
                default -> rifleCrosshair.get();
            };
        }
        if (currentType == CrosshairType.TACZ) {
            return;
        }

        // Evaluate reload / animation hide policy (handles CrosshairBobbingMod's reload/animation redirects cleanly)
        IGunOperator gunOperator = IGunOperator.fromLivingEntity(player);
        Optional<GunDisplayInstance> displayOpt = TimelessAPI.getGunDisplay(gunStack);
        boolean isReloading = gunOperator.getSynReloadState().getStateType().isReloading();
        boolean animHidesCrosshair = displayOpt.map(display -> {
            LuaAnimationStateMachine<?> sm = display.getAnimationStateMachine();
            if (sm == null) return false;
            AnimationStateContext ctx = sm.getContext();
            return ctx != null && ctx.shouldHideCrossHair();
        }).orElse(false);

        float alphaMultiplier = 1.0f;
        if (isReloading || animHidesCrosshair) {
            CompatConfig.ReloadCrosshairBehavior reloadPolicy = CompatConfig.reloadCrosshairBehavior.get();
            if (reloadPolicy == CompatConfig.ReloadCrosshairBehavior.HIDE) {
                ci.cancel();
                return;
            } else if (reloadPolicy == CompatConfig.ReloadCrosshairBehavior.DIM) {
                alphaMultiplier *= 0.25f;
            }
        }

        // Evaluate ADS visibility & optional smooth ADS fade (preserving GunDisplay & ShoulderSurfing overrides)
        boolean forceShowWhileAiming = displayOpt.map(GunDisplayInstance::isShowCrosshair).orElse(false)
                || ShoulderSurfingCompat.showCrosshair();
        if (!forceShowWhileAiming) {
            float aimProgress = IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(mc.getFrameTime());
            if (HudConfig.smoothAdsFade.get()) {
                float adsAlpha = 1.0f - Mth.clamp(aimProgress / 0.88f, 0.0f, 1.0f);
                if (adsAlpha <= 0.01f) {
                    ci.cancel();
                    return;
                }
                alphaMultiplier *= adsAlpha;
            } else if (aimProgress > 0.9f || gunOperator.getSynIsAiming()) {
                ci.cancel();
                return;
            }
        }

        float x = window.getGuiScaledWidth() * 0.5f;
        float y = window.getGuiScaledHeight() * 0.5f;
        CrosshairRender.renderCrosshair(graphics, currentType, x, y, gunIndex, player, alphaMultiplier);
        ci.cancel();
    }

    @Inject(method = "renderHitMarker", at = @At("HEAD"), cancellable = true, remap = false)
    private static void taczlabs$renderCustomHitAndKillIndicator(GuiGraphics graphics, Window window, CallbackInfo ci) {
        if (TaCZTweaksCompat.shouldHideHitMarkers()) {
            ci.cancel();
            return;
        }
        if (!IndicatorConfig.enableCustomIndicator.get()) {
            return;
        }
        HitKillIndicatorRenderer.renderInTaCZPass(graphics, window);
        ci.cancel();
    }

    @Inject(method = "renderHitMarker", at = @At("TAIL"), remap = false)
    private static void taczlabs$resetShaderColor(GuiGraphics graphics, Window window, CallbackInfo ci) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Inject(method = "markHitTimestamp", at = @At("TAIL"), remap = false)
    private static void taczlabs$onMarkHitTimestamp(CallbackInfo ci) {
        IndicatorStateManager.getInstance().recordFallbackHit(System.currentTimeMillis());
    }

    @Inject(method = "markKillTimestamp", at = @At("TAIL"), remap = false)
    private static void taczlabs$onMarkKillTimestamp(CallbackInfo ci) {
        IndicatorStateManager.getInstance().recordFallbackKill(System.currentTimeMillis());
    }

    @Inject(method = "markHeadShotTimestamp", at = @At("TAIL"), remap = false)
    private static void taczlabs$onMarkHeadShotTimestamp(CallbackInfo ci) {
        IndicatorStateManager.getInstance().recordFallbackHeadshot(System.currentTimeMillis());
    }
}
