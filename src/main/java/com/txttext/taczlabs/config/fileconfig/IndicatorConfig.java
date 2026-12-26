package com.txttext.taczlabs.config.fileconfig;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuration for the enhanced Hit Marker, Rainbow Six Siege style Kill Indicator,
 * and true ADS optical sight center tracking.
 */
public class IndicatorConfig {
    public enum KillIndicatorStyle {
        /** Classic R6S crimson red X on normal kills + crisp outer double-chevron accent & pulse on headshot kills. */
        R6S_ENHANCED_HEADSHOT,
        /** Authentic classic Rainbow Six Siege unified crimson red X for all kills. */
        R6S_CLASSIC_UNIFIED,
        /** Sleeker, compact tactical red X for minimal center obstruction. */
        MINIMAL_TACTICAL
    }

    public enum KillAnimDirection {
        /** Authentic Rainbow Six Siege style: four sharp crimson blades rapidly converge inward from outside. */
        CONVERGE_INWARD,
        /** Outward burst style: blades snap outward from center. */
        EXPAND_OUTWARD
    }

    public static ForgeConfigSpec.BooleanValue enableCustomIndicator;

    /* ADS true sight tracking */
    public static ForgeConfigSpec.BooleanValue adsTrackTrueSight;
    public static ForgeConfigSpec.DoubleValue adsSightFollowStrength;
    public static ForgeConfigSpec.DoubleValue adsSightProjectionDistance;

    /* Hit indicator settings */
    public static ForgeConfigSpec.IntValue hitColor;
    public static ForgeConfigSpec.IntValue headshotHitColor;
    public static ForgeConfigSpec.IntValue hitDurationMs;
    public static ForgeConfigSpec.DoubleValue hitArmLength;
    public static ForgeConfigSpec.DoubleValue hitThickness;
    public static ForgeConfigSpec.DoubleValue hitBaseGap;
    public static ForgeConfigSpec.BooleanValue hitAdaptToCrosshair;
    public static ForgeConfigSpec.DoubleValue hitCrosshairAdaptRatio;
    public static ForgeConfigSpec.DoubleValue hitAdsScale;
    public static ForgeConfigSpec.DoubleValue hitPunchAmount;
    public static ForgeConfigSpec.BooleanValue hitOutlineEnabled;
    public static ForgeConfigSpec.IntValue hitOutlineAlpha;

    /* R6S kill indicator settings */
    public static ForgeConfigSpec.EnumValue<KillIndicatorStyle> killStyle;
    public static ForgeConfigSpec.EnumValue<KillAnimDirection> killAnimDirection;
    public static ForgeConfigSpec.IntValue killConvergeDurationMs;
    public static ForgeConfigSpec.DoubleValue killConvergeDistance;
    public static ForgeConfigSpec.DoubleValue killEdgeSoftness;
    public static ForgeConfigSpec.BooleanValue killSharpTips;
    public static ForgeConfigSpec.IntValue killColor;
    public static ForgeConfigSpec.IntValue headshotKillColor;
    public static ForgeConfigSpec.IntValue killDurationMs;
    public static ForgeConfigSpec.DoubleValue killArmLength;
    public static ForgeConfigSpec.DoubleValue killThickness;
    public static ForgeConfigSpec.DoubleValue killInnerGap;
    public static ForgeConfigSpec.DoubleValue killAdsScale;
    public static ForgeConfigSpec.BooleanValue killImpactEcho;
    public static ForgeConfigSpec.BooleanValue killOutlineEnabled;
    public static ForgeConfigSpec.IntValue killOutlineAlpha;
    public static ForgeConfigSpec.BooleanValue killOverridesHit;

    public static void init(ForgeConfigSpec.Builder builder) {
        builder.push("HitAndKillIndicator");

        enableCustomIndicator = builder
                .comment("Enable enhanced Hit Indicator and Rainbow Six Siege style Kill Indicator.\nReplaces TaCZ's vanilla hit/kill marker when enabled, while still respecting TaCZ Tweaks' hideHitMarkers setting.")
                .define("Enable Custom Indicator", true);

        builder.push("ADS Sight Tracking");
        adsTrackTrueSight = builder
                .comment("Track the real 3D optic / iron-sight reticle center while ADS instead of fixed geometric screen center.\nAutomatically compatible with TaCZ recoil, TaCZ Additions (FreeAim / gun sway / visual recoil), FPS Recoil Curves, etc.")
                .define("ADS Track True Sight Center", true);
        adsSightFollowStrength = builder
                .comment("Follow strength multiplier for ADS true sight projection (0.0 ~ 1.5, default 1.0).")
                .defineInRange("ADS Sight Follow Strength", 1.0, 0.0, 1.5);
        adsSightProjectionDistance = builder
                .comment("Optical focal projection distance in meters ahead of the sight node (0.25 ~ 5.0, default 0.85).\nLower values emphasize physical sight translation; higher values emphasize angular barrel/FreeAim tilt.")
                .defineInRange("ADS Sight Projection Distance", 0.85, 0.25, 5.0);
        builder.pop();

        builder.push("Hit Indicator");
        hitColor = builder
                .comment("Body hit indicator ARGB color (default crisp white 0xF2FFFFFF).")
                .defineInRange("Hit Color", 0xF2FFFFFF, Integer.MIN_VALUE, Integer.MAX_VALUE);
        headshotHitColor = builder
                .comment("Non-lethal headshot indicator ARGB color (default amber gold 0xFFFFA826).")
                .defineInRange("Headshot Hit Color", 0xFFFFA826, Integer.MIN_VALUE, Integer.MAX_VALUE);
        hitDurationMs = builder
                .comment("Hit indicator total animation duration in milliseconds (100 ~ 800, default 260).")
                .defineInRange("Hit Duration Ms", 260, 100, 800);
        hitArmLength = builder
                .comment("Hit indicator diagonal arm length in GUI pixels (2.0 ~ 14.0, default 5.0).")
                .defineInRange("Hit Arm Length", 5.0, 2.0, 14.0);
        hitThickness = builder
                .comment("Hit indicator arm thickness in GUI pixels (0.5 ~ 4.0, default 1.25).")
                .defineInRange("Hit Thickness", 1.25, 0.5, 4.0);
        hitBaseGap = builder
                .comment("Hit indicator base inner gap radius in GUI pixels (0.5 ~ 16.0, default 3.0).")
                .defineInRange("Hit Base Gap", 3.0, 0.5, 16.0);
        hitAdaptToCrosshair = builder
                .comment("Adapt hit indicator inner gap dynamically to the current crosshair spread.")
                .define("Adapt To Crosshair Spread", true);
        hitCrosshairAdaptRatio = builder
                .comment("How strongly hit indicator inner gap follows current crosshair spread (0.0 ~ 1.0, default 0.35).")
                .defineInRange("Crosshair Adapt Ratio", 0.35, 0.0, 1.0);
        hitAdsScale = builder
                .comment("Scale multiplier for hit indicator while ADS so optics stay clear (0.4 ~ 1.5, default 0.85).")
                .defineInRange("Hit ADS Scale", 0.85, 0.4, 1.5);
        hitPunchAmount = builder
                .comment("Outward impact punch amplitude in pixels on hit (0.0 ~ 8.0, default 2.6).")
                .defineInRange("Hit Punch Amount", 2.6, 0.0, 8.0);
        hitOutlineEnabled = builder
                .comment("Draw crisp dark outline around hit indicator for contrast on bright backgrounds.")
                .define("Hit Outline Enabled", true);
        hitOutlineAlpha = builder
                .comment("Hit indicator outline alpha (0 ~ 255, default 155).")
                .defineInRange("Hit Outline Alpha", 155, 0, 255);
        builder.pop();

        builder.push("Kill Indicator");
        killStyle = builder
                .comment("R6S_ENHANCED_HEADSHOT: Classic R6S crimson X + double-chevron headshot accent\nR6S_CLASSIC_UNIFIED: Authentic R6S unified crimson X for all kills\nMINIMAL_TACTICAL: Compact sleek red X")
                .defineEnum("Kill Indicator Style", KillIndicatorStyle.R6S_ENHANCED_HEADSHOT);
        killAnimDirection = builder
                .comment("CONVERGE_INWARD (R6S Default): Four crimson blades rapidly converge inward from outside.\nEXPAND_OUTWARD: Blades burst outward from center.")
                .defineEnum("Kill Animation Direction", KillAnimDirection.CONVERGE_INWARD);
        killConvergeDurationMs = builder
                .comment("Duration of the inward convergence (or outward burst) travel phase in milliseconds (40 ~ 350, default 135).\nHigher values make the convergence motion slower and easier to perceive.")
                .defineInRange("Kill Converge Duration Ms", 135, 40, 350);
        killConvergeDistance = builder
                .comment("Starting outer travel distance in pixels for inward convergence (or burst distance for outward mode), range 1.0 ~ 24.0, default 9.0.")
                .defineInRange("Kill Converge Distance", 9.0, 1.0, 24.0);
        killEdgeSoftness = builder
                .comment("Feathered soft edge / anti-alias glow width in pixels around the R6S red X (0.0 ~ 3.5, default 1.15). Set 0 for hard edges.")
                .defineInRange("Kill Edge Softness", 1.15, 0.0, 3.5);
        killSharpTips = builder
                .comment("Taper all four outer corners of the R6S kill X into razor-sharp pointed tips.")
                .define("Kill Sharp Outer Tips", true);
        killColor = builder
                .comment("Normal kill R6S red X ARGB color (default crimson 0xFFEA2020).")
                .defineInRange("Kill Color", 0xFFEA2020, Integer.MIN_VALUE, Integer.MAX_VALUE);
        headshotKillColor = builder
                .comment("Headshot kill ARGB color (default bright scarlet 0xFFFF2438).")
                .defineInRange("Headshot Kill Color", 0xFFFF2438, Integer.MIN_VALUE, Integer.MAX_VALUE);
        killDurationMs = builder
                .comment("Kill indicator total animation duration in milliseconds (150 ~ 1000, default 460).")
                .defineInRange("Kill Duration Ms", 460, 150, 1000);
        killArmLength = builder
                .comment("Kill X diagonal arm length in GUI pixels (3.0 ~ 18.0, default 8.5).")
                .defineInRange("Kill Arm Length", 8.5, 3.0, 18.0);
        killThickness = builder
                .comment("Kill X arm thickness in GUI pixels (0.8 ~ 5.0, default 2.0).")
                .defineInRange("Kill Thickness", 2.0, 0.8, 5.0);
        killInnerGap = builder
                .comment("Kill X center aperture gap in GUI pixels (0.0 ~ 10.0, default 1.8).")
                .defineInRange("Kill Inner Gap", 1.8, 0.0, 10.0);
        killAdsScale = builder
                .comment("Scale multiplier for kill X while ADS (0.5 ~ 1.5, default 0.92).")
                .defineInRange("Kill ADS Scale", 0.92, 0.5, 1.5);
        killImpactEcho = builder
                .comment("Render brief R6S-style crimson convergence/impact echo trail when confirming a kill.")
                .define("Kill Impact Echo", true);
        killOutlineEnabled = builder
                .comment("Draw soft dark outline around kill X for high contrast.")
                .define("Kill Outline Enabled", true);
        killOutlineAlpha = builder
                .comment("Kill X outline alpha (0 ~ 255, default 175).")
                .defineInRange("Kill Outline Alpha", 175, 0, 255);
        killOverridesHit = builder
                .comment("Suppress the regular hitmarker while a kill confirmation X is active for the same shot.")
                .define("Kill Overrides Hit", true);
        builder.pop();

        builder.pop();
    }
}
