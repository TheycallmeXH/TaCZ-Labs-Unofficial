package com.txttext.taczlabs.config.fileconfig;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Compatibility and synergy settings for CrosshairBobbingMod, TaCZ Tweaks, gd656killicon, and other UI mods.
 */
public class CompatConfig {
    public enum BobbingFollowMode {
        /** Follow screen-space translation only (filters out crouch -70deg rotation & attack scale distortion). */
        TRANSLATE_ONLY,
        /** Follow the full PoseStack transform (translation, rotation, and scale). */
        FULL,
        /** Ignore external PoseStack transforms and lock to screen center. */
        NONE
    }

    public enum ReloadCrosshairBehavior {
        /** Hide crosshair during reload / hide-crosshair animations (even if CrosshairBobbingMod redirects TaCZ's checks). */
        HIDE,
        /** Dim crosshair opacity to 25% during reload / hide-crosshair animations. */
        DIM,
        /** Keep crosshair fully visible during reload (matches CrosshairBobbingMod behavior). */
        SHOW
    }

    public enum KillAmountPolicy {
        /** Automatically hide TaCZ's vanilla KillAmountOverlay when gd656killicon is installed. */
        AUTO_HIDE_WITH_GD656,
        /** Always hide TaCZ's vanilla KillAmountOverlay. */
        ALWAYS_HIDE,
        /** Always keep TaCZ's vanilla KillAmountOverlay behavior. */
        KEEP_VANILLA
    }

    /* CrosshairBobbingMod integration */
    public static ForgeConfigSpec.EnumValue<BobbingFollowMode> bobbingFollowMode;
    public static ForgeConfigSpec.DoubleValue bobbingFollowIntensity;
    public static ForgeConfigSpec.BooleanValue indicatorFollowBobbing;
    public static ForgeConfigSpec.DoubleValue indicatorBobbingIntensity;
    public static ForgeConfigSpec.EnumValue<ReloadCrosshairBehavior> reloadCrosshairBehavior;

    /* TaCZ Tweaks compliance */
    public static ForgeConfigSpec.BooleanValue respectTaCZTweaksHideHitMarkers;

    /* gd656killicon & vanilla HUD coordination */
    public static ForgeConfigSpec.EnumValue<KillAmountPolicy> taczKillAmountPolicy;
    public static ForgeConfigSpec.BooleanValue gd656CrossEventKillIndicator;
    public static ForgeConfigSpec.BooleanValue gd656CrossEventOnlyWhenHoldingGun;

    public static void init(ForgeConfigSpec.Builder builder) {
        builder.push("Compatibility");

        builder.push("CrosshairBobbingMod");
        bobbingFollowMode = builder
                .comment("How TaCZ:Labs crosshair follows CrosshairBobbingMod / external PoseStack transforms.\nTRANSLATE_ONLY (Recommended): Smooth view/camera bobbing without crouch -70deg tilt.\nFULL: Full matrix transform (translation + rotation + scale).\nNONE: Fixed screen center.")
                .defineEnum("Bobbing Follow Mode", BobbingFollowMode.TRANSLATE_ONLY);
        bobbingFollowIntensity = builder
                .comment("Multiplier for crosshair bobbing follow amplitude (0.0 ~ 2.0, default 1.0).")
                .defineInRange("Bobbing Follow Intensity", 1.0, 0.0, 2.0);
        indicatorFollowBobbing = builder
                .comment("Whether hit and R6S kill indicators follow CrosshairBobbingMod displacement.")
                .define("Indicator Follow Bobbing", true);
        indicatorBobbingIntensity = builder
                .comment("Multiplier for hit/kill indicator bobbing amplitude (0.0 ~ 2.0, default 1.0).")
                .defineInRange("Indicator Bobbing Intensity", 1.0, 0.0, 2.0);
        reloadCrosshairBehavior = builder
                .comment("Crosshair visibility during reload or hide-crosshair gun animations (handles CrosshairBobbingMod's reload redirect).\nHIDE: Hide crosshair.\nDIM: Dim crosshair to 25% alpha.\nSHOW: Keep visible.")
                .defineEnum("Reload Crosshair Behavior", ReloadCrosshairBehavior.HIDE);
        builder.pop();

        builder.push("TaCZTweaks");
        respectTaCZTweaksHideHitMarkers = builder
                .comment("Strictly obey TaCZ Tweaks' hideHitMarkers setting (including server-synced config).")
                .define("Respect TaCZ Tweaks Hide Hit Markers", true);
        builder.pop();

        builder.push("GD656KilliconAndUI");
        taczKillAmountPolicy = builder
                .comment("Policy for TaCZ's vanilla KillAmountOverlay (the x1/x2 kill counter above the hotbar).\nAUTO_HIDE_WITH_GD656: Hide automatically when gd656killicon is loaded.\nALWAYS_HIDE: Always hide.\nKEEP_VANILLA: Keep TaCZ default.")
                .defineEnum("TaCZ Kill Amount Overlay Policy", KillAmountPolicy.AUTO_HIDE_WITH_GD656);
        gd656CrossEventKillIndicator = builder
                .comment("When gd656killicon is loaded, also trigger the R6S kill indicator on non-gun kills confirmed by gd656killicon (explosives, melee, vehicle destruction, etc.), deduplicated against TaCZ gun kills.")
                .define("GD656 Cross-Event Kill Indicator", true);
        gd656CrossEventOnlyWhenHoldingGun = builder
                .comment("Only show gd656killicon-linked R6S kill indicators when holding a TaCZ firearm. Set false to show on any weapon/item.")
                .define("GD656 Cross-Event Only When Holding Gun", false);
        builder.pop();

        builder.pop();
    }
}
