package com.txttext.taczlabs.config.clothconfig;

import com.txttext.taczlabs.config.fileconfig.HudConfig;
import com.txttext.taczlabs.hud.crosshair.CrosshairRender;
import com.txttext.taczlabs.hud.crosshair.CrosshairType;
import com.txttext.taczlabs.hud.crosshair.DotStyle;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HudClothConfig {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void init(ConfigBuilder builder, ConfigEntryBuilder entryBuilder) {
        ConfigCategory hud = builder.getOrCreateCategory(Component.translatable("config.taczlabs.hud"));

        hud.addEntry(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.hud.enable_tl_crosshair"),
                        HudConfig.ENABLE_TL_CROSSHAIR.get()
                )
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.hud.enable_tl_crosshair.desc"))
                .setSaveConsumer(HudConfig.ENABLE_TL_CROSSHAIR::set)
                .build());

        hud.addEntry(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.hud.indicator_only_mode"),
                        HudConfig.indicatorOnlyMode.get()
                )
                .setDefaultValue(false)
                .setTooltip(Component.translatable("config.taczlabs.hud.indicator_only_mode.desc"))
                .setSaveConsumer(HudConfig.indicatorOnlyMode::set)
                .build());

        /* Visual & animation settings */
        List<AbstractConfigListEntry<?>> dynamicAndShadow = new ArrayList<>();

        dynamicAndShadow.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_alpha"), HudConfig.A.get(), 0, 255)
                .setDefaultValue(0xE6)
                .setSaveConsumer(val -> {
                    HudConfig.A.set(val);
                    updateColorFromARGB();
                }).build());
        dynamicAndShadow.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_red"), HudConfig.R.get(), 0, 255)
                .setDefaultValue(0xFF)
                .setSaveConsumer(val -> {
                    HudConfig.R.set(val);
                    updateColorFromARGB();
                }).build());
        dynamicAndShadow.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_green"), HudConfig.G.get(), 0, 255)
                .setDefaultValue(0xFF)
                .setSaveConsumer(val -> {
                    HudConfig.G.set(val);
                    updateColorFromARGB();
                }).build());
        dynamicAndShadow.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_blue"), HudConfig.B.get(), 0, 255)
                .setDefaultValue(0xCC)
                .setSaveConsumer(val -> {
                    HudConfig.B.set(val);
                    updateColorFromARGB();
                }).build());

        dynamicAndShadow.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.shadow_alpha"),
                        HudConfig.shadowAlpha.get(), 0, 255)
                .setTooltip(Component.translatable("config.taczlabs.hud.shadow_alpha.desc"))
                .setDefaultValue(128)
                .setSaveConsumer(HudConfig.shadowAlpha::set)
                .build());
        dynamicAndShadow.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.shadow_offset"),
                        HudConfig.shadowOffset.get(), 0, 3)
                .setTooltip(Component.translatable("config.taczlabs.hud.shadow_offset.desc"))
                .setDefaultValue(1)
                .setSaveConsumer(HudConfig.shadowOffset::set)
                .build());
        dynamicAndShadow.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.hud.smooth_ads_fade"),
                        HudConfig.smoothAdsFade.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.hud.smooth_ads_fade.desc"))
                .setSaveConsumer(HudConfig.smoothAdsFade::set)
                .build());
        dynamicAndShadow.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.hud.hide_when_screen_open"),
                        HudConfig.hideWhenScreenOpen.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.hud.hide_when_screen_open.desc"))
                .setSaveConsumer(HudConfig.hideWhenScreenOpen::set)
                .build());
        dynamicAndShadow.add(entryBuilder.startEnumSelector(
                        Component.translatable("config.taczlabs.hud.spread_type"),
                        CrosshairRender.SpreadType.class,
                        HudConfig.spreadTypes.get())
                .setDefaultValue(HudConfig.spreadTypes.getDefault())
                .setTooltip(Component.translatable("config.taczlabs.hud.spread_type.desc"))
                .setEnumNameProvider(value -> Component.translatable("config.taczlabs.hud.spread_type." + value.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(HudConfig.spreadTypes::set)
                .build());
        dynamicAndShadow.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.max_spread"),
                        HudConfig.maxSpread.get(), 0, 50)
                .setTooltip(Component.translatable("config.taczlabs.hud.max_spread.desc"))
                .setDefaultValue(30)
                .setSaveConsumer(HudConfig.maxSpread::set)
                .build());
        dynamicAndShadow.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.anim_speed"),
                        HudConfig.animSpeed.get(), 10, 30)
                .setDefaultValue(20)
                .setTooltip(Component.translatable("config.taczlabs.hud.anim_speed.desc"))
                .setSaveConsumer(HudConfig.animSpeed::set)
                .build());
        dynamicAndShadow.add(entryBuilder.startBooleanToggle(Component.translatable("config.taczlabs.hud.shooting_spread"),
                        HudConfig.shootingSpread.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.hud.shooting_spread.desc"))
                .setSaveConsumer(HudConfig.shootingSpread::set)
                .build());

        hud.addEntry(entryBuilder.startSubCategory(Component.translatable("config.taczlabs.hud.dynamic_and_shadow"),
                        (List<AbstractConfigListEntry>) (List<?>) dynamicAndShadow)
                .setTooltip(Component.translatable("config.taczlabs.hud.dynamic_and_shadow.desc"))
                .setExpanded(true)
                .build());

        /* Crosshair type per weapon category + custom per-gun rules */
        List<AbstractConfigListEntry<?>> crosshairType = new ArrayList<>();
        crosshairType.add(buildWeaponSelector(entryBuilder, "config.taczlabs.hud.gun.crosshair.pistol", HudConfig.pistolCrosshair));
        crosshairType.add(buildWeaponSelector(entryBuilder, "config.taczlabs.hud.gun.crosshair.smg", HudConfig.smgCrosshair));
        crosshairType.add(buildWeaponSelector(entryBuilder, "config.taczlabs.hud.gun.crosshair.rifle", HudConfig.rifleCrosshair));
        crosshairType.add(buildWeaponSelector(entryBuilder, "config.taczlabs.hud.gun.crosshair.mg", HudConfig.mgCrosshair));
        crosshairType.add(buildWeaponSelector(entryBuilder, "config.taczlabs.hud.gun.crosshair.sniper", HudConfig.sniperCrosshair));
        crosshairType.add(buildWeaponSelector(entryBuilder, "config.taczlabs.hud.gun.crosshair.shotgun", HudConfig.shotgunCrosshair));
        crosshairType.add(buildWeaponSelector(entryBuilder, "config.taczlabs.hud.gun.crosshair.rpg", HudConfig.rpgCrosshair));

        List<String> currentCustomRules = new ArrayList<>();
        for (String entry : HudConfig.customCrosshairs.get()) {
            currentCustomRules.add(entry);
        }
        crosshairType.add(entryBuilder.startStrList(
                        Component.translatable("config.taczlabs.hud.custom_crosshairs"),
                        currentCustomRules)
                .setDefaultValue(List.of())
                .setTooltip(Component.translatable("config.taczlabs.hud.custom_crosshairs.desc"))
                .setSaveConsumer(HudConfig.customCrosshairs::set)
                .build());

        hud.addEntry(entryBuilder.startSubCategory(Component.translatable("config.taczlabs.hud.crosshair.crosshair_type"),
                        (List<AbstractConfigListEntry>) (List<?>) crosshairType)
                .setTooltip(Component.translatable("config.taczlabs.hud.crosshair.crosshair_type.desc"))
                .setExpanded(true)
                .build());

        /* Center dot style */
        List<AbstractConfigListEntry<?>> dotStyleList = new ArrayList<>();
        dotStyleList.add(entryBuilder.startEnumSelector(
                        Component.translatable("config.taczlabs.hud.gun.crosshair.dotstyle"),
                        DotStyle.class,
                        HudConfig.dotStyle.get())
                .setDefaultValue(HudConfig.dotStyle.getDefault())
                .setEnumNameProvider(value -> Component.translatable("config.taczlabs.hud.gun.crosshair.dotstyle." + value.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(HudConfig.dotStyle::set)
                .build());
        hud.addEntry(entryBuilder.startSubCategory(Component.translatable("config.taczlabs.hud.gun.crosshair.dotstyle"),
                        (List<AbstractConfigListEntry>) (List<?>) dotStyleList)
                .setTooltip(Component.translatable("config.taczlabs.hud.gun.crosshair.dotstyle.desc"))
                .setExpanded(false)
                .build());

        /* Individual crosshair geometry settings */
        List<AbstractConfigListEntry<?>> eachCrosshairProperties = new ArrayList<>();

        List<AbstractConfigListEntry<?>> crosshairProperties = new ArrayList<>();
        crosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_radius"), HudConfig.crosshairRadius.get(), 0, 10)
                .setDefaultValue(5).setSaveConsumer(HudConfig.crosshairRadius::set).build());
        crosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_length"), HudConfig.crosshairLength.get(), 1, 20)
                .setDefaultValue(6).setSaveConsumer(HudConfig.crosshairLength::set).build());
        crosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_width"), HudConfig.crosshairWidth.get(), 1, 10)
                .setDefaultValue(1).setSaveConsumer(HudConfig.crosshairWidth::set).build());
        eachCrosshairProperties.add(entryBuilder.startSubCategory(Component.translatable("config.taczlabs.hud.crosshair.crosshair"),
                (List<AbstractConfigListEntry>) (List<?>) crosshairProperties).setExpanded(false).build());

        List<AbstractConfigListEntry<?>> rectCrosshairProperties = new ArrayList<>();
        rectCrosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_radius"), HudConfig.rectCrosshairRadius.get(), 0, 20)
                .setDefaultValue(10).setSaveConsumer(HudConfig.rectCrosshairRadius::set).build());
        rectCrosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_length"), HudConfig.rectCrosshairLength.get(), 1, 20)
                .setDefaultValue(6).setSaveConsumer(HudConfig.rectCrosshairLength::set).build());
        rectCrosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_width"), HudConfig.rectCrosshairWidth.get(), 1, 10)
                .setDefaultValue(1).setSaveConsumer(HudConfig.rectCrosshairWidth::set).build());
        eachCrosshairProperties.add(entryBuilder.startSubCategory(Component.translatable("config.taczlabs.hud.crosshair.rect"),
                (List<AbstractConfigListEntry>) (List<?>) rectCrosshairProperties).setExpanded(false).build());

        List<AbstractConfigListEntry<?>> rightAngleCrosshairProperties = new ArrayList<>();
        rightAngleCrosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_radius"), HudConfig.rightAngleCrosshairRadius.get(), 0, 10)
                .setDefaultValue(4).setSaveConsumer(HudConfig.rightAngleCrosshairRadius::set).build());
        rightAngleCrosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_width"), HudConfig.rightAngleCrosshairWidth.get(), 1, 5)
                .setDefaultValue(1).setSaveConsumer(HudConfig.rightAngleCrosshairWidth::set).build());
        eachCrosshairProperties.add(entryBuilder.startSubCategory(Component.translatable("config.taczlabs.hud.crosshair.right_angle"),
                (List<AbstractConfigListEntry>) (List<?>) rightAngleCrosshairProperties).setExpanded(false).build());

        List<AbstractConfigListEntry<?>> arcCrosshairProperties = new ArrayList<>();
        arcCrosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_radius"), HudConfig.arcCrosshairRadius.get(), 0, 20)
                .setDefaultValue(8).setSaveConsumer(HudConfig.arcCrosshairRadius::set).build());
        arcCrosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_length"), HudConfig.arcCrosshairLength.get(), 1, 20)
                .setDefaultValue(6).setSaveConsumer(HudConfig.arcCrosshairLength::set).build());
        arcCrosshairProperties.add(entryBuilder.startIntSlider(Component.translatable("config.taczlabs.hud.crosshair_width"), HudConfig.arcCrosshairWidth.get(), 1, 10)
                .setDefaultValue(2).setSaveConsumer(HudConfig.arcCrosshairWidth::set).build());
        eachCrosshairProperties.add(entryBuilder.startSubCategory(Component.translatable("config.taczlabs.hud.crosshair.arc"),
                (List<AbstractConfigListEntry>) (List<?>) arcCrosshairProperties).setExpanded(false).build());

        hud.addEntry(entryBuilder.startSubCategory(Component.translatable("config.taczlabs.hud.crosshair.each_crosshair_prop"),
                        (List<AbstractConfigListEntry>) (List<?>) eachCrosshairProperties)
                .setTooltip(Component.translatable("config.taczlabs.hud.crosshair.each_crosshair_prop.desc"))
                .setExpanded(false)
                .build());
    }

    private static AbstractConfigListEntry<CrosshairType> buildWeaponSelector(
            ConfigEntryBuilder entryBuilder,
            String key,
            net.minecraftforge.common.ForgeConfigSpec.EnumValue<CrosshairType> configValue
    ) {
        return entryBuilder.startEnumSelector(
                        Component.translatable(key),
                        CrosshairType.class,
                        configValue.get())
                .setDefaultValue(configValue.getDefault())
                .setEnumNameProvider(value -> Component.translatable("config.taczlabs.hud.crosshair." + value.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(configValue::set)
                .build();
    }

    private static void updateColorFromARGB() {
        int argb = (HudConfig.A.get() & 0xFF) << 24 |
                (HudConfig.R.get() & 0xFF) << 16 |
                (HudConfig.G.get() & 0xFF) << 8 |
                (HudConfig.B.get() & 0xFF);
        HudConfig.color.set(argb);
    }
}
