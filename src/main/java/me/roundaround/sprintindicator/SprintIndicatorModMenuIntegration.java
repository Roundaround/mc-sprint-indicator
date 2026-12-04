package me.roundaround.sprintindicator;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.roundaround.gradle.api.annotation.Entrypoint;
import me.roundaround.sprintindicator.client.SprintIndicatorClothScreen;
import net.fabricmc.loader.api.FabricLoader;

@Entrypoint(Entrypoint.MOD_MENU)
public final class SprintIndicatorModMenuIntegration implements ModMenuApi {
  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    // method ref links only when taken, so Cloth stays optional
    return FabricLoader.getInstance().isModLoaded("cloth-config") ? SprintIndicatorClothScreen::create : (parent) -> null;
  }
}
