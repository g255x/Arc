package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.Mc;
import me.g255.arc.client.api.EquipmentCheckState;
import me.g255.arc.client.event.TickEvent4;
import me.g255.arc.client.event.movement.GetVelocityMultiplierEvent;
import me.g255.arc.client.event.movement.PushAwayFromEvent;
import me.g255.arc.client.event.movement.SlowMovementEvent;
import me.g255.arc.client.event.movement.TravelRotationEvent;
import me.g255.arc.client.event.render.DoesRenderOnFireEvent;
import me.g255.arc.client.event.render.GetTeamColorValueEvent;
import me.g255.arc.client.event.world.CameraPositionVecEvent;
import me.g255.arc.client.event.world.ChangeLookDirectionEvent;
import me.g255.arc.client.event.world.GetCameraPosVecEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(Entity.class)
public abstract class EntityMixin2 implements EquipmentCheckState {
   @Unique
   public boolean d;
   @Shadow
   public boolean velocityDirty;
   @Shadow
   public float fallDistance;
   @Shadow
   protected Vec3d movementMultiplier;
   @Shadow
   private Vec3d velocity;

   @Shadow
   private static Vec3d movementInputToVelocity(Vec3d vec, float velocity3, float velocity4) {
      return null;
   }

   @Override
   public boolean isVelocity() {
      return this.d;
   }

   @Override
   public void computeVelocity(boolean otherIsVelocity) {
      this.d = otherIsVelocity;
   }

   @Shadow
   public abstract float getYaw();

   @Shadow
   public abstract float getPitch();

   @Shadow
   public abstract Box getBoundingBox();

   @Shadow
   public abstract Vec3d getVelocity();

   @Shadow
   public abstract void setVelocity(Vec3d event510);

   @Shadow
   public abstract boolean isSprinting();

   @Inject(method = "getPose()Lnet/minecraft/entity/EntityPose;", at = @At("RETURN"), cancellable = true)
   private void getPoseHook(CallbackInfoReturnable callbackInfoReturnable) {
      if ((Object)this == Mc.client.player) {
         if (callbackInfoReturnable.getReturnValue() == EntityPose.FALL_FLYING) {
            TickEvent4 tickEvent4 = new TickEvent4();
            EventBusImpl.INSTANCE.computeEvent2(tickEvent4);
            if (tickEvent4.isCancelled()) {
               callbackInfoReturnable.setReturnValue(EntityPose.STANDING);
            }
         }
      }
   }

   @Inject(method = "getRotationVec(F)Lnet/minecraft/util/math/Vec3d;", at = @At("RETURN"), cancellable = true)
   public void hookGetCameraPosVec(float event511, CallbackInfoReturnable callbackInfoReturnable) {
      GetCameraPosVecEvent getCameraPosVecEvent = new GetCameraPosVecEvent(event511, (Entity)(Object)this, (Vec3d)callbackInfoReturnable.getReturnValue());
      EventBusImpl.INSTANCE.computeEvent2(getCameraPosVecEvent);
      callbackInfoReturnable.setReturnValue(getCameraPosVecEvent.getVec());
   }

   @Inject(method = "slowMovement(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)V", at = @At("HEAD"), cancellable = true)
   private void hookSlowMovement(BlockState state, Vec3d vec, CallbackInfo callbackInfo) {
      if ((Object)this == Mc.client.player) {
         SlowMovementEvent slowMovementEvent = new SlowMovementEvent(state);
         EventBusImpl.INSTANCE.computeEvent2(slowMovementEvent);
         if (slowMovementEvent.isCancelled()) {
            callbackInfo.cancel();
            this.fallDistance = 0.0F;
            this.movementMultiplier = vec.multiply(slowMovementEvent.computeEvent46());
         }
      }
   }

   @WrapOperation(method = "getVelocityMultiplier()F", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getBlock()Lnet/minecraft/block/Block;"))
   private Block hookGetVelocityMultiplier(BlockState state, Operation operation) {
      if ((Object)this != Mc.client.player) {
         return (Block)operation.call(new Object[]{state});
      }

      GetVelocityMultiplierEvent getVelocityMultiplierEvent = new GetVelocityMultiplierEvent(state);
      EventBusImpl.INSTANCE.computeEvent2(getVelocityMultiplierEvent);
      return getVelocityMultiplierEvent.isCancelled() ? Blocks.DIRT : (Block)operation.call(new Object[]{state});
   }

   @ModifyExpressionValue(method = "updateVelocity(FLnet/minecraft/util/math/Vec3d;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getYaw()F"))
   public float onTravelRotation(float event512) {
      if ((Object)this == Mc.client.player) {
         TravelRotationEvent travelRotationEvent = new TravelRotationEvent(this.getYaw(), this.getPitch());
         EventBusImpl.INSTANCE.computeEvent2(travelRotationEvent);
         if (travelRotationEvent.isCancelled()) {
            return travelRotationEvent.event27;
         }
      }

      return event512;
   }

   @Inject(method = "pushAwayFrom(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
   private void hookPushAwayFrom(Entity event513, CallbackInfo callbackInfo) {
      PushAwayFromEvent pushAwayFromEvent = new PushAwayFromEvent((Entity)(Object)this, event513);
      EventBusImpl.INSTANCE.computeEvent2(pushAwayFromEvent);
      if (pushAwayFromEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "getTeamColorValue()I", at = @At("HEAD"), cancellable = true)
   private void hookGetTeamColorValue(CallbackInfoReturnable callbackInfoReturnable) {
      GetTeamColorValueEvent getTeamColorValueEvent = new GetTeamColorValueEvent((Entity)(Object)this);
      EventBusImpl.INSTANCE.computeEvent2(getTeamColorValueEvent);
      if (getTeamColorValueEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(getTeamColorValueEvent.computeEvent86());
         callbackInfoReturnable.cancel();
      }
   }

   @Inject(method = "changeLookDirection(DD)V", at = @At("HEAD"), cancellable = true)
   private void hookChangeLookDirection(double event514, double event515, CallbackInfo callbackInfo) {
      if ((Object)this == Mc.client.player) {
         ChangeLookDirectionEvent changeLookDirectionEvent = new ChangeLookDirectionEvent((Entity)(Object)this, event514, event515);
         EventBusImpl.INSTANCE.computeEvent2(changeLookDirectionEvent);
         if (changeLookDirectionEvent.isCancelled()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(method = "getCameraPosVec(F)Lnet/minecraft/util/math/Vec3d;", at = @At("RETURN"), cancellable = true)
   public void hookCameraPositionVec(float event516, CallbackInfoReturnable callbackInfoReturnable) {
      CameraPositionVecEvent cameraPositionVecEvent = new CameraPositionVecEvent((Vec3d)callbackInfoReturnable.getReturnValue(), (Entity)(Object)this, event516);
      EventBusImpl.INSTANCE.computeEvent2(cameraPositionVecEvent);
      callbackInfoReturnable.setReturnValue(cameraPositionVecEvent.getVec());
   }

   @Inject(method = "doesRenderOnFire()Z", at = @At("HEAD"), cancellable = true)
   private void hookDoesRenderOnFire(CallbackInfoReturnable callbackInfoReturnable) {
      DoesRenderOnFireEvent doesRenderOnFireEvent = new DoesRenderOnFireEvent();
      EventBusImpl.INSTANCE.computeEvent2(doesRenderOnFireEvent);
      if (doesRenderOnFireEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(false);
      }
   }
}
