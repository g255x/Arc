package me.g255.arc.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.RenderLabelIfPresentEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
   @Inject(method = "renderLabelIfPresent(Lnet/minecraft/entity/Entity;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IF)V", at = @At("HEAD"), cancellable = true)
   public void hookRenderLabelIfPresent(Entity event524, Text event525, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event526, float event527, CallbackInfo callbackInfo) {
      RenderLabelIfPresentEvent renderLabelIfPresentEvent = new RenderLabelIfPresentEvent(event524);
      EventBusImpl.INSTANCE.computeEvent2(renderLabelIfPresentEvent);
      if (renderLabelIfPresentEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
