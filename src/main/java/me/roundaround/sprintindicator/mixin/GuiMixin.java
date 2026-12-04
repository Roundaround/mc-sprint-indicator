package me.roundaround.sprintindicator.mixin;

import me.roundaround.gradle.api.annotation.MixinEnv;
import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import me.roundaround.sprintindicator.roundalib.config.value.Position;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@MixinEnv(MixinEnv.CLIENT)
@Mixin(Gui.class)
public abstract class GuiMixin {
  @Unique
  private static final float ARMED_ALPHA = 0.7f;

  @Shadow
  private Player getCameraPlayer() {
    return null;
  }

  @Inject(method = "renderItemHotbar", at = @At(value = "TAIL"))
  private void afterRenderHotbar(GuiGraphics context, DeltaTracker tickCounter, CallbackInfo ci) {
    if (!(this.getCameraPlayer() instanceof LocalPlayer player)) {
      return;
    }

    SprintIndicatorConfig config = SprintIndicatorConfig.INSTANCE;
    boolean sprinting = config.sprintEnabled.getValue() && player.isSprinting();
    boolean armed = !sprinting && config.sprintEnabled.getValue() && config.sprintShowWhenActive.getValue() &&
                    player.input.keyPresses.sprint();
    boolean crouching = config.crouchEnabled.getValue() && player.isCrouching();
    if (!sprinting && !armed && !crouching) {
      return;
    }

    HumanoidArm arm = player.getMainArm().getOpposite();
    int scaledWidth = context.guiWidth();
    int scaledHeight = context.guiHeight();
    Position offset = config.offset.getValue();
    int x = (arm == HumanoidArm.LEFT ? (scaledWidth + 182) / 2 + 6 : (scaledWidth - 182) / 2 - 18 - 6) + offset.x();
    int y = scaledHeight - 20 + offset.y();
    Identifier texture = Gui.getMobEffectSprite(crouching ? MobEffects.SLOWNESS : MobEffects.SPEED);
    float alpha = crouching || sprinting ? 1f : ARMED_ALPHA;
    context.blitSprite(RenderPipelines.GUI_TEXTURED, texture, x, y, 18, 18, alpha);
  }

  @ModifyArg(
      method = "renderItemHotbar", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite" +
               "(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
  ), index = 2, slice = @Slice(
      from = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/Options;attackIndicator()Lnet/minecraft/client/OptionInstance;"
      ), to = @At(
      value = "TAIL"
  )
  )
  )
  private int modifyAttackIndicatorBackgroundX(int original) {
    return this.adjustAttackIndicatorX(original);
  }

  @ModifyArg(
      method = "renderItemHotbar", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite" +
               "(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
  ), index = 6, slice = @Slice(
      from = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/Options;attackIndicator()Lnet/minecraft/client/OptionInstance;"
      ), to = @At(
      value = "TAIL"
  )
  )
  )
  private int modifyAttackIndicatorForegroundX(int original) {
    return this.adjustAttackIndicatorX(original);
  }

  @Unique
  private int adjustAttackIndicatorX(int original) {
    SprintIndicatorConfig config = SprintIndicatorConfig.INSTANCE;
    if (!config.adjustAttackIndicator.getValue() ||
        !(config.sprintEnabled.getValue() || config.crouchEnabled.getValue())) {
      return original;
    }
    Player player = this.getCameraPlayer();
    if (player == null) {
      return original;
    }
    return original + (player.getMainArm().getOpposite() == HumanoidArm.LEFT ? 24 : -24);
  }
}
