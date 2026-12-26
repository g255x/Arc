package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.CurrentScreenEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEvent5;
import me.g255.arc.client.event.movement.DismountVehicleEvent;
import me.g255.arc.client.event.movement.GetMountJumpStrengthEvent;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.event.movement.PushOutOfBlocksEvent;
import me.g255.arc.client.event.movement.SetSprintingEvent;
import me.g255.arc.client.event.movement.TickMovementPostEvent;
import me.g255.arc.client.event.movement.TravelRotationEvent;
import me.g255.arc.client.event.network.SendMovementPacketsEvent;
import me.g255.arc.client.event.network.SendMovementPacketsTailEvent;
import me.g255.arc.client.event.player.SetCurrentHandEvent;
import me.g255.arc.client.event.player.SwingHandEvent;
import me.g255.arc.client.utils.movement.MovementState;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayerEntity {
   @Shadow
   @Final
   public ClientPlayNetworkHandler networkHandler;
   @Shadow
   public double lastX;
   @Shadow
   public double lastBaseY;
   @Shadow
   public double lastZ;
   @Shadow
   public Input input;
   @Shadow
   public float lastYaw;
   @Shadow
   public float lastPitch;
   @Shadow
   public int ticksSinceLastPositionPacketSent;
   @Shadow
   @Final
   protected MinecraftClient client;
   @Shadow
   private boolean lastSneaking;
   @Shadow
   private boolean lastOnGround;
   @Shadow
   private boolean autoJumpEnabled;
   @Unique
   private boolean c;

   public ClientPlayerEntityMixin() {
      super(MinecraftClient.getInstance().world, MinecraftClient.getInstance().player.getGameProfile());
   }

   @Shadow
   protected abstract void sendSprintingPacket();

   @Shadow
   public abstract boolean isSneaking();

   @Shadow
   protected abstract boolean isCamera();

   @Shadow
   protected abstract void autoJump(float event456, float event457);

   @Shadow
   public abstract void tick();

   @Shadow
   protected abstract void sendMovementPackets();

   @Inject(method = "sendMovementPackets()V", at = @At("TAIL"))
   private void hookSendMovementPacketsTail(CallbackInfo callbackInfo) {
      SendMovementPacketsTailEvent sendMovementPacketsTailEvent = new SendMovementPacketsTailEvent();
      sendMovementPacketsTailEvent.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(sendMovementPacketsTailEvent);
   }

   @ModifyExpressionValue(method = "hasCollidedSoftly(Lnet/minecraft/util/math/Vec3d;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F"))
   public float hasCollidedSoftly$getYaw(float event458) {
      if ((Object)this == Mc.client.player) {
         TravelRotationEvent travelRotationEvent = new TravelRotationEvent(this.getYaw(), this.getPitch());
         EventBusImpl.INSTANCE.computeEvent2(travelRotationEvent);
         if (travelRotationEvent.isCancelled()) {
            return travelRotationEvent.event27;
         }
      }

      return event458;
   }

   @Inject(method = "sendMovementPackets()V", at = @At("HEAD"), cancellable = true)
   private void hookSendMovementPackets(CallbackInfo callbackInfo) {
      SendMovementPacketsTailEvent sendMovementPacketsTailEvent = new SendMovementPacketsTailEvent();
      sendMovementPacketsTailEvent.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(sendMovementPacketsTailEvent);
      MovementState unidentifiedHelper20 = new MovementState(
         Mc.client.player.getX(),
         Mc.client.player.getY(),
         Mc.client.player.getZ(),
         Mc.client.player.getYaw(),
         Mc.client.player.getPitch(),
         Mc.client.player.isOnGround()
      );
      EventBusImpl.INSTANCE.createEvent5(unidentifiedHelper20);
      double event459 = unidentifiedHelper20.getAmount26();
      double event460 = unidentifiedHelper20.getAmount27();
      double event461 = unidentifiedHelper20.getAmount28();
      float event462 = unidentifiedHelper20.getAmount29();
      float event463 = unidentifiedHelper20.getAmount30();
      boolean isEvent183 = unidentifiedHelper20.isFlag35();
      SendMovementPacketsEvent sendMovementPacketsEvent = new SendMovementPacketsEvent();
      EventBusImpl.INSTANCE.computeEvent2(sendMovementPacketsEvent);
      if (sendMovementPacketsEvent.isCancelled()) {
         event462 += 3.6E7F;
      }

      if (unidentifiedHelper20.isFlag38() || sendMovementPacketsEvent.isCancelled()) {
         callbackInfo.cancel();
         this.sendSprintingPacket();
         boolean isEvent184 = this.isSneaking();
         if (isEvent184 != this.lastSneaking) {
            Mode mode = isEvent184 ? Mode.PRESS_SHIFT_KEY : Mode.RELEASE_SHIFT_KEY;
            this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, mode));
            this.lastSneaking = isEvent184;
         }

         if (this.isCamera()) {
            double packet50 = event459 - this.lastX;
            double packet51 = event460 - this.lastBaseY;
            double packet52 = event461 - this.lastZ;
            double packet53 = event462 - this.lastYaw;
            double packet54 = event463 - this.lastPitch;
            this.ticksSinceLastPositionPacketSent++;
            boolean tempIsPacket = MathHelper.squaredMagnitude(packet50, packet51, packet52) > MathHelper.square(2.0E-4) || this.ticksSinceLastPositionPacketSent >= 20 || unidentifiedHelper20.isFlag37();
            boolean newIsPacket = packet53 != 0.0 || packet54 != 0.0 || unidentifiedHelper20.isFlag36();
            if (this.hasVehicle()) {
               Vec3d vec = this.getVelocity();
               this.networkHandler.sendPacket(new Full(vec.x, -999.0, vec.z, this.getYaw(), this.getPitch(), isEvent183));
               tempIsPacket = false;
            } else if (tempIsPacket && newIsPacket) {
               this.networkHandler.sendPacket(new Full(event459, event460, event461, event462, event463, isEvent183));
            } else if (tempIsPacket) {
               this.networkHandler.sendPacket(new PositionAndOnGround(event459, event460, event461, isEvent183));
            } else if (newIsPacket) {
               this.networkHandler.sendPacket(new LookAndOnGround(event462, event463, isEvent183));
            } else if (this.lastOnGround != this.isOnGround()) {
               this.networkHandler.sendPacket(new OnGroundOnly(isEvent183));
            }

            if (tempIsPacket) {
               this.lastX = event459;
               this.lastBaseY = event460;
               this.lastZ = event461;
               this.ticksSinceLastPositionPacketSent = 0;
            }

            if (newIsPacket) {
               this.lastYaw = event462;
               this.lastPitch = event463;
            }

            this.lastOnGround = isEvent183;
            this.autoJumpEnabled = (Boolean)this.client.options.getAutoJump().getValue();
         }

         sendMovementPacketsTailEvent.computeEvent63(EventPhase.otherEVENT);
         EventBusImpl.INSTANCE.computeEvent2(sendMovementPacketsTailEvent);
      }
   }

   @Inject(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;sendMovementPackets()V", ordinal = 0, shift = Shift.AFTER))
   private void hookTick(CallbackInfo callbackInfo) {
      if (!this.c) {
         TickEvent5 tickEvent5 = new TickEvent5();
         EventBusImpl.INSTANCE.computeEvent2(tickEvent5);
         if (tickEvent5.isCancelled()) {
            for (int index65 = 0; index65 < tickEvent5.getEvent44(); index65++) {
               this.c = true;
               this.tick();
               this.c = false;
               this.sendMovementPackets();
            }
         }
      }
   }

   @Inject(method = "tickMovement()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/Input;tick(ZF)V", shift = Shift.AFTER))
   private void hookTickMovementPost(CallbackInfo callbackInfo) {
      TickMovementPostEvent tickMovementPostEvent = new TickMovementPostEvent(this.input);
      EventBusImpl.INSTANCE.computeEvent2(tickMovementPostEvent);
   }

   @Inject(method = "move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V", at = @At("HEAD"), cancellable = true)
   private void hookMove(MovementType movementType, Vec3d vec, CallbackInfo callbackInfo) {
      MoveEvent moveEvent = new MoveEvent(movementType, vec);
      EventBusImpl.INSTANCE.computeEvent2(moveEvent);
      if (moveEvent.isCancelled()) {
         callbackInfo.cancel();
         double event464 = this.getX();
         double event465 = this.getZ();
         super.move(movementType, moveEvent.createMovement31());
         this.autoJump((float)(this.getX() - event464), (float)(this.getZ() - event465));
      }
   }

   @Inject(method = "pushOutOfBlocks(DD)V", at = @At("HEAD"), cancellable = true)
   private void onPushOutOfBlocks(double event466, double event467, CallbackInfo callbackInfo) {
      PushOutOfBlocksEvent pushOutOfBlocksEvent = new PushOutOfBlocksEvent();
      EventBusImpl.INSTANCE.computeEvent2(pushOutOfBlocksEvent);
      if (pushOutOfBlocksEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "setCurrentHand(Lnet/minecraft/util/Hand;)V", at = @At("HEAD"))
   private void hookSetCurrentHand(Hand hand, CallbackInfo callbackInfo) {
      SetCurrentHandEvent setCurrentHandEvent = new SetCurrentHandEvent(hand);
      EventBusImpl.INSTANCE.computeEvent2(setCurrentHandEvent);
   }

   @WrapOperation(method = "tickMovement()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;setSprinting(Z)V", ordinal = 3))
   private void hookSetSprinting(ClientPlayerEntity event468, boolean isEvent185, Operation operation) {
      SetSprintingEvent setSprintingEvent = new SetSprintingEvent();
      EventBusImpl.INSTANCE.computeEvent2(setSprintingEvent);
      if (setSprintingEvent.isCancelled()) {
         event468.setSprinting(true);
      } else {
         operation.call(new Object[]{event468, isEvent185});
      }
   }

   @WrapOperation(method = "tickNausea(Z)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;currentScreen:Lnet/minecraft/client/gui/screen/Screen;"))
   private Screen hookCurrentScreen(MinecraftClient client2, Operation operation) {
      CurrentScreenEvent currentScreenEvent = new CurrentScreenEvent();
      EventBusImpl.INSTANCE.computeEvent2(currentScreenEvent);
      return currentScreenEvent.isCancelled() ? null : (Screen)operation.call(new Object[]{client2});
   }

   @Inject(method = "getMountJumpStrength()F", at = @At("HEAD"), cancellable = true)
   private void hookGetMountJumpStrength(CallbackInfoReturnable callbackInfoReturnable) {
      GetMountJumpStrengthEvent getMountJumpStrengthEvent = new GetMountJumpStrengthEvent();
      EventBusImpl.INSTANCE.computeEvent2(getMountJumpStrengthEvent);
      if (getMountJumpStrengthEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getMountJumpStrengthEvent.getEvent6());
      }
   }

   @Inject(method = "swingHand(Lnet/minecraft/util/Hand;)V", at = @At("RETURN"))
   private void hookSwingHand(Hand hand, CallbackInfo callbackInfo) {
      SwingHandEvent swingHandEvent = new SwingHandEvent(hand);
      EventBusImpl.INSTANCE.computeEvent2(swingHandEvent);
   }

   @Inject(method = "dismountVehicle()V", at = @At("HEAD"), cancellable = true)
   private void hookDismountVehicle(CallbackInfo callbackInfo) {
      DismountVehicleEvent dismountVehicleEvent = new DismountVehicleEvent();
      EventBusImpl.INSTANCE.computeEvent2(dismountVehicleEvent);
      if (dismountVehicleEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
