package me.g255.arc.client.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.module.ColorHelper3;

@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
   @Unique
   private static final int w = new Color(0, 0, 0, 255).getRGB();
   @Unique
   private static final Identifier b = Identifier.of("arc", "textures/logo.png");
   /** logo.png 的真实尺寸：drawTexture 的纹理尺寸参数必须和它一致，否则采样区域会算错 */
   @Unique
   private static final int LOGO_WIDTH = 1057;
   @Unique
   private static final int LOGO_HEIGHT = 384;
   @Final
   @Shadow
   private boolean reloading;
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   private float progress;
   @Shadow
   private long reloadCompleteTime = -1L;
   @Shadow
   private long reloadStartTime = -1L;
   @Final
   @Shadow
   private ResourceReload reload;
   @Final
   @Shadow
   private Consumer exceptionHandler;

   @Shadow
   private static int withAlpha(int widget153, int widget154) {
      return widget153 & 16777215 | widget154 << 24;
   }

   @Shadow
   protected abstract void renderProgressBar(DrawContext widget155, int widget156, int widget157, int widget158, int widget159, float widget160);

   @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"), cancellable = true)
   public void render(DrawContext context, int widget161, int widget162, float widget163, CallbackInfo callbackInfo) {
      callbackInfo.cancel();
      this.renderCustom(context, widget161, widget162, widget163);
   }

   @Unique
   public void renderCustom(DrawContext context, int widget164, int widget165, float widget166) {
      int widget167 = context.getScaledWindowWidth();
      int widget168 = context.getScaledWindowHeight();
      long widget169 = Util.getMeasuringTimeMs();
      if (this.reloading && this.reloadStartTime == -1L) {
         this.reloadStartTime = widget169;
      }

      float widget170 = this.reloadCompleteTime > -1L ? (float)(widget169 - this.reloadCompleteTime) / 1000.0F : -1.0F;
      float widget171 = this.reloadStartTime > -1L ? (float)(widget169 - this.reloadStartTime) / 500.0F : -1.0F;
      float shader39;
      if (widget170 >= 1.0F) {
         if (this.client.currentScreen != null) {
            this.client.currentScreen.render(context, 0, 0, widget166);
         }

         int widget172 = MathHelper.ceil((1.0F - MathHelper.clamp(widget170 - 1.0F, 0.0F, 1.0F)) * 255.0F);
         context.fill(RenderLayer.getGuiOverlay(), 0, 0, widget167, widget168, withAlpha(w, widget172));
         shader39 = 1.0F - MathHelper.clamp(widget170 - 1.0F, 0.0F, 1.0F);
      } else if (this.reloading) {
         if (this.client.currentScreen != null && widget171 < 1.0F) {
            this.client.currentScreen.render(context, widget164, widget165, widget166);
         }

         int color78 = MathHelper.ceil(MathHelper.clamp(widget171, 0.15, 1.0) * 255.0);
         context.fill(RenderLayer.getGuiOverlay(), 0, 0, widget167, widget168, withAlpha(w, color78));
         shader39 = MathHelper.clamp(widget171, 0.0F, 1.0F);
      } else {
         int color79 = w;
         float color80 = (color79 >> 16 & 0xFF) / 255.0F;
         float color81 = (color79 >> 8 & 0xFF) / 255.0F;
         float color82 = (color79 & 0xFF) / 255.0F;
         GlStateManager._clearColor(color80, color81, color82, 1.0F);
         GlStateManager._clear(16384, MinecraftClient.IS_SYSTEM_MAC);
         shader39 = 1.0F;
      }

      int texture23 = (int)(context.getScaledWindowWidth() * 0.5);
      int shader40 = (int)(context.getScaledWindowHeight() * 0.5);
      double shader41 = Math.min(context.getScaledWindowWidth() * 0.75, context.getScaledWindowHeight()) * 0.25;
      int shader42 = (int)(shader41 * 0.5);
      // 按真实宽高比放大，避免把 2.75 的 logo 压成 2.5
      int shader43 = (int)(shader41 * LOGO_WIDTH / LOGO_HEIGHT);
      float shader44 = this.reload.getProgress();
      this.progress = MathHelper.clamp(this.progress * 0.95F + shader44 * 0.050000012F, 0.0F, 1.0F);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      context.setShaderColor(0.4F, 0.4F, 0.4F, shader39);
      context.drawTexture(b, texture23 - shader43 / 2, shader40 - shader42, shader43, (int)shader41, 0.0F, 0.0F, LOGO_WIDTH, LOGO_HEIGHT, LOGO_WIDTH, LOGO_HEIGHT);
      Color color = ColorHelper3.getInstance() == null ? Color.WHITE : ColorHelper3.getInstance().createSetting87();
      context.setShaderColor(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, shader39);
      context.enableScissor(texture23 - shader43 / 2, shader40 - shader42, (int)(texture23 - shader43 / 2.0F + shader43 * this.progress), (int)(shader40 - shader42 + shader41));
      context.drawTexture(b, texture23 - shader43 / 2, shader40 - shader42, shader43, (int)shader41, 0.0F, 0.0F, LOGO_WIDTH, LOGO_HEIGHT, LOGO_WIDTH, LOGO_HEIGHT);
      context.disableScissor();
      context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      if (widget170 < 1.0F) {
         int shader45 = (int)(context.getScaledWindowHeight() * 0.8325);
         this.renderProgressBar(context, widget167 / 2 - shader43, shader45 - 5, widget167 / 2 + shader43, shader45 + 5, 1.0F - MathHelper.clamp(widget170, 0.0F, 1.0F));
      }

      if (widget170 >= 2.0F) {
         this.client.setOverlay(null);
      }

      if (this.reloadCompleteTime == -1L && this.reload.isComplete() && (!this.reloading || widget171 >= 2.0F)) {
         try {
            this.reload.throwException();
            this.exceptionHandler.accept(Optional.empty());
         } catch (Throwable error) {
            this.exceptionHandler.accept(Optional.of(error));
         }

         this.reloadCompleteTime = Util.getMeasuringTimeMs();
         if (this.client.currentScreen != null) {
            this.client.currentScreen.init(this.client, context.getScaledWindowWidth(), context.getScaledWindowHeight());
         }
      }
   }
}
