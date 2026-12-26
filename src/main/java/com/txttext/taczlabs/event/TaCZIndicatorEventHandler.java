package com.txttext.taczlabs.event;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.EntityKillByGunEvent;
import com.txttext.taczlabs.TaCZLabs;
import com.txttext.taczlabs.compat.xbob.CrosshairTransformResolver;
import com.txttext.taczlabs.hud.crosshair.CrosshairRender;
import com.txttext.taczlabs.hud.indicator.AdsSightTracker;
import com.txttext.taczlabs.hud.indicator.IndicatorStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/**
 * Listens to TaCZ client hit/kill events and session lifecycle to drive the indicator state cleanly.
 */
@Mod.EventBusSubscriber(modid = TaCZLabs.MODID, value = Dist.CLIENT)
public final class TaCZIndicatorEventHandler {
    private TaCZIndicatorEventHandler() {
    }

    @SubscribeEvent
    public static void onEntityHurtByGun(EntityHurtByGunEvent.Post event) {
        if (event.getLogicalSide() != LogicalSide.CLIENT) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.equals(event.getAttacker())) {
            return;
        }
        Entity hurt = event.getHurtEntity();
        if (hurt == null) {
            return;
        }
        IndicatorStateManager.getInstance().recordTaCZHit(
                hurt.getId(),
                event.isHeadShot(),
                System.currentTimeMillis()
        );
    }

    @SubscribeEvent
    public static void onEntityKillByGun(EntityKillByGunEvent event) {
        if (event.getLogicalSide() != LogicalSide.CLIENT) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.equals(event.getAttacker())) {
            return;
        }
        Entity killed = event.getKilledEntity();
        int entityId = killed != null ? killed.getId() : -1;
        IndicatorStateManager.getInstance().recordTaCZKill(
                entityId,
                event.isHeadShot(),
                System.currentTimeMillis()
        );
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        IndicatorStateManager.getInstance().reset();
        AdsSightTracker.reset();
        CrosshairRender.resetState();
        CrosshairTransformResolver.clearExternalSnapshot();
    }
}
