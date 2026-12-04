package me.roundaround.sprintindicator.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.sprintindicator.client.SprintIndicatorConfigScreen;
import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import me.roundaround.trove.client.gui.widget.drawable.LabelWidget;
import me.roundaround.trove.config.option.ConfigOption;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.GameTestAssertionException;
import net.minecraft.locale.Language;

import java.util.List;

/**
 * Hover each option's label on the config screen and confirm its tooltip carries the option's description.
 */
@ClientGameTest
public class SprintIndicatorTooltipTest implements ClientTest {
  @Override
  public void runTest(ClientTestContext context) {
    context.setScreen(() -> new SprintIndicatorConfigScreen(null));
    context.assertScreen(SprintIndicatorConfigScreen.class);

    List<ConfigOption<?>> options = SprintIndicatorConfig.INSTANCE.getByGroupWithGuiControl()
        .values()
        .stream()
        .flatMap(List::stream)
        .toList();
    for (ConfigOption<?> option : options) {
      String key = option.getDefaultDescriptionKey();
      String description = context.computeOnClient((mc) -> Language.getInstance().getOrDefault(key));
      if (description.equals(key)) {
        throw new GameTestAssertionException("no description for " + option.getPath());
      }

      String label = option.getLabel().getString();
      LabelWidget widget = context.widgets(LabelWidget.class)
          .stream()
          .filter((candidate) -> candidate.getText().getString().equals(label))
          .findFirst()
          .orElseThrow(() -> new GameTestAssertionException("no label \"" + label + "\" on the config screen"));
      context.moveMouse(widget.getX() + 4, widget.getY() + widget.getHeight() / 2.0);
      List<String> tooltip = context.tooltip();
      if (!String.join(" ", tooltip).replaceAll("\\s+", " ").contains(description)) {
        throw new GameTestAssertionException(option.getPath() + " tooltip lacks its description: " + tooltip);
      }
    }

    context.returnToTitle();
  }
}
