package com.txttext.taczlabs.mixin.compat.gd656;

import com.txttext.taczlabs.compat.gd656.Gd656Compat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optional compatibility mixin gated by {@link com.txttext.taczlabs.mixin.TaCZLabsMixinPlugin}.
 * Only loaded when gd656killicon is present; uses require = 0 so future gd656killicon updates never crash.
 */
@Pseudo
@Mixin(targets = "org.mods.gd656killicon.client.render.HudElementManager", remap = false)
public abstract class Gd656HudElementManagerMixin {
    @Inject(
            method = "trigger(Ljava/lang/String;Ljava/lang/String;Lorg/mods/gd656killicon/client/render/IHudRenderer$TriggerContext;)V",
            at = @At("HEAD"),
            remap = false,
            require = 0
    )
    private static void taczlabs$onGd656Trigger(String category, String name, @Coerce Object context, CallbackInfo ci) {
        Gd656Compat.onHudElementTriggered(category, name, context);
    }
}
