package com.txttext.taczlabs.config.clothconfig;

import com.txttext.taczlabs.config.fileconfig.IndicatorConfig;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cloth Config tab for enhanced Hit Indicator, Rainbow Six Siege style Kill Indicator,
 * and ADS true optical sight center tracking.
 */
public final class IndicatorClothConfig {
    private IndicatorClothConfig() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void init(ConfigBuilder builder, ConfigEntryBuilder entryBuilder) {
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable("config.taczlabs.indicator"));

        category.addEntry(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.indicator.enable"),
                        IndicatorConfig.enableCustomIndicator.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.indicator.enable.desc"))
                .setSaveConsumer(IndicatorConfig.enableCustomIndicator::set)
                .build());

        /* ADS True Sight Center Tracking */
        List<AbstractConfigListEntry<?>> adsEntries = new ArrayList<>();
        adsEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.indicator.ads_track_sight"),
                        IndicatorConfig.adsTrackTrueSight.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.indicator.ads_track_sight.desc"))
                .setSaveConsumer(IndicatorConfig.adsTrackTrueSight::set)
                .build());
        adsEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.ads_follow_strength"),
                        IndicatorConfig.adsSightFollowStrength.get())
                .setDefaultValue(1.0)
                .setMin(0.0).setMax(1.5)
                .setTooltip(Component.translatable("config.taczlabs.indicator.ads_follow_strength.desc"))
                .setSaveConsumer(IndicatorConfig.adsSightFollowStrength::set)
                .build());
        adsEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.ads_projection_dist"),
                        IndicatorConfig.adsSightProjectionDistance.get())
                .setDefaultValue(0.85)
                .setMin(0.25).setMax(5.0)
                .setTooltip(Component.translatable("config.taczlabs.indicator.ads_projection_dist.desc"))
                .setSaveConsumer(IndicatorConfig.adsSightProjectionDistance::set)
                .build());

        category.addEntry(entryBuilder.startSubCategory(
                        Component.translatable("config.taczlabs.indicator.ads_group"),
                        (List<AbstractConfigListEntry>) (List<?>) adsEntries)
                .setExpanded(true)
                .build());

        /* R6S Kill Indicator settings */
        List<AbstractConfigListEntry<?>> killEntries = new ArrayList<>();
        killEntries.add(entryBuilder.startEnumSelector(
                        Component.translatable("config.taczlabs.indicator.kill_style"),
                        IndicatorConfig.KillIndicatorStyle.class,
                        IndicatorConfig.killStyle.get())
                .setDefaultValue(IndicatorConfig.KillIndicatorStyle.R6S_ENHANCED_HEADSHOT)
                .setTooltip(Component.translatable("config.taczlabs.indicator.kill_style.desc"))
                .setEnumNameProvider(v -> Component.translatable("config.taczlabs.indicator.kill_style." + v.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(IndicatorConfig.killStyle::set)
                .build());
        killEntries.add(entryBuilder.startEnumSelector(
                        Component.translatable("config.taczlabs.indicator.kill_anim_direction"),
                        IndicatorConfig.KillAnimDirection.class,
                        IndicatorConfig.killAnimDirection.get())
                .setDefaultValue(IndicatorConfig.KillAnimDirection.CONVERGE_INWARD)
                .setTooltip(Component.translatable("config.taczlabs.indicator.kill_anim_direction.desc"))
                .setEnumNameProvider(v -> Component.translatable("config.taczlabs.indicator.kill_anim_direction." + v.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(IndicatorConfig.killAnimDirection::set)
                .build());
        killEntries.add(entryBuilder.startIntSlider(
                        Component.translatable("config.taczlabs.indicator.kill_converge_duration_ms"),
                        IndicatorConfig.killConvergeDurationMs.get(), 40, 350)
                .setDefaultValue(135)
                .setTooltip(Component.translatable("config.taczlabs.indicator.kill_converge_duration_ms.desc"))
                .setSaveConsumer(IndicatorConfig.killConvergeDurationMs::set)
                .build());
        killEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.kill_converge_dist"),
                        IndicatorConfig.killConvergeDistance.get())
                .setDefaultValue(9.0)
                .setMin(1.0).setMax(24.0)
                .setTooltip(Component.translatable("config.taczlabs.indicator.kill_converge_dist.desc"))
                .setSaveConsumer(IndicatorConfig.killConvergeDistance::set)
                .build());
        killEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.kill_edge_softness"),
                        IndicatorConfig.killEdgeSoftness.get())
                .setDefaultValue(1.15)
                .setMin(0.0).setMax(3.5)
                .setTooltip(Component.translatable("config.taczlabs.indicator.kill_edge_softness.desc"))
                .setSaveConsumer(IndicatorConfig.killEdgeSoftness::set)
                .build());
        killEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.indicator.kill_sharp_tips"),
                        IndicatorConfig.killSharpTips.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.indicator.kill_sharp_tips.desc"))
                .setSaveConsumer(IndicatorConfig.killSharpTips::set)
                .build());
        killEntries.add(entryBuilder.startAlphaColorField(
                        Component.translatable("config.taczlabs.indicator.kill_color"),
                        IndicatorConfig.killColor.get())
                .setDefaultValue(0xFFEA2020)
                .setSaveConsumer(IndicatorConfig.killColor::set)
                .build());
        killEntries.add(entryBuilder.startAlphaColorField(
                        Component.translatable("config.taczlabs.indicator.headshot_kill_color"),
                        IndicatorConfig.headshotKillColor.get())
                .setDefaultValue(0xFFFF2438)
                .setSaveConsumer(IndicatorConfig.headshotKillColor::set)
                .build());
        killEntries.add(entryBuilder.startIntSlider(
                        Component.translatable("config.taczlabs.indicator.kill_duration_ms"),
                        IndicatorConfig.killDurationMs.get(), 150, 1000)
                .setDefaultValue(420)
                .setSaveConsumer(IndicatorConfig.killDurationMs::set)
                .build());
        killEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.kill_arm_length"),
                        IndicatorConfig.killArmLength.get())
                .setDefaultValue(8.5)
                .setMin(3.0).setMax(18.0)
                .setSaveConsumer(IndicatorConfig.killArmLength::set)
                .build());
        killEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.kill_thickness"),
                        IndicatorConfig.killThickness.get())
                .setDefaultValue(2.0)
                .setMin(0.8).setMax(5.0)
                .setSaveConsumer(IndicatorConfig.killThickness::set)
                .build());
        killEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.kill_inner_gap"),
                        IndicatorConfig.killInnerGap.get())
                .setDefaultValue(1.8)
                .setMin(0.0).setMax(10.0)
                .setSaveConsumer(IndicatorConfig.killInnerGap::set)
                .build());
        killEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.kill_ads_scale"),
                        IndicatorConfig.killAdsScale.get())
                .setDefaultValue(0.92)
                .setMin(0.5).setMax(1.5)
                .setSaveConsumer(IndicatorConfig.killAdsScale::set)
                .build());
        killEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.indicator.kill_impact_echo"),
                        IndicatorConfig.killImpactEcho.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.indicator.kill_impact_echo.desc"))
                .setSaveConsumer(IndicatorConfig.killImpactEcho::set)
                .build());
        killEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.indicator.kill_outline"),
                        IndicatorConfig.killOutlineEnabled.get())
                .setDefaultValue(true)
                .setSaveConsumer(IndicatorConfig.killOutlineEnabled::set)
                .build());
        killEntries.add(entryBuilder.startIntSlider(
                        Component.translatable("config.taczlabs.indicator.kill_outline_alpha"),
                        IndicatorConfig.killOutlineAlpha.get(), 0, 255)
                .setDefaultValue(175)
                .setSaveConsumer(IndicatorConfig.killOutlineAlpha::set)
                .build());
        killEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.indicator.kill_overrides_hit"),
                        IndicatorConfig.killOverridesHit.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.indicator.kill_overrides_hit.desc"))
                .setSaveConsumer(IndicatorConfig.killOverridesHit::set)
                .build());

        category.addEntry(entryBuilder.startSubCategory(
                        Component.translatable("config.taczlabs.indicator.kill_group"),
                        (List<AbstractConfigListEntry>) (List<?>) killEntries)
                .setExpanded(true)
                .build());

        /* Enhanced Hit Indicator settings */
        List<AbstractConfigListEntry<?>> hitEntries = new ArrayList<>();
        hitEntries.add(entryBuilder.startAlphaColorField(
                        Component.translatable("config.taczlabs.indicator.hit_color"),
                        IndicatorConfig.hitColor.get())
                .setDefaultValue(0xF2FFFFFF)
                .setSaveConsumer(IndicatorConfig.hitColor::set)
                .build());
        hitEntries.add(entryBuilder.startAlphaColorField(
                        Component.translatable("config.taczlabs.indicator.headshot_hit_color"),
                        IndicatorConfig.headshotHitColor.get())
                .setDefaultValue(0xFFFFA826)
                .setSaveConsumer(IndicatorConfig.headshotHitColor::set)
                .build());
        hitEntries.add(entryBuilder.startIntSlider(
                        Component.translatable("config.taczlabs.indicator.hit_duration_ms"),
                        IndicatorConfig.hitDurationMs.get(), 100, 800)
                .setDefaultValue(260)
                .setSaveConsumer(IndicatorConfig.hitDurationMs::set)
                .build());
        hitEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.hit_arm_length"),
                        IndicatorConfig.hitArmLength.get())
                .setDefaultValue(5.0)
                .setMin(2.0).setMax(14.0)
                .setSaveConsumer(IndicatorConfig.hitArmLength::set)
                .build());
        hitEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.hit_thickness"),
                        IndicatorConfig.hitThickness.get())
                .setDefaultValue(1.25)
                .setMin(0.5).setMax(4.0)
                .setSaveConsumer(IndicatorConfig.hitThickness::set)
                .build());
        hitEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.hit_base_gap"),
                        IndicatorConfig.hitBaseGap.get())
                .setDefaultValue(3.0)
                .setMin(0.5).setMax(16.0)
                .setSaveConsumer(IndicatorConfig.hitBaseGap::set)
                .build());
        hitEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.indicator.hit_adapt_crosshair"),
                        IndicatorConfig.hitAdaptToCrosshair.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("config.taczlabs.indicator.hit_adapt_crosshair.desc"))
                .setSaveConsumer(IndicatorConfig.hitAdaptToCrosshair::set)
                .build());
        hitEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.hit_adapt_ratio"),
                        IndicatorConfig.hitCrosshairAdaptRatio.get())
                .setDefaultValue(0.35)
                .setMin(0.0).setMax(1.0)
                .setSaveConsumer(IndicatorConfig.hitCrosshairAdaptRatio::set)
                .build());
        hitEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.hit_ads_scale"),
                        IndicatorConfig.hitAdsScale.get())
                .setDefaultValue(0.85)
                .setMin(0.4).setMax(1.5)
                .setSaveConsumer(IndicatorConfig.hitAdsScale::set)
                .build());
        hitEntries.add(entryBuilder.startDoubleField(
                        Component.translatable("config.taczlabs.indicator.hit_punch"),
                        IndicatorConfig.hitPunchAmount.get())
                .setDefaultValue(2.6)
                .setMin(0.0).setMax(8.0)
                .setSaveConsumer(IndicatorConfig.hitPunchAmount::set)
                .build());
        hitEntries.add(entryBuilder.startBooleanToggle(
                        Component.translatable("config.taczlabs.indicator.hit_outline"),
                        IndicatorConfig.hitOutlineEnabled.get())
                .setDefaultValue(true)
                .setSaveConsumer(IndicatorConfig.hitOutlineEnabled::set)
                .build());
        hitEntries.add(entryBuilder.startIntSlider(
                        Component.translatable("config.taczlabs.indicator.hit_outline_alpha"),
                        IndicatorConfig.hitOutlineAlpha.get(), 0, 255)
                .setDefaultValue(155)
                .setSaveConsumer(IndicatorConfig.hitOutlineAlpha::set)
                .build());

        category.addEntry(entryBuilder.startSubCategory(
                        Component.translatable("config.taczlabs.indicator.hit_group"),
                        (List<AbstractConfigListEntry>) (List<?>) hitEntries)
                .setExpanded(true)
                .build());
    }
}
