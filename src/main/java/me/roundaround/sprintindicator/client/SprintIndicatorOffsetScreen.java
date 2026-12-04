package me.roundaround.sprintindicator.client;

import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import me.roundaround.sprintindicator.roundalib.client.gui.screen.ConfigScreen;
import me.roundaround.sprintindicator.roundalib.client.gui.screen.PositionEditScreen;
import me.roundaround.sprintindicator.roundalib.client.gui.util.Alignment;
import me.roundaround.sprintindicator.roundalib.client.gui.util.GuiUtil;
import me.roundaround.sprintindicator.roundalib.client.gui.widget.config.SubScreenControl;
import me.roundaround.sprintindicator.roundalib.client.gui.widget.drawable.LabelWidget;
import me.roundaround.sprintindicator.roundalib.config.option.PositionConfigOption;
import me.roundaround.sprintindicator.roundalib.config.value.Position;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class SprintIndicatorOffsetScreen extends PositionEditScreen {
  private static final Identifier HOTBAR_SPRITE = Identifier.ofVanilla("hud/hotbar");
  private static final Identifier HOTBAR_SELECTION_SPRITE = Identifier.ofVanilla("hud/hotbar_selection");
  private static final int HOTBAR_WIDTH = 182;
  private static final int INDICATOR_SIZE = 18;

  private boolean dragging = false;
  private Position dragStartValue;
  private double dragStartMouseX;
  private double dragStartMouseY;

  private SprintIndicatorOffsetScreen(ConfigScreen parent, PositionConfigOption option) {
    super(Text.translatable("sprintindicator.offset.title"), parent, option);
  }

  public static SubScreenControl.SubScreenFactory<Position, PositionConfigOption> factory() {
    return SprintIndicatorOffsetScreen::new;
  }

  @Override
  public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    super.renderBackground(context, mouseX, mouseY, delta);

    int center = this.width / 2;
    int hotbarLeft = center - HOTBAR_WIDTH / 2;
    int hotbarTop = this.height - 22;

    context.drawGuiTexture(RenderLayer::getGuiTextured, HOTBAR_SPRITE, hotbarLeft, hotbarTop, HOTBAR_WIDTH, 22);

    ClientPlayerEntity player = this.client.player;
    int selectedSlot = player != null ? player.getInventory().getSelectedSlot() : 0;
    context.drawGuiTexture(
        RenderLayer::getGuiTextured,
        HOTBAR_SELECTION_SPRITE,
        hotbarLeft - 1 + selectedSlot * 20,
        hotbarTop - 1,
        24,
        23
    );

    if (player != null) {
      int seed = 1;
      for (int i = 0; i < 9; i++) {
        ItemStack stack = player.getInventory().getStack(i);
        if (stack.isEmpty()) {
          continue;
        }
        int x = center - 90 + i * 20 + 2;
        int y = this.height - 16 - 3;
        context.drawItem(player, stack, x, y, seed++);
        context.drawStackOverlay(this.textRenderer, stack, x, y);
      }
    }
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    super.render(context, mouseX, mouseY, delta);

    context.drawSpriteStretched(
        RenderLayer::getGuiTextured,
        this.previewSprite(),
        this.indicatorX(),
        this.indicatorY(),
        INDICATOR_SIZE,
        INDICATOR_SIZE
    );

    context.drawTextWithShadow(
        this.textRenderer,
        Text.literal(this.getValue().toString()),
        GuiUtil.PADDING,
        this.height - GuiUtil.PADDING - this.textRenderer.fontHeight,
        GuiUtil.LABEL_COLOR
    );
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (super.mouseClicked(mouseX, mouseY, button)) {
      return true;
    }
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.isInDraggableRegion(mouseX, mouseY)) {
      this.dragging = true;
      this.dragStartValue = this.getValue();
      this.dragStartMouseX = mouseX;
      this.dragStartMouseY = mouseY;
      return true;
    }
    return false;
  }

  @Override
  public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
    if (this.dragging && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      int dx = (int) Math.round(mouseX - this.dragStartMouseX);
      int dy = (int) Math.round(mouseY - this.dragStartMouseY);
      this.setValue(new Position(this.dragStartValue.x() + dx, this.dragStartValue.y() + dy));
      return true;
    }
    return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int button) {
    if (this.dragging && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      this.dragging = false;
      return true;
    }
    return super.mouseReleased(mouseX, mouseY, button);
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

  // Same placement as InGameHudMixin#afterRenderHotbar
  private int indicatorX() {
    Position offset = this.getValue();
    return (this.previewArm() == Arm.LEFT
        ? (this.width + HOTBAR_WIDTH) / 2 + 6
        : (this.width - HOTBAR_WIDTH) / 2 - INDICATOR_SIZE - 6) + offset.x();
  }

  private int indicatorY() {
    return this.height - 20 + this.getValue().y();
  }

  private Arm previewArm() {
    ClientPlayerEntity player = this.client.player;
    return (player != null ? player.getMainArm() : Arm.RIGHT).getOpposite();
  }

  private Sprite previewSprite() {
    SprintIndicatorConfig config = SprintIndicatorConfig.INSTANCE;
    RegistryEntry<StatusEffect> effect = !config.sprintEnabled.getValue() && config.crouchEnabled.getValue()
        ? StatusEffects.SLOWNESS
        : StatusEffects.SPEED;
    return this.client.getStatusEffectSpriteManager().getSprite(effect);
  }
}
