package me.g255.arc.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.WitherSkullEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.projectile.WitherSkullEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.RenderEvent6;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(WitherSkullEntityRenderer.class)
public class WitherSkullEntityRendererMixin {
   @Inject(method = "render(Lnet/minecraft/entity/projectile/WitherSkullEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
   private void hookRender(WitherSkullEntity witherSkullEntity, float event715, float event716, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event717, CallbackInfo callbackInfo) {
      RenderEvent6 renderEvent6 = new RenderEvent6();
      EventBusImpl.INSTANCE.computeEvent2(renderEvent6);
      if (renderEvent6.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
