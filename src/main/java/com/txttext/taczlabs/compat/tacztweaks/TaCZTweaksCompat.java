package com.txttext.taczlabs.compat.tacztweaks;

import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Optional soft-compatibility bridge to MUKSC's TaCZ Tweaks mod.
 * Supports both TaCZ Tweaks 3.x ({@code Config$AudioAndVisuals$Visuals.hideHitMarkers()})
 * and TaCZ Tweaks 2.x ({@code Config$Tweaks.INSTANCE.hideHitMarkers()}) with zero hard dependency.
 */
public final class TaCZTweaksCompat {
    private static volatile boolean initialized = false;
    private static Object targetInstance = null;
    private static Method hideHitMarkersMethod = null;

    private TaCZTweaksCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get() != null && ModList.get().isLoaded("tacztweaks");
    }

    /**
     * Returns true if TaCZ Tweaks is loaded and currently requests hiding hit markers.
     */
    public static boolean shouldHideHitMarkers() {
        if (!CompatConfig.respectTaCZTweaksHideHitMarkers.get()) {
            return false;
        }
        if (!isLoaded()) {
            return false;
        }
        ensureResolved();
        if (hideHitMarkersMethod == null) {
            return false;
        }
        try {
            Object result = hideHitMarkersMethod.invoke(targetInstance);
            return Boolean.TRUE.equals(result);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void ensureResolved() {
        if (initialized) {
            return;
        }
        synchronized (TaCZTweaksCompat.class) {
            if (initialized) {
                return;
            }
            try {
                // 1. TaCZ Tweaks 3.x: Config$AudioAndVisuals$Visuals.hideHitMarkers()
                if (tryBind("me.muksc.tacztweaks.config.Config$AudioAndVisuals$Visuals")) {
                    return;
                }
                // 2. TaCZ Tweaks 2.x: Config$Tweaks.INSTANCE.hideHitMarkers()
                tryBind("me.muksc.tacztweaks.config.Config$Tweaks");
            } finally {
                initialized = true;
            }
        }
    }

    private static boolean tryBind(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            Method method = clazz.getMethod("hideHitMarkers");
            if (Modifier.isStatic(method.getModifiers())) {
                targetInstance = null;
                hideHitMarkersMethod = method;
                return true;
            }
            Field instanceField = clazz.getField("INSTANCE");
            Object instance = instanceField.get(null);
            if (instance != null) {
                targetInstance = instance;
                hideHitMarkersMethod = method;
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
