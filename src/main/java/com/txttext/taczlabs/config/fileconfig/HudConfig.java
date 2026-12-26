package com.txttext.taczlabs.config.fileconfig;

import com.txttext.taczlabs.hud.crosshair.CrosshairRender;
import com.txttext.taczlabs.hud.crosshair.CrosshairType;
import com.txttext.taczlabs.hud.crosshair.DotStyle;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/**
 * Client HUD & crosshair configuration.
 * Retains upstream key names for drop-in config compatibility.
 */
public class HudConfig {
    public static ForgeConfigSpec.BooleanValue ENABLE_TL_CROSSHAIR;
    public static ForgeConfigSpec.BooleanValue indicatorOnlyMode;
    public static ForgeConfigSpec.EnumValue<CrosshairRender.SpreadType> spreadTypes;

    /* Global visual settings */
    public static ForgeConfigSpec.IntValue color;
    public static ForgeConfigSpec.IntValue R;
    public static ForgeConfigSpec.IntValue G;
    public static ForgeConfigSpec.IntValue B;
    public static ForgeConfigSpec.IntValue A;

    public static ForgeConfigSpec.IntValue shadowAlpha;
    public static ForgeConfigSpec.IntValue shadowOffset;
    public static ForgeConfigSpec.IntValue maxSpread;
    public static ForgeConfigSpec.IntValue animSpeed;
    public static ForgeConfigSpec.BooleanValue shootingSpread;
    public static ForgeConfigSpec.BooleanValue smoothAdsFade;
    public static ForgeConfigSpec.BooleanValue hideWhenScreenOpen;

    /* Per-weapon-type crosshairs */
    public static ForgeConfigSpec.EnumValue<CrosshairType> pistolCrosshair;
    public static ForgeConfigSpec.EnumValue<CrosshairType> smgCrosshair;
    public static ForgeConfigSpec.EnumValue<CrosshairType> rifleCrosshair;
    public static ForgeConfigSpec.EnumValue<CrosshairType> mgCrosshair;
    public static ForgeConfigSpec.EnumValue<CrosshairType> shotgunCrosshair;
    public static ForgeConfigSpec.EnumValue<CrosshairType> sniperCrosshair;
    public static ForgeConfigSpec.EnumValue<CrosshairType> rpgCrosshair;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> customCrosshairs;
    public static ForgeConfigSpec.EnumValue<DotStyle> dotStyle;

    /* Per-crosshair geometry settings */
    public static ForgeConfigSpec.IntValue crosshairRadius;
    public static ForgeConfigSpec.IntValue crosshairLength;
    public static ForgeConfigSpec.IntValue crosshairWidth;
    public static ForgeConfigSpec.IntValue rectCrosshairRadius;
    public static ForgeConfigSpec.IntValue rectCrosshairLength;
    public static ForgeConfigSpec.IntValue rectCrosshairWidth;
    public static ForgeConfigSpec.IntValue rightAngleCrosshairRadius;
    public static ForgeConfigSpec.IntValue rightAngleCrosshairWidth;
    public static ForgeConfigSpec.IntValue arcCrosshairRadius;
    public static ForgeConfigSpec.IntValue arcCrosshairLength;
    public static ForgeConfigSpec.IntValue arcCrosshairWidth;

    public static void init(ForgeConfigSpec.Builder builder) {
        builder.push("HUD");

        ENABLE_TL_CROSSHAIR = builder
                .comment("Enable TaCZ:Labs custom dynamic crosshair.")
                .define("Enable TaCZ:Labs Crosshair", true);

        indicatorOnlyMode = builder
                .comment("Hide both TaCZ vanilla crosshair and TaCZ:Labs crosshair, keeping ONLY the hit & kill indicators.\nIdeal for hardcore tactical gameplay, laser-sight aiming, or using another crosshair mod.")
                .define("Indicator Only Mode (Hide Crosshair)", false);

        builder.push("Global Settings");
        color = builder
                .comment("Crosshair ARGB HEX color, format: 0xAARRGGBB.")
                .defineInRange("Crosshair Color", 0xE6FFFFCC, Integer.MIN_VALUE, Integer.MAX_VALUE);
        A = builder.defineInRange("A", 0xE6, 0, 255);
        R = builder.defineInRange("R", 0xFF, 0, 255);
        G = builder.defineInRange("G", 0xFF, 0, 255);
        B = builder.defineInRange("B", 0xCC, 0, 255);

        shadowAlpha = builder
                .comment("Shadow alpha of crosshair, range 0 ~ 255, default 128.")
                .defineInRange("Shadow Alpha", 128, 0, 255);
        shadowOffset = builder
                .comment("Shadow offset of crosshair, range 0 ~ 3, default 1.")
                .defineInRange("Shadow Offset", 1, 0, 3);
        smoothAdsFade = builder
                .comment("Smoothly fade crosshair opacity during ADS transition instead of instant pop-out.")
                .define("Smooth ADS Fade", true);
        hideWhenScreenOpen = builder
                .comment("Hide crosshair and hit/kill indicators whenever any GUI screen is open (e.g. gd656killicon preview, Z-Tweaks refit screen, Cloth Config).")
                .define("Hide When Screen Open", true);
        builder.pop();

        spreadTypes = builder
                .comment("REAL: Follows the actual firearm spread\nVIRTUAL: moving*2, sneaking*0.7, lying*0.5\nSPEED: Moving based on player speed, sneaking*0.7, lying*0.5")
                .defineEnum("Spread Rules", CrosshairRender.SpreadType.REAL);

        maxSpread = builder
                .comment("Max spread radius, range 0 ~ 50, default 30.")
                .defineInRange("Crosshair Max Spread", 30, 0, 50);

        animSpeed = builder
                .comment("Speed of crosshair animation, range 10 ~ 30, default 20.")
                .defineInRange("Anim Speed", 20, 10, 30);

        shootingSpread = builder
                .comment("Enable dynamic recoil kick on crosshair when firing.")
                .define("Shooting Spread", true);

        builder.push("Crosshair Type");
        pistolCrosshair = builder.comment("Crosshair for pistol").defineEnum("Pistol Crosshair", CrosshairType.RIGHT_ANGLE);
        smgCrosshair = builder.comment("Crosshair for SMG").defineEnum("SMG Crosshair", CrosshairType.ARC);
        rifleCrosshair = builder.comment("Crosshair for rifle").defineEnum("Rifle Crosshair", CrosshairType.CROSSHAIR);
        mgCrosshair = builder.comment("Crosshair for MG").defineEnum("MG Crosshair", CrosshairType.CROSSHAIR);
        shotgunCrosshair = builder.comment("Crosshair for shotgun").defineEnum("Shotgun Crosshair", CrosshairType.RECT);
        sniperCrosshair = builder.comment("Crosshair for sniper").defineEnum("Sniper Crosshair", CrosshairType.CROSSHAIR);
        rpgCrosshair = builder.comment("Crosshair for RPG/heavy weapon").defineEnum("RPG Crosshair", CrosshairType.RULER);

        customCrosshairs = builder
                .comment("Per-gun crosshair overrides. Format: \"namespace:gun_id=CROSSHAIR_TYPE\" (e.g. \"tacz:ak47=CROSSHAIR\", \"tacz:m870=RECT\").\nAvailable types: CROSSHAIR, RECT, RIGHT_ANGLE, ARC, RULER, POINT, TACZ.")
                .defineListAllowEmpty(
                        "Custom Crosshairs",
                        List::of,
                        obj -> obj instanceof String s && s.contains("=")
                );

        dotStyle = builder.comment("Crosshair Dot Style").defineEnum("Dot Style", DotStyle.RECT);
        builder.pop();

        builder.push("Crosshair Properties");
        crosshairRadius = builder.comment("Radius of cross crosshair, range 0 ~ 10, default 5.").defineInRange("Crosshair Radius", 5, 0, 10);
        crosshairLength = builder.comment("Length of cross crosshair, range 1 ~ 20, default 6.").defineInRange("Crosshair Length", 6, 1, 20);
        crosshairWidth = builder.comment("Width of cross crosshair, range 1 ~ 10, default 1.").defineInRange("Crosshair Width", 1, 1, 10);

        rectCrosshairRadius = builder.comment("Radius of rect crosshair, range 0 ~ 20, default 10.").defineInRange("Rect Crosshair Radius", 10, 0, 20);
        rectCrosshairLength = builder.comment("Length of rect crosshair, range 1 ~ 20, default 6.").defineInRange("Rect Crosshair Length", 6, 1, 20);
        rectCrosshairWidth = builder.comment("Width of rect crosshair, range 1 ~ 10, default 1.").defineInRange("Rect Crosshair Width", 1, 1, 10);

        rightAngleCrosshairRadius = builder.comment("Radius of right angle crosshair, range 0 ~ 10, default 4.").defineInRange("Right Angle Crosshair Radius", 4, 0, 10);
        rightAngleCrosshairWidth = builder.comment("Width of right angle crosshair, range 1 ~ 5, default 1.").defineInRange("Right Angle Crosshair Width", 1, 1, 5);

        arcCrosshairRadius = builder.comment("Radius of arc crosshair, range 0 ~ 20, default 8.").defineInRange("Arc Crosshair Radius", 8, 0, 20);
        arcCrosshairLength = builder.comment("Length of arc crosshair, range 1 ~ 20, default 6.").defineInRange("Arc Crosshair Length", 6, 1, 20);
        arcCrosshairWidth = builder.comment("Width of arc crosshair, range 1 ~ 10, default 2.").defineInRange("Arc Crosshair Width", 2, 1, 10);
        builder.pop();

        builder.pop();
    }
}
