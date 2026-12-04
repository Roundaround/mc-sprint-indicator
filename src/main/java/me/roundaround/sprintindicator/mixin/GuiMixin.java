package me.roundaround.sprintindicator.mixin;

import me.roundaround.gradle.api.annotation.MixinEnv;
import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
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
@Mixin(Gui.class)
public abstract class GuiMixin {
  @Final
  @Shadow
  private Minecraft minecraft;
  @Shadow
  private int screenWidth;
  @Shadow
  private int screenHeight;

  @Shadow
  private Player getCameraPlayer() {
    return null;
  }

  @Inject(method = "renderHotbar", at = @At(value = "TAIL"))
  private void afterRenderHotbar(float partialTick, GuiGraphics graphics, CallbackInfo ci) {
    if (!(this.getCameraPlayer() instanceof LocalPlayer player)) {
      return;
    }

    SprintIndicatorConfig config = SprintIndicatorConfig.INSTANCE;
    boolean sprinting = config.sprintEnabled && player.isSprinting();
    boolean armed = !sprinting && config.sprintEnabled && config.sprintShowWhenActive &&
                    this.minecraft.options.keySprint.isDown();
    boolean crouching = config.crouchEnabled && player.isCrouching();
    if (!sprinting && !armed && !crouching) {
      return;
    }

    HumanoidArm arm = player.getMainArm().getOpposite();
    int x = (arm == HumanoidArm.LEFT ? (this.screenWidth + 182) / 2 + 6 : (this.screenWidth - 182) / 2 - 18 - 6) +
            config.offsetX;
    int y = this.screenHeight - 20 + config.offsetY;

    TextureAtlasSprite sprite = this.minecraft.getMobEffectTextures()
        .get(crouching ? MobEffects.MOVEMENT_SLOWDOWN : MobEffects.MOVEMENT_SPEED);
    graphics.setColor(1f, 1f, 1f, crouching || sprinting ? 1f : 0.7f);
    graphics.blit(x, y, 0, 18, 18, sprite);
    graphics.setColor(1f, 1f, 1f, 1f);
  }

  @ModifyArg(
      method = "renderHotbar", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
  ), index = 1, slice = @Slice(
      from = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/Options;attackIndicator()Lnet/minecraft/client/OptionInstance;"
      ), to = @At(value = "TAIL")
  )
  )
  private int modifyAttackIndicatorBackgroundX(int original) {
    return this.adjustAttackIndicatorX(original);
  }

  @ModifyArg(
      method = "renderHotbar", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V"
  ), index = 5, slice = @Slice(
      from = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/Options;attackIndicator()Lnet/minecraft/client/OptionInstance;"
      ), to = @At(value = "TAIL")
  )
  )
  private int modifyAttackIndicatorForegroundX(int original) {
    return this.adjustAttackIndicatorX(original);
  }

  @Unique
  private int adjustAttackIndicatorX(int original) {
    SprintIndicatorConfig config = SprintIndicatorConfig.INSTANCE;
    if (!config.adjustAttackIndicator || !(config.sprintEnabled || config.crouchEnabled)) {
      return original;
    }
    Player player = this.getCameraPlayer();
    if (player == null) {
      return original;
    }
    return original + (player.getMainArm().getOpposite() == HumanoidArm.LEFT ? 24 : -24);
  }
}
