package me.g255.arc.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.TridentEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.projectile.TridentEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.RenderEvent12;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(TridentEntityRenderer.class)
public class TridentEntityRendererMixin {
   @Inject(method = "render(Lnet/minecraft/entity/projectile/TridentEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
   private void hookRender(TridentEntity tridentEntity, float event701, float event702, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event703, CallbackInfo callbackInfo) {
      RenderEvent12 renderEvent12 = new RenderEvent12();
      EventBusImpl.INSTANCE.computeEvent2(renderEvent12);
      if (renderEvent12.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
