package me.g255.arc.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.RenderFireOverlayEvent;
import me.g255.arc.client.event.render.RenderFireOverlayEvent2;
import me.g255.arc.client.event.render.RenderUnderwaterOverlayEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
   @Inject(method = "renderFireOverlay(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/util/math/MatrixStack;)V", at = @At("HEAD"), cancellable = true)
   private static void hookRenderFireOverlay(MinecraftClient client2, MatrixStack matrices, CallbackInfo callbackInfo) {
      RenderFireOverlayEvent2 renderFireOverlayEvent2 = new RenderFireOverlayEvent2(null);
      EventBusImpl.INSTANCE.computeEvent2(renderFireOverlayEvent2);
      if (renderFireOverlayEvent2.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderUnderwaterOverlay(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/util/math/MatrixStack;)V", at = @At("HEAD"), cancellable = true)
   private static void hookRenderUnderwaterOverlay(MinecraftClient client2, MatrixStack matrices, CallbackInfo callbackInfo) {
      RenderUnderwaterOverlayEvent renderUnderwaterOverlayEvent = new RenderUnderwaterOverlayEvent(null);
      EventBusImpl.INSTANCE.computeEvent2(renderUnderwaterOverlayEvent);
      if (renderUnderwaterOverlayEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderInWallOverlay(Lnet/minecraft/client/texture/Sprite;Lnet/minecraft/client/util/math/MatrixStack;)V", at = @At("HEAD"), cancellable = true)
   private static void hookRenderFireOverlay(Sprite sprite, MatrixStack matrices, CallbackInfo callbackInfo) {
      RenderFireOverlayEvent renderFireOverlayEvent = new RenderFireOverlayEvent(null);
      EventBusImpl.INSTANCE.computeEvent2(renderFireOverlayEvent);
      if (renderFireOverlayEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
