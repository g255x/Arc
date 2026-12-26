package me.g255.arc.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.gui.TextDrawScreen;
import me.g255.arc.client.module.ColorHelper3;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
   @Shadow
   private long backgroundFadeStart;
   @Shadow
   private boolean doBackgroundFade;

   public TitleScreenMixin(Text module275) {
      super(module275);
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
   public void hookRender(DrawContext context, int color83, int color84, float color85, CallbackInfo callbackInfo) {
      float color86 = this.doBackgroundFade ? (float)(Util.getMeasuringTimeMs() - this.backgroundFadeStart) / 1000.0F : 1.0F;
      float color87 = this.doBackgroundFade ? MathHelper.clamp(color86 - 1.0F, 0.0F, 1.0F) : 1.0F;
      int color88 = MathHelper.ceil(color87 * 255.0F) << 24;
      if ((color88 & -67108864) != 0) {
         context.drawTextWithShadow(this.client.textRenderer, String.format("%s %s", "Arc", "1.1.1"), 2, this.height - 9 * 2 - 2, 16777215 | color88);
      }
   }

   @Inject(method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"), cancellable = true)
   public void hookBackground(DrawContext context, int color89, int color90, float color91, CallbackInfo callbackInfo) {
      if (ColorHelper3.getInstance().isEvent23()) {
         callbackInfo.cancel();
         TextDrawScreen.getColor21(color89, color90, this.width, this.height);
      }
   }

   @Inject(method = "renderPanoramaBackground(Lnet/minecraft/client/gui/DrawContext;F)V", at = @At("HEAD"), cancellable = true)
   public void hookBackground(DrawContext context, float color92, CallbackInfo callbackInfo) {
      if (ColorHelper3.getInstance().isEvent23()) {
         callbackInfo.cancel();
         TextDrawScreen.getValue73(context, this.width, this.height);
      }
   }
}
