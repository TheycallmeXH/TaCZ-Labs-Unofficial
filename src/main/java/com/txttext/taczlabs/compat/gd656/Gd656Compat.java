package com.txttext.taczlabs.compat.gd656;

import com.txttext.taczlabs.compat.tacztweaks.TaCZTweaksCompat;
import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import com.txttext.taczlabs.config.fileconfig.IndicatorConfig;
import com.txttext.taczlabs.hud.indicator.IndicatorStateManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/**
 * Optional soft-compatibility bridge for MinecraftGD656/gd656killicon.
 * Provides:
 * 1) Automatic hiding of TaCZ's redundant vanilla KillAmountOverlay when gd656killicon is present.
 * 2) Optional deduplicated R6S kill indicator linkage for non-gun kills confirmed by gd656killicon.
 */
public final class Gd656Compat {
    // Mirrors org.mods.gd656killicon.common.KillType constants without compile dependency
    private static final int KILL_TYPE_NORMAL = 0;
    private static final int KILL_TYPE_HEADSHOT = 1;
    private static final int KILL_TYPE_EXPLOSION = 2;
    private static final int KILL_TYPE_CRIT = 3;
    private static final int KILL_TYPE_DESTROY_VEHICLE = 5;

    private static volatile boolean contextMethodsResolved = false;
    private static Method contextTypeMethod = null;
    private static Method contextEntityIdMethod = null;

    private Gd656Compat() {
    }

    public static boolean isLoaded() {
        return ModList.get() != null && ModList.get().isLoaded("gd656killicon");
    }

    /**
     * Determines whether TaCZ's vanilla hotbar KillAmountOverlay should be suppressed.
     */
    public static boolean shouldHideTaCZKillAmountOverlay() {
        CompatConfig.KillAmountPolicy policy = CompatConfig.taczKillAmountPolicy.get();
        return switch (policy) {
            case ALWAYS_HIDE -> true;
            case KEEP_VANILLA -> false;
            case AUTO_HIDE_WITH_GD656 -> isLoaded();
        };
    }

    /**
     * Invoked from optional {@code Gd656HudElementManagerMixin} when gd656killicon triggers a HUD element.
     */
    public static void onHudElementTriggered(String category, String name, Object triggerContext) {
        if (!IndicatorConfig.enableCustomIndicator.get() || !CompatConfig.gd656CrossEventKillIndicator.get()) {
            return;
        }
        if (TaCZTweaksCompat.shouldHideHitMarkers()) {
            return;
        }
        if (!"kill_icon".equals(category) || triggerContext == null) {
            return;
        }
        // Ignore live preview triggers inside gd656killicon's configuration screen
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }

        ensureContextMethods(triggerContext.getClass());
        if (contextTypeMethod == null || contextEntityIdMethod == null) {
            return;
        }

        try {
            int killType = (Integer) contextTypeMethod.invoke(triggerContext);
            if (!isLethalKillType(killType)) {
                return;
            }
            int entityId = (Integer) contextEntityIdMethod.invoke(triggerContext);
            boolean isHeadshot = killType == KILL_TYPE_HEADSHOT;
            IndicatorStateManager.getInstance().recordExternalKill(entityId, isHeadshot, System.currentTimeMillis());
        } catch (Throwable ignored) {
        }
    }

    public static boolean isLethalKillType(int killType) {
        return killType == KILL_TYPE_NORMAL
                || killType == KILL_TYPE_HEADSHOT
                || killType == KILL_TYPE_EXPLOSION
                || killType == KILL_TYPE_CRIT
                || killType == KILL_TYPE_DESTROY_VEHICLE;
    }

    private static void ensureContextMethods(Class<?> contextClass) {
        if (contextMethodsResolved) {
            return;
        }
        synchronized (Gd656Compat.class) {
            if (contextMethodsResolved) {
                return;
            }
            try {
                contextTypeMethod = contextClass.getMethod("type");
                contextEntityIdMethod = contextClass.getMethod("entityId");
            } catch (Throwable ignored) {
                contextTypeMethod = null;
                contextEntityIdMethod = null;
            } finally {
                contextMethodsResolved = true;
            }
        }
    }
}
