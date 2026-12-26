package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.TickEvent4;
import me.g255.arc.client.model.render.NormalHeadOnlyMode;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.utils.player.PlayerMathHelperUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.world.EntityBoxUtils;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
   @WrapOperation(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;isFallFlying()Z"))
   private boolean hookSetupTransforms(AbstractClientPlayerEntity module274, Operation operation) {
      if (Mc.client.player == module274) {
         TickEvent4 tickEvent4 = new TickEvent4();
         EventBusImpl.INSTANCE.computeEvent2(tickEvent4);
         if (tickEvent4.isCancelled()) {
            return false;
         }
      }

      return (Boolean)operation.call(new Object[]{module274});
   }

   @WrapOperation(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;getPitch(F)F"))
   private float setupTransforms$Pitch(AbstractClientPlayerEntity event675, float event676, Operation operation) {
      return event675 == Mc.client.player && HitResultWorldHelper.getInstance().getSetting15() != NormalHeadOnlyMode.NORMALHEADONLYMODE
         ? EntityBoxUtils.createVector2(PlayerMathHelperUtils.getAmount44(), PlayerMathHelperUtils.getEntity8(), event676)
         : (Float)operation.call(new Object[]{event675, event676});
   }

   @WrapOperation(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;getRotationVec(F)Lnet/minecraft/util/math/Vec3d;"))
   private Vec3d hookSetupTransforms(AbstractClientPlayerEntity matrix187, float matrix188, Operation operation) {
      return matrix187 == Mc.client.player && HitResultWorldHelper.getInstance().getSetting15() != NormalHeadOnlyMode.NORMALHEADONLYMODE
         ? RotationUtils.createVector30(
            EntityBoxUtils.createVector2(PlayerMathHelperUtils.getAmount44(), PlayerMathHelperUtils.getEntity8(), matrix188),
            EntityBoxUtils.createVector2(PlayerMathHelperUtils.getAmount45(), PlayerMathHelperUtils.getEntity9(), matrix188)
         )
         : (Vec3d)operation.call(new Object[]{matrix187, matrix188});
   }
}
