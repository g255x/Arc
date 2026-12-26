package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.TickEvent;
import me.g255.arc.client.event.TickEvent3;
import me.g255.arc.client.event.player.GetRotationVectorHookEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(FireworkRocketEntity.class)
public class FireworkRocketEntityMixin2 {
   @Shadow
   @Nullable
   private LivingEntity shooter;
   @Shadow
   private int life;
   @Shadow
   private int lifeTime;

   @Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
   private void hookTick(CallbackInfo callbackInfo) {
      TickEvent3 tickEvent3 = new TickEvent3((FireworkRocketEntity)(Object)this);
      EventBusImpl.INSTANCE.computeEvent2(tickEvent3);
      if (tickEvent3.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @WrapOperation(
      method = "tick()V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/Vec3d;add(DDD)Lnet/minecraft/util/math/Vec3d;", ordinal = 0)
   )
   public Vec3d tick$setVelocity(Vec3d vec, double event528, double event529, double event530, Operation operation) {
      if (this.shooter != Mc.client.player) {
         return (Vec3d)operation.call(new Object[]{vec, event528, event529, event530});
      }

      TickEvent tickEvent = new TickEvent(event528, event529, event530);
      EventBusImpl.INSTANCE.computeEvent2(tickEvent);
      return tickEvent.isCancelled() ? vec.add(tickEvent.getAmount33(), tickEvent.getAmount32(), tickEvent.getAmount31()) : (Vec3d)operation.call(new Object[]{vec, event528, event529, event530});
   }

   @WrapOperation(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"))
   public Vec3d getRotationVectorHook(LivingEntity living, Operation operation) {
      GetRotationVectorHookEvent getRotationVectorHookEvent = new GetRotationVectorHookEvent(living, living.getYaw(), living.getPitch());
      EventBusImpl.INSTANCE.computeEvent2(getRotationVectorHookEvent);
      return getRotationVectorHookEvent.isCancelled() ? getRotationVectorHookEvent.createEvent73() : (Vec3d)operation.call(new Object[]{living});
   }
}
