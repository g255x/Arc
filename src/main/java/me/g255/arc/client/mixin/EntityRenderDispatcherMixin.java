package me.g255.arc.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.RenderEvent5;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
   @Inject(method = "render(Lnet/minecraft/entity/Entity;DDDFFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("RETURN"))
   private void hookRender(
      Entity event517,
      double event518,
      double event519,
      double event520,
      float event521,
      float event522,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumerProvider,
      int event523,
      CallbackInfo callbackInfo
   ) {
      RenderEvent5 renderEvent5 = new RenderEvent5(event517, event518, event519, event520, event521, event522, matrices, vertexConsumerProvider);
      EventBusImpl.INSTANCE.computeEvent2(renderEvent5);
   }
}
