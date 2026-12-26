package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.AddStatusEffectEvent;
import me.g255.arc.client.event.HasStatusEffectEvent;
import me.g255.arc.client.event.RecastOnLandEvent;
import me.g255.arc.client.event.RemoveStatusEffectEvent;
import me.g255.arc.client.event.TickEvent4;
import me.g255.arc.client.event.UnknownEvent7;
import me.g255.arc.client.event.movement.ClimbingHookEvent;
import me.g255.arc.client.event.movement.ElytraVelocityEvent;
import me.g255.arc.client.event.movement.GetStepHeightEvent;
import me.g255.arc.client.event.movement.Jump_getYawEvent;
import me.g255.arc.client.event.movement.Jump_isSprintingEvent;
import me.g255.arc.client.event.movement.TickMovementEvent;
import me.g255.arc.client.event.movement.TravelPreEvent;
import me.g255.arc.client.event.movement.TravelRotationEvent;
import me.g255.arc.client.event.player.ConsumeItemEvent;
import me.g255.arc.client.event.player.GetHandSwingDurationEvent;
import me.g255.arc.client.event.world.UpdateTrackedPositionAndAnglesEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends EntityMixin2 {
   @Shadow
   protected ItemStack activeItemStack;
   @Shadow
   private int jumpingCooldown;

   @Shadow
   public abstract float getYaw(float event630);

   @Shadow
   public abstract boolean hasStatusEffect(RegistryEntry event631);

   @Inject(method = "isFallFlying()Z", at = @At("RETURN"), cancellable = true)
   public void recastOnLand(CallbackInfoReturnable callbackInfoReturnable) {
      if (LivingEntity.class.cast(this) == Mc.client.player) {
         RecastOnLandEvent recastOnLandEvent = new RecastOnLandEvent((Boolean)callbackInfoReturnable.getReturnValue());
         EventBusImpl.INSTANCE.computeEvent2(recastOnLandEvent);
         if (recastOnLandEvent.isCancelled()) {
            callbackInfoReturnable.setReturnValue(recastOnLandEvent.isEvent36());
         }
      }
   }

   @WrapOperation(
      method = "travel(Lnet/minecraft/util/math/Vec3d;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V", ordinal = 6)
   )
   public void onElytraVelocity(LivingEntity living, Vec3d vec, Operation operation) {
      if (living == Mc.client.player) {
         ElytraVelocityEvent elytraVelocityEvent = new ElytraVelocityEvent(vec);
         EventBusImpl.INSTANCE.computeEvent2(elytraVelocityEvent);
         if (elytraVelocityEvent.isCancelled()) {
            return;
         }
      }

      operation.call(new Object[]{living, vec});
   }

   @ModifyExpressionValue(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"))
   public Vec3d onTravelRotation(Vec3d vec) {
      if ((Object)this == Mc.client.player) {
         TravelRotationEvent travelRotationEvent = new TravelRotationEvent(this.getYaw(), this.getPitch());
         EventBusImpl.INSTANCE.computeEvent2(travelRotationEvent);
         if (travelRotationEvent.isCancelled()) {
            return travelRotationEvent.createEvent24();
         }
      }

      return vec;
   }

   @ModifyExpressionValue(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getPitch()F"))
   @Override
   public float onTravelRotation(float event632) {
      if ((Object)this == Mc.client.player) {
         TravelRotationEvent travelRotationEvent = new TravelRotationEvent(this.getYaw(), this.getPitch());
         EventBusImpl.INSTANCE.computeEvent2(travelRotationEvent);
         if (travelRotationEvent.isCancelled()) {
            return travelRotationEvent.event28;
         }
      }

      return event632;
   }

   @Inject(method = "getHandSwingDuration()I", at = @At("HEAD"), cancellable = true)
   private void hookGetHandSwingDuration(CallbackInfoReturnable callbackInfoReturnable) {
      GetHandSwingDurationEvent getHandSwingDurationEvent = new GetHandSwingDurationEvent();
      EventBusImpl.INSTANCE.computeEvent2(getHandSwingDurationEvent);
      if (getHandSwingDurationEvent.isCancelled()) {
         if (getHandSwingDurationEvent.isFlag21() && (Object)this != Mc.client.player) {
            return;
         }

         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getHandSwingDurationEvent.getEvent22());
      }
   }

   @ModifyExpressionValue(method = "jump()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isSprinting()Z"))
   private boolean hookJump$isSprinting(boolean isEvent193) {
      if ((Object)this != Mc.client.player) {
         return isEvent193;
      }

      Jump_isSprintingEvent jumpisSprintingEvent = new Jump_isSprintingEvent(isEvent193);
      EventBusImpl.INSTANCE.computeEvent2(jumpisSprintingEvent);
      return jumpisSprintingEvent.isCancelled() ? jumpisSprintingEvent.isEvent4() : isEvent193;
   }

   @WrapOperation(method = "tickFallFlying()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;setFlag(IZ)V"))
   private void tickFallFlying$setFallflying(LivingEntity living, int event633, boolean isEvent194, Operation operation) {
      UnknownEvent7.createEvent35(living, event633, isEvent194, operation);
   }

   @ModifyExpressionValue(method = "jump()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"))
   private float hookJump$getYaw(float event634) {
      if ((Object)this != Mc.client.player) {
         return event634;
      }

      Jump_getYawEvent jumpgetYawEvent = new Jump_getYawEvent(event634);
      EventBusImpl.INSTANCE.computeEvent2(jumpgetYawEvent);
      return jumpgetYawEvent.isCancelled() ? jumpgetYawEvent.computeEvent34() : event634;
   }

   @WrapOperation(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z"))
   private boolean hookHasStatusEffect(LivingEntity living, RegistryEntry registryEntry, Operation operation) {
      if (living.equals(Mc.client.player) && registryEntry == StatusEffects.LEVITATION) {
         HasStatusEffectEvent hasStatusEffectEvent = new HasStatusEffectEvent();
         EventBusImpl.INSTANCE.computeEvent2(hasStatusEffectEvent);
         return !hasStatusEffectEvent.isCancelled() && (Boolean)operation.call(new Object[]{living, registryEntry});
      } else {
         return (Boolean)operation.call(new Object[]{living, registryEntry});
      }
   }

   @Inject(
      method = "consumeItem()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;finishUsing(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/item/ItemStack;",
         shift = Shift.AFTER
      )
   )
   private void hookConsumeItem(CallbackInfo callbackInfo) {
      if ((Object)this == Mc.client.player) {
         ConsumeItemEvent consumeItemEvent = new ConsumeItemEvent(this.activeItemStack);
         EventBusImpl.INSTANCE.computeEvent2(consumeItemEvent);
      }
   }

   @Inject(method = "tickMovement()V", at = @At("HEAD"))
   private void hookTickMovement(CallbackInfo callbackInfo) {
      if ((Object)this == Mc.client.player) {
         TickMovementEvent tickMovementEvent = new TickMovementEvent();
         EventBusImpl.INSTANCE.computeEvent2(tickMovementEvent);
         if (tickMovementEvent.isCancelled()) {
            this.jumpingCooldown = 0;
         }
      }
   }

   @Inject(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"))
   private void hookAddStatusEffect(StatusEffectInstance statusEffectInstance, Entity event635, CallbackInfoReturnable callbackInfoReturnable) {
      if ((Object)this == Mc.client.player) {
         AddStatusEffectEvent addStatusEffectEvent = new AddStatusEffectEvent(statusEffectInstance);
         EventBusImpl.INSTANCE.computeEvent2(addStatusEffectEvent);
      }
   }

   @Inject(method = "setStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"))
   private void hookAddStatusEffect$1(StatusEffectInstance statusEffectInstance, Entity event636, CallbackInfo callbackInfo) {
      if ((Object)this == Mc.client.player) {
         AddStatusEffectEvent addStatusEffectEvent = new AddStatusEffectEvent(statusEffectInstance);
         EventBusImpl.INSTANCE.computeEvent2(addStatusEffectEvent);
      }
   }

   @Inject(method = "removeStatusEffectInternal(Lnet/minecraft/registry/entry/RegistryEntry;)Lnet/minecraft/entity/effect/StatusEffectInstance;", at = @At("HEAD"))
   private void hookRemoveStatusEffect(RegistryEntry registryEntry, CallbackInfoReturnable callbackInfoReturnable) {
      if ((Object)this == Mc.client.player) {
         RemoveStatusEffectEvent removeStatusEffectEvent = new RemoveStatusEffectEvent(registryEntry);
         EventBusImpl.INSTANCE.computeEvent2(removeStatusEffectEvent);
      }
   }

   @Inject(method = "updateTrackedPositionAndAngles(DDDFFI)V", at = @At("HEAD"))
   private void hookUpdateTrackedPositionAndAngles(double event637, double event638, double event639, float event640, float event641, int event642, CallbackInfo callbackInfo) {
      UpdateTrackedPositionAndAnglesEvent updateTrackedPositionAndAnglesEvent = new UpdateTrackedPositionAndAnglesEvent((LivingEntity)(Object)this, event637, event638, event639, event640, event641);
      EventBusImpl.INSTANCE.computeEvent2(updateTrackedPositionAndAnglesEvent);
   }

   @Inject(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At("HEAD"), cancellable = true)
   private void hookTravelPre(Vec3d vec, CallbackInfo callbackInfo) {
      TravelPreEvent travelPreEvent = new TravelPreEvent((LivingEntity)(Object)this, true);
      EventBusImpl.INSTANCE.computeEvent2(travelPreEvent);
      if (travelPreEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At("RETURN"))
   private void hookTravelPost(Vec3d vec, CallbackInfo callbackInfo) {
      TravelPreEvent travelPreEvent = new TravelPreEvent((LivingEntity)(Object)this, false);
      EventBusImpl.INSTANCE.computeEvent2(travelPreEvent);
   }

   @WrapOperation(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isFallFlying()Z"))
   private boolean hookTick(LivingEntity living, Operation operation) {
      if (living == Mc.client.player) {
         TickEvent4 tickEvent4 = new TickEvent4();
         EventBusImpl.INSTANCE.computeEvent2(tickEvent4);
         if (tickEvent4.isCancelled()) {
            return false;
         }
      }

      return (Boolean)operation.call(new Object[]{living});
   }

   @Inject(method = "getStepHeight()F", at = @At("HEAD"), cancellable = true)
   private void hookGetStepHeight(CallbackInfoReturnable callbackInfoReturnable) {
      GetStepHeightEvent getStepHeightEvent = new GetStepHeightEvent((LivingEntity)(Object)this, callbackInfoReturnable.getReturnValueF());
      EventBusImpl.INSTANCE.computeEvent2(getStepHeightEvent);
      if (getStepHeightEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getStepHeightEvent.computeEvent13());
      }
   }

   @ModifyExpressionValue(method = "applyMovementInput(Lnet/minecraft/util/math/Vec3d;F)Lnet/minecraft/util/math/Vec3d;", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isClimbing()Z"))
   public boolean climbingHook(boolean isEvent195) {
      if ((Object)this == Mc.client.player) {
         ClimbingHookEvent climbingHookEvent = new ClimbingHookEvent();
         EventBusImpl.INSTANCE.computeEvent2(climbingHookEvent);
         if (climbingHookEvent.isCancelled()) {
            return false;
         }
      }

      return isEvent195;
   }
}
