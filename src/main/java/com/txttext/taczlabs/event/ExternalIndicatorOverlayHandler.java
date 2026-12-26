package com.txttext.taczlabs.event;

import com.tacz.guns.api.item.IGun;
import com.txttext.taczlabs.TaCZLabs;
import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import com.txttext.taczlabs.config.fileconfig.IndicatorConfig;
import com.txttext.taczlabs.hud.indicator.HitKillIndicatorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Renders gd656killicon-linked R6S kill indicators when the player is NOT holding a TaCZ firearm
 * (e.g., grenade, explosive, melee, or vehicle kills).
 * Runs at {@link EventPriority#HIGHEST} in {@link RenderGuiOverlayEvent.Post} on CROSSHAIR so that
 * CrosshairBobbingMod's PoseStack transform (which pops at NORMAL priority) is still active!
 */
@Mod.EventBusSubscriber(modid = TaCZLabs.MODID, value = Dist.CLIENT)
public final class ExternalIndicatorOverlayHandler {
    private ExternalIndicatorOverlayHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderCrosshairPost(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type()) {
            return;
        }
        if (!IndicatorConfig.enableCustomIndicator.get() || !CompatConfig.gd656CrossEventKillIndicator.get()) {
            return;
        }
        if (CompatConfig.gd656CrossEventOnlyWhenHoldingGun.get()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return;
        }
        // When holding a TaCZ gun, RenderCrosshairEventMixin handles rendering inside renderHitMarker
        if (IGun.mainHandHoldGun(player)) {
            return;
        }
        HitKillIndicatorRenderer.renderExternalPass(
                event.getGuiGraphics().pose().last().pose(),
                event.getWindow()
        );
    }
}
