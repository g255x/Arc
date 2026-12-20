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
   private boolean hookSetupTransforms(AbstractClientPlayerEntity player2, Operation operation) {
      if (Mc.client.player == player2) {
         TickEvent4 tickEvent4 = new TickEvent4();
         EventBusImpl.INSTANCE.rC(tickEvent4);
         if (tickEvent4.aik()) {
            return false;
         }
      }

      return (Boolean)operation.call(new Object[]{player2});
   }

   @WrapOperation(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;getPitch(F)F"))
   private float setupTransforms$Pitch(AbstractClientPlayerEntity player2, float f, Operation operation) {
      return player2 == Mc.client.player && HitResultWorldHelper.Sq().SN() != NormalHeadOnlyMode.None
         ? EntityBoxUtils.BB(PlayerMathHelperUtils.wP(), PlayerMathHelperUtils.wM(), f)
         : (Float)operation.call(new Object[]{player2, f});
   }

   @WrapOperation(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;getRotationVec(F)Lnet/minecraft/util/math/Vec3d;"))
   private Vec3d hookSetupTransforms(AbstractClientPlayerEntity player2, float f, Operation operation) {
      return player2 == Mc.client.player && HitResultWorldHelper.Sq().SN() != NormalHeadOnlyMode.None
         ? RotationUtils.nS(
            EntityBoxUtils.BB(PlayerMathHelperUtils.wP(), PlayerMathHelperUtils.wM(), f),
            EntityBoxUtils.BB(PlayerMathHelperUtils.wQ(), PlayerMathHelperUtils.wN(), f)
         )
         : (Vec3d)operation.call(new Object[]{player2, f});
   }
}
