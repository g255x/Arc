package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.border.WorldBorder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.combat.AttackBlockEvent;
import me.g255.arc.client.event.player.InteractItemEvent;
import me.g255.arc.client.event.player.StackEvent;
import me.g255.arc.client.event.player.SyncSelectedSlotEvent;
import me.g255.arc.client.event.player.UseEvent;
import me.g255.arc.client.event.world.BreakBlockEvent;
import me.g255.arc.client.event.world.CancelBlockBreakingEvent;
import me.g255.arc.client.event.world.InteractBlockEvent;
import me.g255.arc.client.event.world.InteractBlock_2Event;
import me.g255.arc.client.event.world.MiningCooldownFixEvent;
import me.g255.arc.client.event.world.RedirectInteractBlockInternal_shouldCancelInteractionEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
   @Final
   @Shadow
   private MinecraftClient client;
   @Shadow
   private GameMode gameMode;
   @Shadow
   private int blockBreakingCooldown;

   @Shadow
   protected abstract void syncSelectedSlot();

   @Shadow
   protected abstract void sendSequencedPacket(ClientWorld event469, SequencedPacketCreator event470);

   @WrapOperation(
      method = "isCurrentlyBreaking(Lnet/minecraft/util/math/BlockPos;)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;areItemsAndComponentsEqual(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z")
   )
   private boolean stack(ItemStack oldMineTarget, ItemStack mineTarget2, Operation operation) {
      StackEvent stackEvent = new StackEvent();
      EventBusImpl.INSTANCE.computeEvent2(stackEvent);
      return stackEvent.isCancelled() ? true : (Boolean)operation.call(new Object[]{oldMineTarget, mineTarget2});
   }

   @Inject(method = "updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z", at = @At("HEAD"))
   private void MiningCooldownFix(BlockPos pos, Direction direction, CallbackInfoReturnable callbackInfoReturnable) {
      MiningCooldownFixEvent miningCooldownFixEvent = new MiningCooldownFixEvent();
      EventBusImpl.INSTANCE.computeEvent2(miningCooldownFixEvent);
      if (miningCooldownFixEvent.isCancelled()) {
         this.blockBreakingCooldown = 0;
      }
   }

   @Inject(method = "cancelBlockBreaking()V", at = @At("HEAD"), cancellable = true)
   private void hookCancelBlockBreaking(CallbackInfo callbackInfo) {
      CancelBlockBreakingEvent cancelBlockBreakingEvent = new CancelBlockBreakingEvent();
      EventBusImpl.INSTANCE.computeEvent2(cancelBlockBreakingEvent);
      if (cancelBlockBreakingEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z", at = @At("HEAD"), cancellable = true)
   private void hookAttackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable callbackInfoReturnable) {
      BlockState state = this.client.world.getBlockState(pos);
      AttackBlockEvent attackBlockEvent = new AttackBlockEvent(pos, state, direction);
      EventBusImpl.INSTANCE.computeEvent2(attackBlockEvent);
      if (attackBlockEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Inject(method = "interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;", at = @At("HEAD"), cancellable = true)
   private void hookInteractBlock(ClientPlayerEntity event471, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable callbackInfoReturnable) {
      InteractBlockEvent interactBlockEvent = new InteractBlockEvent(event471, hand, blockHitResult);
      EventBusImpl.INSTANCE.computeEvent2(interactBlockEvent);
      if (interactBlockEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(ActionResult.SUCCESS);
         callbackInfoReturnable.cancel();
      }
   }

   @Redirect(method = "interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/border/WorldBorder;contains(Lnet/minecraft/util/math/BlockPos;)Z"))
   private boolean hookInteractBlock$2(WorldBorder worldBorder, BlockPos pos) {
      InteractBlock_2Event interactBlock2Event = new InteractBlock_2Event();
      EventBusImpl.INSTANCE.computeEvent2(interactBlock2Event);
      return interactBlock2Event.isCancelled() ? true : worldBorder.contains(pos);
   }

   @Inject(method = "breakBlock(Lnet/minecraft/util/math/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
   private void hookBreakBlock(BlockPos pos, CallbackInfoReturnable callbackInfoReturnable) {
      BreakBlockEvent breakBlockEvent = new BreakBlockEvent(pos);
      EventBusImpl.INSTANCE.computeEvent2(breakBlockEvent);
      if (breakBlockEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(false);
         callbackInfoReturnable.cancel();
      }
   }

   @Inject(method = "interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;", at = @At("HEAD"), cancellable = true)
   public void hookInteractItem(PlayerEntity mineTarget3, Hand hand, CallbackInfoReturnable callbackInfoReturnable) {
      if (this.gameMode != GameMode.SPECTATOR) {
         InteractItemEvent interactItemEvent = new InteractItemEvent(hand);
         EventBusImpl.INSTANCE.computeEvent2(interactItemEvent);
         if (interactItemEvent.isCancelled()) {
            callbackInfoReturnable.setReturnValue(ActionResult.PASS);
         }
      }
   }

   @Redirect(method = "interactBlockInternal(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;shouldCancelInteraction()Z"))
   private boolean hookRedirectInteractBlockInternal$shouldCancelInteraction(ClientPlayerEntity event472) {
      RedirectInteractBlockInternal_shouldCancelInteractionEvent redirectInteractBlockInternalshouldCancelInteractionEvent = new RedirectInteractBlockInternal_shouldCancelInteractionEvent();
      EventBusImpl.INSTANCE.computeEvent2(redirectInteractBlockInternalshouldCancelInteractionEvent);
      return event472.isSneaking() || redirectInteractBlockInternalshouldCancelInteractionEvent.isCancelled();
   }

   @WrapOperation(
      method = "interactBlockInternal(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getStackInHand(Lnet/minecraft/util/Hand;)Lnet/minecraft/item/ItemStack;")
   )
   private ItemStack hookRedirectInteractBlockInternal$getStackInHand(ClientPlayerEntity event473, Hand hand, Operation operation) {
      if (hand.equals(Hand.OFF_HAND)) {
         return (ItemStack)operation.call(new Object[]{event473, hand});
      }

      UseEvent useEvent = new UseEvent();
      EventBusImpl.INSTANCE.computeEvent2(useEvent);
      return useEvent.isCancelled() ? useEvent.getStack() : (ItemStack)operation.call(new Object[]{event473, hand});
   }

   @WrapOperation(method = "interactBlockInternal(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isEmpty()Z", ordinal = 0))
   private boolean hookRedirectInteractBlockInternal$getMainHandStack(ItemStack event474, Operation operation) {
      UseEvent useEvent = new UseEvent();
      EventBusImpl.INSTANCE.computeEvent2(useEvent);
      return useEvent.isCancelled() ? useEvent.getStack().isEmpty() : (Boolean)operation.call(new Object[]{event474});
   }

   @Inject(method = "syncSelectedSlot()V", at = @At("HEAD"), cancellable = true)
   private void hookSyncSelectedSlot(CallbackInfo callbackInfo) {
      SyncSelectedSlotEvent syncSelectedSlotEvent = new SyncSelectedSlotEvent();
      EventBusImpl.INSTANCE.computeEvent2(syncSelectedSlotEvent);
      if (syncSelectedSlotEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
