package me.roundaround.sprintindicator.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import me.roundaround.gradle.api.annotation.MixinEnv;
import me.roundaround.sprintindicator.config.SprintIndicatorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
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
public abstract class GuiMixin extends GuiComponent {
  @Final
  @Shadow
  protected Minecraft minecraft;
  @Shadow
  protected int screenWidth;
  @Shadow
  protected int screenHeight;

  @Shadow
  private Player getCameraPlayer() {
    return null;
  }

  @Inject(method = "renderHotbar", at = @At(value = "TAIL"))
  private void afterRenderHotbar(float partialTick, PoseStack poseStack, CallbackInfo ci) {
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
    RenderSystem.setShaderColor(1f, 1f, 1f, crouching || sprinting ? 1f : 0.7f);
    RenderSystem.setShader(GameRenderer::getPositionTexShader);
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    RenderSystem.setShaderTexture(0, sprite.atlas().location());
    GuiComponent.blit(poseStack, x, y, this.getBlitOffset(), 18, 18, sprite);
    RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
  }

  @ModifyArg(
      method = "renderHotbar", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/Gui;blit(Lcom/mojang/blaze3d/vertex/PoseStack;IIIIII)V"
  ), index = 1, slice = @Slice(
      from = @At(
          value = "FIELD",
          target = "Lnet/minecraft/client/Options;attackIndicator:Lnet/minecraft/client/AttackIndicatorStatus;"
      ), to = @At(value = "TAIL")
  )
  )
  private int modifyAttackIndicatorX(int original) {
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
