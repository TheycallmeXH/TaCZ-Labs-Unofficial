package com.txttext.taczlabs.mixin.crosshair;

import com.tacz.guns.client.event.FirstPersonRenderGunEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = FirstPersonRenderGunEvent.class, remap = false)
public interface FirstPersonRenderGunEventAccessor {
    @Accessor("currentViewIndex")
    static int taczlabs$getCurrentViewIndex() {
        return -1;
    }
}
