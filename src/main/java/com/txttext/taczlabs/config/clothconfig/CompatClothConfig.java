package com.txttext.taczlabs.config.clothconfig;

import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cloth Config tab for CrosshairBobbingMod, TaCZ Tweaks, gd656killicon, and UI mod compatibility.
 */
public final class CompatClothConfig {
    private CompatClothConfig() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void init(ConfigBuilder builder, ConfigEntryBuilder entryBuilder) {
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable("config.taczlabs.compat"));

        /* CrosshairBobbingMod */
        List<AbstractConfigListEntry<?>> xbobEntries = new ArrayList<>();
        xbobEntries.add(entryBuilder.startEnumSelector(
                        Component.translatable("config.taczlabs.compat.bobbing_mode"),
                        CompatConfig.BobbingFollowMode.class,
                        CompatConfig.bobbingFollowMode.get())
                .setDefaultValue(CompatConfig.BobbingFollowMode.TRANSLATE_ONLY)
                .setTooltip(Component.translatable("config.taczlabs.compat.bobbing_mode.desc"))
                .setEnumNameProvider(v -> Component.translatable("config.taczlabs.compat.bobbing_mode." + v.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(CompatConfig.bobbingFollowMode::set)
                .build());
        xbobEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.compat.bobbing_intensity"),
                        CompatConfig.bobbingFollowIntensity.get())
                .setDefaultValue(1.0)
                .setMin(0.0).setMax(2.0)
                .setSaveConsumer(CompatConfig.bobbingFollowIntensity::set)
                .build());
        xbobEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.compat.indicator_follow_bobbing"),
                        CompatConfig.indicatorFollowBobbing.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.compat.indicator_follow_bobbing.desc"))
                .setSaveConsumer(CompatConfig.indicatorFollowBobbing::set)
                .build());
        xbobEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.compat.indicator_bobbing_intensity"),
                        CompatConfig.indicatorBobbingIntensity.get())
                .setDefaultValue(1.0)
                .setMin(0.0).setMax(2.0)
                .setSaveConsumer(CompatConfig.indicatorBobbingIntensity::set)
                .build());
        xbobEntries.add(entryBuilder.startEnumSelector(
                        Component.translatable("config.taczlabs.compat.reload_behavior"),
                        CompatConfig.ReloadCrosshairBehavior.class,
                        CompatConfig.reloadCrosshairBehavior.get())
                .setDefaultValue(CompatConfig.ReloadCrosshairBehavior.HIDE)
                .setTooltip(Component.translatable("config.taczlabs.compat.reload_behavior.desc"))
                .setEnumNameProvider(v -> Component.translatable("config.taczlabs.compat.reload_behavior." + v.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(CompatConfig.reloadCrosshairBehavior::set)
                .build());

        category.addEntry(entryBuilder.startSubCategory(
                        Component.translatable("config.taczlabs.compat.xbob_group"),
                        (List<AbstractConfigListEntry>) (List<?>) xbobEntries)
                .setExpanded(true)
                .build());

        /* TaCZ Tweaks */
        List<AbstractConfigListEntry<?>> tweaksEntries = new ArrayList<>();
        tweaksEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.compat.respect_tacz_tweaks"),
                        CompatConfig.respectTaCZTweaksHideHitMarkers.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.compat.respect_tacz_tweaks.desc"))
                .setSaveConsumer(CompatConfig.respectTaCZTweaksHideHitMarkers::set)
                .build());

        category.addEntry(entryBuilder.startSubCategory(
                        Component.translatable("config.taczlabs.compat.tweaks_group"),
                        (List<AbstractConfigListEntry>) (List<?>) tweaksEntries)
                .setExpanded(true)
                .build());

        /* gd656killicon & Vanilla UI */
        List<AbstractConfigListEntry<?>> gdEntries = new ArrayList<>();
        gdEntries.add(entryBuilder.startEnumSelector(
                        Component.translatable("config.taczlabs.compat.kill_amount_policy"),
                        CompatConfig.KillAmountPolicy.class,
                        CompatConfig.taczKillAmountPolicy.get())
                .setDefaultValue(CompatConfig.KillAmountPolicy.AUTO_HIDE_WITH_GD656)
                .setTooltip(Component.translatable("config.taczlabs.compat.kill_amount_policy.desc"))
                .setEnumNameProvider(v -> Component.translatable("config.taczlabs.compat.kill_amount_policy." + v.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(CompatConfig.taczKillAmountPolicy::set)
                .build());
        gdEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.compat.gd656_cross_event"),
                        CompatConfig.gd656CrossEventKillIndicator.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.compat.gd656_cross_event.desc"))
                .setSaveConsumer(CompatConfig.gd656CrossEventKillIndicator::set)
                .build());
        gdEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.compat.gd656_only_gun"),
                        CompatConfig.gd656CrossEventOnlyWhenHoldingGun.get())
                .setDefaultValue(false)
                .setTooltip(Component.translatable("config.taczlabs.compat.gd656_only_gun.desc"))
                .setSaveConsumer(CompatConfig.gd656CrossEventOnlyWhenHoldingGun::set)
                .build());

        category.addEntry(entryBuilder.startSubCategory(
                        Component.translatable("config.taczlabs.compat.gd656_group"),
                        (List<AbstractConfigListEntry>) (List<?>) gdEntries)
                .setExpanded(true)
                .build());
    }
}
