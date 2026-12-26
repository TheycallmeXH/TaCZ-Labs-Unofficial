package com.txttext.taczlabs.util;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.modifier.custom.RecoilModifier;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.resource.pojo.data.gun.GunRecoilKeyFrame;
import com.txttext.taczlabs.TaCZLabs;
import com.txttext.taczlabs.config.fileconfig.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TaCZLabs.MODID, value = Dist.CLIENT)
public class CrosshairShootManager {
    public static float currentShootPenalty = 0f;

    public static void reset() {
        currentShootPenalty = 0f;
    }

    @SubscribeEvent
    public static void onGunShoot(GunShootEvent event) {
        if (!event.getLogicalSide().isClient()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || event.getShooter() != mc.player) {
            return;
        }
        if (!HudConfig.shootingSpread.get()) {
            currentShootPenalty = 0f;
            return;
        }

        ItemStack gunItem = event.getGunItemStack();
        IGun iGun = IGun.getIGunOrNull(gunItem);
        if (iGun == null) {
            return;
        }

        ResourceLocation gunId = iGun.getGunId(gunItem);
        TimelessAPI.getClientGunIndex(gunId).ifPresent(index -> {
            GunData gunData = index.getGunData();
            float baseKick = 5.0f;

            try {
                if (gunData.getRecoil() != null) {
                    GunRecoilKeyFrame[] pitchFrames = gunData.getRecoil().getPitch();
                    if (pitchFrames != null && pitchFrames.length > 0) {
                        float[] frameValue = pitchFrames[0].getValue();
                        if (frameValue != null && frameValue.length > 0) {
                            baseKick = Math.abs(frameValue[0]) * 15.0f;
                        }
                    }
                }
            } catch (Exception e) {
                if (gunData.getBulletData() != null) {
                    baseKick = gunData.getBulletData().getDamageAmount() * 1.5f;
                }
            }

            if (baseKick < 3.0f) {
                baseKick = 3.0f;
            }

            float recoilModifier = 1.0f;
            IGunOperator operator = IGunOperator.fromLivingEntity(event.getShooter());
            AttachmentCacheProperty cache = operator.getCacheProperty();
            if (cache != null) {
                try {
                    Object modifierData = cache.getCache(RecoilModifier.ID);
                    if (modifierData instanceof Float f) {
                        recoilModifier = f;
                    } else if (modifierData instanceof Double d) {
                        recoilModifier = d.floatValue();
                    }
                } catch (Exception ignored) {
                }
            }

            float finalJumpAmount = baseKick * Math.max(0.1f, recoilModifier);
            currentShootPenalty += finalJumpAmount;

            float maxPenalty = Math.max(Math.max(15.0f, HudConfig.maxSpread.get()), finalJumpAmount * 4.0f);
            if (currentShootPenalty > maxPenalty) {
                currentShootPenalty = maxPenalty;
            }
        });
    }
}
