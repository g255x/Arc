package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.gui.TextDrawScreen;
import me.g255.arc.client.module.ColorHelper3;

@Mixin(Screen.class)
public abstract class ScreenMixin {
   @Shadow
   public int width;
   @Shadow
   public int height;
   @Shadow
   @Nullable
   protected MinecraftClient client;

   @Shadow
   protected abstract Element addDrawableChild(Element color72);

   @Inject(method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"))
   public void hookBackground(DrawContext context, int color73, int color74, float color75, CallbackInfo callbackInfo) {
      TextDrawScreen.getColor21(color73, color74, this.width, this.height);
   }

   @WrapOperation(method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/Screen;renderPanoramaBackground(Lnet/minecraft/client/gui/DrawContext;F)V"))
   public void renderPanoramaBackgroundHook(Screen screen2, DrawContext context, float color76, Operation operation) {
      if (ColorHelper3.getInstance().isEvent23()) {
         TextDrawScreen.getValue73(context, this.width, this.height);
      } else {
         operation.call(new Object[]{screen2, context, color76});
      }
   }

   @Inject(method = "renderPanoramaBackground(Lnet/minecraft/client/gui/DrawContext;F)V", at = @At("HEAD"), cancellable = true)
   public void hookBackground(DrawContext context, float color77, CallbackInfo callbackInfo) {
      if (ColorHelper3.getInstance().isEvent23()) {
         callbackInfo.cancel();
         TextDrawScreen.getValue73(context, this.width, this.height);
      }
   }
}
