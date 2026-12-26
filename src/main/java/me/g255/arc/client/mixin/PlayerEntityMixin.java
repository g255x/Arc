package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.ClipAtLedgeEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEvent4;
import me.g255.arc.client.event.combat.AttackEvent2;
import me.g255.arc.client.event.movement.IsPushedByFluidsEvent;
import me.g255.arc.client.event.movement.JumpPreEvent;
import me.g255.arc.client.event.movement.TravelHeadEvent;
import me.g255.arc.client.event.movement.TravelRotationEvent;
import me.g255.arc.client.event.world.GetBlockInteractionRangeEvent;
import me.g255.arc.client.event.world.GetEntityInteractionRangeEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity {
   protected PlayerEntityMixin(EntityType entityType, World world2) {
      super(entityType, world2);
   }

   @Shadow
   public abstract void travel(Vec3d movementInput);

   @ModifyExpressionValue(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"))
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

   @Inject(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At("HEAD"), cancellable = true)
   private void hookTravelHead(Vec3d vec, CallbackInfo callbackInfo) {
      TravelHeadEvent travelHeadEvent = new TravelHeadEvent(vec);
      EventBusImpl.INSTANCE.computeEvent2(travelHeadEvent);
      if (travelHeadEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "isPushedByFluids()Z", at = @At("HEAD"), cancellable = true)
   private void hookIsPushedByFluids(CallbackInfoReturnable callbackInfoReturnable) {
      if ((Object)this == Mc.client.player) {
         IsPushedByFluidsEvent isPushedByFluidsEvent = new IsPushedByFluidsEvent();
         EventBusImpl.INSTANCE.computeEvent2(isPushedByFluidsEvent);
         if (isPushedByFluidsEvent.isCancelled()) {
            callbackInfoReturnable.setReturnValue(false);
            callbackInfoReturnable.cancel();
         }
      }
   }

   @Inject(method = "jump()V", at = @At("HEAD"), cancellable = true)
   private void hookJumpPre(CallbackInfo callbackInfo) {
      if ((Object)this == Mc.client.player) {
         JumpPreEvent jumpPreEvent = new JumpPreEvent();
         jumpPreEvent.computeEvent63(EventPhase.EVENT);
         EventBusImpl.INSTANCE.computeEvent2(jumpPreEvent);
         if (jumpPreEvent.isCancelled()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(method = "jump()V", at = @At("RETURN"))
   private void hookJumpPost(CallbackInfo callbackInfo) {
      if ((Object)this == Mc.client.player) {
         JumpPreEvent jumpPreEvent = new JumpPreEvent();
         jumpPreEvent.computeEvent63(EventPhase.otherEVENT);
         EventBusImpl.INSTANCE.computeEvent2(jumpPreEvent);
      }
   }

   @Redirect(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V"))
   private void hookAttack(PlayerEntity event672, Vec3d vec) {
      if (event672 instanceof ClientPlayerEntity) {
         AttackEvent2 attackEvent2 = new AttackEvent2();
         EventBusImpl.INSTANCE.computeEvent2(attackEvent2);
         if (!attackEvent2.isCancelled()) {
            Mc.client.player.setVelocity(Mc.client.player.getVelocity().multiply(0.6, 1.0, 0.6));
         }
      }
   }

   @Redirect(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;setSprinting(Z)V"))
   private void hookAttack$1(PlayerEntity event673, boolean isEvent202) {
      if (event673 instanceof ClientPlayerEntity) {
         AttackEvent2 attackEvent2 = new AttackEvent2();
         EventBusImpl.INSTANCE.computeEvent2(attackEvent2);
         if (!attackEvent2.isCancelled()) {
            Mc.client.player.setSprinting(false);
         }
      }
   }

   @Inject(method = "clipAtLedge()Z", at = @At("HEAD"), cancellable = true)
   private void hookClipAtLedge(CallbackInfoReturnable callbackInfoReturnable) {
      ClipAtLedgeEvent clipAtLedgeEvent = new ClipAtLedgeEvent();
      EventBusImpl.INSTANCE.computeEvent2(clipAtLedgeEvent);
      if (clipAtLedgeEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(clipAtLedgeEvent.isEvent33());
      }
   }

   @WrapOperation(method = "updatePose()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;isFallFlying()Z"))
   private boolean hookUpdatePose(PlayerEntity event674, Operation operation) {
      if (event674 == Mc.client.player) {
         TickEvent4 tickEvent4 = new TickEvent4();
         EventBusImpl.INSTANCE.computeEvent2(tickEvent4);
         if (tickEvent4.isCancelled()) {
            return false;
         }
      }

      return (Boolean)operation.call(new Object[]{event674});
   }

   @Inject(method = "getBlockInteractionRange()D", at = @At("HEAD"), cancellable = true)
   private void hookGetBlockInteractionRange(CallbackInfoReturnable callbackInfoReturnable) {
      GetBlockInteractionRangeEvent getBlockInteractionRangeEvent = new GetBlockInteractionRangeEvent();
      EventBusImpl.INSTANCE.computeEvent2(getBlockInteractionRangeEvent);
      if (getBlockInteractionRangeEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getBlockInteractionRangeEvent.getEvent20());
      }
   }

   @Inject(method = "getEntityInteractionRange()D", at = @At("HEAD"), cancellable = true)
   private void hookGetEntityInteractionRange(CallbackInfoReturnable callbackInfoReturnable) {
      GetEntityInteractionRangeEvent getEntityInteractionRangeEvent = new GetEntityInteractionRangeEvent();
      EventBusImpl.INSTANCE.computeEvent2(getEntityInteractionRangeEvent);
      if (getEntityInteractionRangeEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getEntityInteractionRangeEvent.getEvent20());
      }
   }
}
