package com.txttext.taczlabs.mixin.crosshair;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import com.txttext.taczlabs.hud.indicator.AdsSightTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Captures the live 3D optic / iron-sight screen projection at the exact moment TaCZ has
 * finished applying all first-person ADS, sway, recoil, and addon (e.g. TaCZ Additions FreeAim
 * & visual recoil) transforms to the gun's PoseStack.
 */
@Mixin(value = GunItemRendererWrapper.class, remap = false)
public abstract class GunItemRendererWrapperMixin {
    @Inject(method = "cacheMuzzlePosition", at = @At("HEAD"), remap = false, require = 0)
    private static void taczlabs$captureAdsSightProjection(
            PoseStack poseStack,
            BedrockGunModel gunModel,
            CallbackInfo ci
    ) {
        AdsSightTracker.captureFromGunRender(poseStack, gunModel);
    }
}
