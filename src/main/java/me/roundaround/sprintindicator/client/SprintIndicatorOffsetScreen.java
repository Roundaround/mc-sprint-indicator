package me.roundaround.sprintindicator.client;

import com.mojang.blaze3d.platform.InputConstants;
import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import me.roundaround.sprintindicator.roundalib.client.gui.screen.ConfigScreen;
import me.roundaround.sprintindicator.roundalib.client.gui.screen.PositionEditScreen;
import me.roundaround.sprintindicator.roundalib.client.gui.util.Alignment;
import me.roundaround.sprintindicator.roundalib.client.gui.util.GuiUtil;
import me.roundaround.sprintindicator.roundalib.client.gui.widget.config.SubScreenControl;
import me.roundaround.sprintindicator.roundalib.client.gui.widget.drawable.LabelWidget;
import me.roundaround.sprintindicator.roundalib.config.option.PositionConfigOption;
import me.roundaround.sprintindicator.roundalib.config.value.Position;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public final class SprintIndicatorOffsetScreen extends PositionEditScreen {
  private static final Identifier HOTBAR_SPRITE = Identifier.withDefaultNamespace("hud/hotbar");
  private static final Identifier HOTBAR_SELECTION_SPRITE = Identifier.withDefaultNamespace("hud/hotbar_selection");
  private static final int HOTBAR_WIDTH = 182;
  private static final int INDICATOR_SIZE = 18;

  private boolean dragging = false;
  private Position dragStartValue;
  private double dragStartMouseX;
  private double dragStartMouseY;

  private SprintIndicatorOffsetScreen(ConfigScreen parent, PositionConfigOption option) {
    super(Component.translatable("sprintindicator.offset.title"), parent, option);
  }

  public static SubScreenControl.SubScreenFactory<Position, PositionConfigOption> factory() {
    return SprintIndicatorOffsetScreen::new;
  }

  @Override
  public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    super.renderBackground(graphics, mouseX, mouseY, delta);

    int center = this.width / 2;
    int hotbarLeft = center - HOTBAR_WIDTH / 2;
    int hotbarTop = this.height - 22;

    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_SPRITE, hotbarLeft, hotbarTop, HOTBAR_WIDTH, 22);

    LocalPlayer player = this.minecraft.player;
    int selectedSlot = player != null ? player.getInventory().getSelectedSlot() : 0;
    graphics.blitSprite(
        RenderPipelines.GUI_TEXTURED,
        HOTBAR_SELECTION_SPRITE,
        hotbarLeft - 1 + selectedSlot * 20,
        hotbarTop - 1,
        24,
        23
    );

    if (player != null) {
      int seed = 1;
      for (int i = 0; i < 9; i++) {
        ItemStack stack = player.getInventory().getItem(i);
        if (stack.isEmpty()) {
          continue;
        }
        int x = center - 90 + i * 20 + 2;
        int y = this.height - 16 - 3;
        graphics.renderItem(player, stack, x, y, seed++);
        graphics.renderItemDecorations(this.font, stack, x, y);
      }
    }
  }

  @Override
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    super.render(graphics, mouseX, mouseY, delta);

    graphics.blitSprite(
        RenderPipelines.GUI_TEXTURED,
        this.previewSprite(),
        this.indicatorX(),
        this.indicatorY(),
        INDICATOR_SIZE,
        INDICATOR_SIZE
    );

    graphics.drawString(
        this.font,
        Component.literal(this.getValue().toString()),
        GuiUtil.PADDING,
        this.height - GuiUtil.PADDING - this.font.lineHeight,
        GuiUtil.LABEL_COLOR
    );
  }

  @Override
  public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
    if (super.mouseClicked(click, doubled)) {
      return true;
    }
    if (click.button() == InputConstants.MOUSE_BUTTON_LEFT && this.isInDraggableRegion(click.x(), click.y())) {
      this.dragging = true;
      this.dragStartValue = this.getValue();
      this.dragStartMouseX = click.x();
      this.dragStartMouseY = click.y();
      return true;
    }
    return false;
  }

  @Override
  public boolean mouseDragged(MouseButtonEvent click, double deltaX, double deltaY) {
    if (this.dragging && click.button() == InputConstants.MOUSE_BUTTON_LEFT) {
      int dx = (int) Math.round(click.x() - this.dragStartMouseX);
      int dy = (int) Math.round(click.y() - this.dragStartMouseY);
      this.setValue(new Position(this.dragStartValue.x() + dx, this.dragStartValue.y() + dy));
      return true;
    }
    return super.mouseDragged(click, deltaX, deltaY);
  }

  @Override
  public boolean mouseReleased(MouseButtonEvent click) {
    if (this.dragging && click.button() == InputConstants.MOUSE_BUTTON_LEFT) {
      this.dragging = false;
      return true;
    }
    return super.mouseReleased(click);
  }

  @Override
  protected void placeHelpLabel(LabelWidget helpLabel) {
    helpLabel.setAlignTextY(Alignment.START);
    super.placeHelpLabel(helpLabel);
  }

  private boolean isInDraggableRegion(double mouseX, double mouseY) {
    int x = this.indicatorX();
    int y = this.indicatorY();
    return mouseX >= x && mouseX < x + INDICATOR_SIZE && mouseY >= y && mouseY < y + INDICATOR_SIZE;
  }

  // Same placement as GuiMixin#afterRenderHotbar
  private int indicatorX() {
    Position offset = this.getValue();
    return (this.previewArm() == HumanoidArm.LEFT
        ? (this.width + HOTBAR_WIDTH) / 2 + 6
        : (this.width - HOTBAR_WIDTH) / 2 - INDICATOR_SIZE - 6) + offset.x();
  }

  private int indicatorY() {
    return this.height - 20 + this.getValue().y();
  }

  private HumanoidArm previewArm() {
    LocalPlayer player = this.minecraft.player;
    return (player != null ? player.getMainArm() : HumanoidArm.RIGHT).getOpposite();
  }

  private Identifier previewSprite() {
    SprintIndicatorConfig config = SprintIndicatorConfig.INSTANCE;
    Holder<MobEffect> effect = !config.sprintEnabled.getValue() && config.crouchEnabled.getValue()
        ? MobEffects.SLOWNESS
        : MobEffects.SPEED;
    return Gui.getMobEffectSprite(effect);
  }
}
