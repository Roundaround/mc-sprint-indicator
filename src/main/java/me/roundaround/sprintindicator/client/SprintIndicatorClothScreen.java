package me.roundaround.sprintindicator.client;

import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

public final class SprintIndicatorClothScreen {
  private SprintIndicatorClothScreen() {
  }

  public static Screen create(Screen parent) {
    SprintIndicatorConfig config = SprintIndicatorConfig.INSTANCE;
    ConfigBuilder builder = ConfigBuilder.create()
        .setParentScreen(parent)
        .setTitle(text("sprintindicator.config.title"))
        .setSavingRunnable(config::save);
    ConfigEntryBuilder entries = builder.entryBuilder();
    ConfigCategory general = builder.getOrCreateCategory(text("sprintindicator.config.title"));

    general.addEntry(entries.startBooleanToggle(text("sprintindicator.sprintEnabled.label"), config.sprintEnabled)
        .setDefaultValue(true)
        .setTooltip(text("sprintindicator.sprintEnabled.tooltip"))
        .setSaveConsumer((value) -> config.sprintEnabled = value)
        .build());
    general.addEntry(entries.startBooleanToggle(
            text("sprintindicator.sprintShowWhenActive.label"),
            config.sprintShowWhenActive
        )
        .setDefaultValue(false)
        .setTooltip(text("sprintindicator.sprintShowWhenActive.tooltip"))
        .setSaveConsumer((value) -> config.sprintShowWhenActive = value)
        .build());
    general.addEntry(entries.startBooleanToggle(text("sprintindicator.crouchEnabled.label"), config.crouchEnabled)
        .setDefaultValue(true)
        .setTooltip(text("sprintindicator.crouchEnabled.tooltip"))
        .setSaveConsumer((value) -> config.crouchEnabled = value)
        .build());
    general.addEntry(entries.startIntField(text("sprintindicator.offset.x.label"), config.offsetX)
        .setDefaultValue(0)
        .setTooltip(text("sprintindicator.offset.x.tooltip"))
        .setSaveConsumer((value) -> config.offsetX = value)
        .build());
    general.addEntry(entries.startIntField(text("sprintindicator.offset.y.label"), config.offsetY)
        .setDefaultValue(0)
        .setTooltip(text("sprintindicator.offset.y.tooltip"))
        .setSaveConsumer((value) -> config.offsetY = value)
        .build());
    general.addEntry(entries.startBooleanToggle(
            text("sprintindicator.adjustAttackIndicator.label"),
            config.adjustAttackIndicator
        )
        .setDefaultValue(true)
        .setTooltip(text("sprintindicator.adjustAttackIndicator.tooltip"))
        .setSaveConsumer((value) -> config.adjustAttackIndicator = value)
        .build());

    return builder.build();
  }

  private static Component text(String key) {
    return new TranslatableComponent(key);
  }
}
