package me.g255.arc.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.BackgroundRenderer.FogType;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.render.ApplyFogEvent;
import me.g255.arc.client.event.render.GetFogColorOverrideEvent;
import me.g255.arc.client.event.render.GetFogModifierEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
   @Shadow
   private static float red;
   @Shadow
   private static float green;
   @Shadow
   private static float blue;

   @Inject(method = "applyFog(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/BackgroundRenderer$FogType;FZF)V", at = @At("TAIL"))
   private static void hookApplyFog(Camera camera, FogType fogType, float event408, boolean isEvent174, float event409, CallbackInfo callbackInfo) {
      if (fogType == FogType.FOG_TERRAIN) {
         ApplyFogEvent applyFogEvent = new ApplyFogEvent(event408);
         EventBusImpl.INSTANCE.computeEvent2(applyFogEvent);
         if (applyFogEvent.isCancelled()) {
            RenderSystem.setShaderFogStart(applyFogEvent.getEvent28());
            RenderSystem.setShaderFogEnd(applyFogEvent.getAmount13());
         }
      }
   }

   @Inject(method = "render(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/world/ClientWorld;IF)V", at = @At("HEAD"), cancellable = true)
   private static void hookRender(Camera camera, float event410, ClientWorld world2, int event411, float event412, CallbackInfo callbackInfo) {
      GetFogColorOverrideEvent getFogColorOverrideEvent = new GetFogColorOverrideEvent(event410);
      EventBusImpl.INSTANCE.computeEvent2(getFogColorOverrideEvent);
      if (getFogColorOverrideEvent.isCancelled()) {
         callbackInfo.cancel();
         Color color = getFogColorOverrideEvent.getColor();
         red = (float)(color.getRed() / 255.0);
         green = (float)(color.getGreen() / 255.0);
         blue = (float)(color.getBlue() / 255.0);
         RenderSystem.clearColor(red, green, blue, (float)(color.getAlpha() / 255.0));
      }
   }

   @Inject(method = "getFogModifier(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/client/render/BackgroundRenderer$StatusEffectFogModifier;", at = @At("HEAD"), cancellable = true)
   private static void onGetFogModifier(Entity event413, float event414, CallbackInfoReturnable callbackInfoReturnable) {
      GetFogModifierEvent getFogModifierEvent = new GetFogModifierEvent();
      EventBusImpl.INSTANCE.computeEvent2(getFogModifierEvent);
      if (getFogModifierEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(null);
      }
   }
}
