package me.roundaround.sprintindicator.client;

import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import me.roundaround.sprintindicator.roundalib.client.gui.screen.ConfigScreen;
import me.roundaround.sprintindicator.roundalib.client.gui.widget.config.ControlRegistry;
import me.roundaround.sprintindicator.roundalib.client.gui.widget.config.SubScreenControl;
import me.roundaround.sprintindicator.roundalib.config.option.PositionConfigOption;
import net.minecraft.client.gui.screens.Screen;

public final class SprintIndicatorConfigScreen extends ConfigScreen {
  static {
    try {
      ControlRegistry.register(
          PositionConfigOption.class,
          (client, option, width, height) -> new SubScreenControl<>(
              client,
              option,
              width,
              height,
              SubScreenControl.getValueDisplayMessageFactory(),
              SprintIndicatorOffsetScreen.factory()
          )
      );
    } catch (ControlRegistry.RegistrationException ignored) {
    }
  }

  public SprintIndicatorConfigScreen(Screen parent) {
    super(parent, "sprintindicator", SprintIndicatorConfig.INSTANCE);
  }
}
