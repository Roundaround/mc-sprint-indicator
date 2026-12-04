package me.roundaround.sprintindicator.mixin;

import me.roundaround.gradle.api.annotation.MixinEnv;
import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import me.roundaround.sprintindicator.roundalib.config.value.Position;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.ColorHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@MixinEnv(MixinEnv.CLIENT)
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
  @Unique
  private static final float ARMED_ALPHA = 0.7f;

  @Final
  @Shadow
  private MinecraftClient client;

  @Shadow
  private PlayerEntity getCameraPlayer() {
    return null;
  }

  @Inject(method = "renderHotbar", at = @At(value = "TAIL"))
  private void afterRenderHotbar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
    if (!(this.getCameraPlayer() instanceof ClientPlayerEntity player)) {
      return;
    }

    SprintIndicatorConfig config = SprintIndicatorConfig.INSTANCE;
    boolean sprinting = config.sprintEnabled.getValue() && player.isSprinting();
    boolean armed = !sprinting && config.sprintEnabled.getValue() && config.sprintShowWhenActive.getValue() &&
                    player.input.playerInput.sprint();
    boolean crouching = config.crouchEnabled.getValue() && player.isInSneakingPose();
    if (!sprinting && !armed && !crouching) {
      return;
    }

    Arm arm = player.getMainArm().getOpposite();
    int scaledWidth = context.getScaledWindowWidth();
    int scaledHeight = context.getScaledWindowHeight();
    Position offset = config.offset.getValue();
    int x = (arm == Arm.LEFT ? (scaledWidth + 182) / 2 + 6 : (scaledWidth - 182) / 2 - 18 - 6) + offset.x();
    int y = scaledHeight - 20 + offset.y();
    Sprite sprite = this.client.getStatusEffectSpriteManager()
        .getSprite(crouching ? StatusEffects.SLOWNESS : StatusEffects.SPEED);
    int color = ColorHelper.getWhite(crouching || sprinting ? 1f : ARMED_ALPHA);
    context.drawSpriteStretched(RenderLayer::getGuiTextured, sprite, x, y, 18, 18, color);
  }

  @ModifyArg(
      method = "renderHotbar", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;" +
               "Lnet/minecraft/util/Identifier;IIII)V"
  ), index = 2, slice = @Slice(
      from = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/option/GameOptions;getAttackIndicator()" +
                   "Lnet/minecraft/client/option/SimpleOption;"
      ), to = @At(
      value = "TAIL"
  )
  )
  )
  private int modifyAttackIndicatorBackgroundX(int original) {
    return this.adjustAttackIndicatorX(original);
  }

  @ModifyArg(
      method = "renderHotbar", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;" +
               "Lnet/minecraft/util/Identifier;IIIIIIII)V"
  ), index = 6, slice = @Slice(
      from = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/option/GameOptions;getAttackIndicator()" +
                   "Lnet/minecraft/client/option/SimpleOption;"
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
    PlayerEntity player = this.getCameraPlayer();
    if (player == null) {
      return original;
    }
    return original + (player.getMainArm().getOpposite() == Arm.LEFT ? 24 : -24);
  }
}
