package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.render.RenderPreEvent;
import me.g255.arc.client.event.render.Render_isInvisibleToEvent;
import me.g255.arc.client.model.render.NormalHeadOnlyMode;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.utils.player.PlayerMathHelperUtils;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
   @Shadow
   @Final
   public List features;
   @Unique
   LivingEntity u;
   @Shadow
   protected EntityModel model;

   @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
   public void onRenderPre(LivingEntity living, float event643, float event644, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event645, CallbackInfo callbackInfo) {
      this.u = living;
      RenderPreEvent renderPreEvent = new RenderPreEvent(
         (LivingEntityRenderer)(Object)this, living, event643, event644, matrices, vertexConsumerProvider, event645, this.model, this.getRenderLayer(living, false, false, false), this.features
      );
      EventBusImpl.INSTANCE.computeEvent2(renderPreEvent);
      if (renderPreEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @WrapOperation(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerpAngleDegrees(FFF)F", ordinal = 0))
   private float render$bodyYaw(float event646, float event647, float event648, Operation operation) {
      if (this.u == Mc.client.player) {
         if (HitResultWorldHelper.getInstance().getSetting15() == NormalHeadOnlyMode.BodyFixed) {
            return PlayerMathHelperUtils.getEntity6(event646);
         }

         if (HitResultWorldHelper.getInstance().getSetting15() == NormalHeadOnlyMode.Normal) {
            return PlayerMathHelperUtils.getEntity5(event646);
         }
      }

      return (Float)operation.call(new Object[]{event646, event647, event648});
   }

   @WrapOperation(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerpAngleDegrees(FFF)F", ordinal = 1))
   private float render$headYaw(float matrix184, float matrix185, float matrix186, Operation operation) {
      return this.u == Mc.client.player && HitResultWorldHelper.getInstance().getSetting15() != NormalHeadOnlyMode.NORMALHEADONLYMODE
         ? PlayerMathHelperUtils.getEntity6(matrix184)
         : (Float)operation.call(new Object[]{matrix184, matrix185, matrix186});
   }

   @WrapOperation(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F", ordinal = 0))
   private float render$pitch(float event649, float event650, float event651, Operation operation) {
      return this.u == Mc.client.player && HitResultWorldHelper.getInstance().getSetting15() != NormalHeadOnlyMode.NORMALHEADONLYMODE
         ? PlayerMathHelperUtils.getEntity7(event649)
         : (Float)operation.call(new Object[]{event649, event650, event651});
   }

   @Shadow
   protected abstract RenderLayer getRenderLayer(LivingEntity event652, boolean isEvent196, boolean isEvent197, boolean isEvent198);

   @WrapOperation(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isInvisibleTo(Lnet/minecraft/entity/player/PlayerEntity;)Z"))
   private boolean redirectRender$isInvisibleTo(LivingEntity living, PlayerEntity event653, Operation operation) {
      Render_isInvisibleToEvent renderisInvisibleToEvent = new Render_isInvisibleToEvent(event653);
      EventBusImpl.INSTANCE.computeEvent2(renderisInvisibleToEvent);
      return renderisInvisibleToEvent.isCancelled() ? false : (Boolean)operation.call(new Object[]{living, event653});
   }
}
