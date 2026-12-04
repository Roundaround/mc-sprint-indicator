package me.roundaround.sprintindicator;

import me.roundaround.gradle.api.annotation.Entrypoint;
import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import net.fabricmc.api.ClientModInitializer;

@Entrypoint(Entrypoint.CLIENT)
public final class SprintIndicatorMod implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    SprintIndicatorConfig.INSTANCE.init();
  }
}
