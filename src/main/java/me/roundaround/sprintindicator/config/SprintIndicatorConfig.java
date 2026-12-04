package me.roundaround.sprintindicator.config;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class SprintIndicatorConfig {
  public static final SprintIndicatorConfig INSTANCE = new SprintIndicatorConfig();
  private static final Logger LOGGER = LoggerFactory.getLogger("sprintindicator");
  private static final int CONFIG_VERSION = 1;

  public boolean sprintEnabled = true;
  public boolean sprintShowWhenActive = false;
  public boolean crouchEnabled = true;
  public int offsetX = 0;
  public int offsetY = 0;
  public boolean adjustAttackIndicator = true;

  private final Path path = FabricLoader.getInstance().getConfigDir().resolve("sprintindicator.toml");

  private SprintIndicatorConfig() {
  }

  public void load() {
    if (!Files.exists(this.path)) {
      this.save();
      return;
    }
    try {
      for (String raw : Files.readAllLines(this.path)) {
        String line = raw.strip();
        int eq = line.indexOf('=');
        if (line.isEmpty() || line.startsWith("#") || eq < 0) {
          continue;
        }
        String value = line.substring(eq + 1).strip();
        switch (line.substring(0, eq).strip()) {
          case "sprintEnabled" -> this.sprintEnabled = Boolean.parseBoolean(value);
          case "sprintShowWhenActive" -> this.sprintShowWhenActive = Boolean.parseBoolean(value);
          case "crouchEnabled" -> this.crouchEnabled = Boolean.parseBoolean(value);
          case "adjustAttackIndicator" -> this.adjustAttackIndicator = Boolean.parseBoolean(value);
          case "offset" -> this.readOffset(value);
          default -> {
          }
        }
      }
    } catch (IOException | RuntimeException e) {
      LOGGER.warn("Could not read {}, using defaults", this.path, e);
    }
  }

  public void save() {
    List<String> lines = List.of(
        "# Config version is auto-generated",
        "# DO NOT CHANGE",
        "configVersion = " + CONFIG_VERSION,
        "# Whether to show an icon when sprinting.",
        "sprintEnabled = " + this.sprintEnabled,
        "# Whether to also show the sprint icon (dimmed) while the sprint key is held or toggled on but you aren't sprinting.",
        "sprintShowWhenActive = " + this.sprintShowWhenActive,
        "# Whether to show an icon when crouching.",
        "crouchEnabled = " + this.crouchEnabled,
        "# An x,y pixel offset for rendering the icons.",
        "offset = [" + this.offsetX + ", " + this.offsetY + "]",
        "# Whether to shift the attack indicator to put the sprint/crouch icons closer to the hotbar.",
        "adjustAttackIndicator = " + this.adjustAttackIndicator
    );
    try {
      Files.createDirectories(this.path.getParent());
      Files.write(this.path, lines);
    } catch (IOException e) {
      LOGGER.warn("Could not write {}", this.path, e);
    }
  }

  // also accepts the older (x,y) string form
  private void readOffset(String value) {
    String[] parts = value.replaceAll("[\\[\\]()\\s]", "").split(",");
    if (parts.length == 2) {
      this.offsetX = Integer.parseInt(parts[0]);
      this.offsetY = Integer.parseInt(parts[1]);
    }
  }
}
