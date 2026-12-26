package com.txttext.taczlabs.mixin.crosshair;

import com.tacz.guns.client.gui.overlay.KillAmountOverlay;
import com.txttext.taczlabs.compat.gd656.Gd656Compat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optionally hides TaCZ's vanilla KillAmountOverlay (e.g. automatically when gd656killicon is installed)
 * to prevent duplicate kill counters above the hotbar.
 */
@Mixin(value = KillAmountOverlay.class, remap = false)
public abstract class KillAmountOverlayMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void taczlabs$conditionalHideKillAmount(
            ForgeGui gui,
            GuiGraphics guiGraphics,
            float partialTick,
            int width,
            int height,
            CallbackInfo ci
    ) {
        if (Gd656Compat.shouldHideTaCZKillAmountOverlay()) {
            ci.cancel();
        }
    }
}
