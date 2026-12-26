package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.player.ApplyEatOrDrinkTransformationEvent;
import me.g255.arc.client.event.player.EquipProgressMainhandEvent;
import me.g255.arc.client.event.player.UpdateHeldItemsEvent;
import me.g255.arc.client.event.render.RenderArmEvent;
import me.g255.arc.client.event.render.RenderFirstPersonItemEvent;
import me.g255.arc.client.event.render.RenderFirstPersonItem_2Event;
import me.g255.arc.client.module.exploit.SpearFix;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
   @Shadow
   private float equipProgressMainHand;
   @Shadow
   private float equipProgressOffHand;
   @Shadow
   private float prevEquipProgressMainHand;
   @Shadow
   private float prevEquipProgressOffHand;
   @Shadow
   @Final
   private EntityRenderDispatcher entityRenderDispatcher;
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   private ItemStack mainHand;
   @Shadow
   private ItemStack offHand;

   @Inject(method = "renderArmHoldingItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IFFLnet/minecraft/util/Arm;)V", at = @At("HEAD"), cancellable = true)
   private void hookRenderArm(MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event569, float event570, float event571, Arm event572, CallbackInfo callbackInfo) {
      PlayerEntityRenderer playerEntityRenderer = (PlayerEntityRenderer)this.entityRenderDispatcher.getRenderer(this.client.player);
      RenderArmEvent renderArmEvent = new RenderArmEvent(matrices, vertexConsumerProvider, event569, event570, event571, event572, playerEntityRenderer);
      EventBusImpl.INSTANCE.computeEvent2(renderArmEvent);
      if (renderArmEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
   private void hookRenderFirstPersonItem$2(
      AbstractClientPlayerEntity event573,
      float event574,
      float event575,
      Hand hand,
      float event576,
      ItemStack stack,
      float event577,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumerProvider,
      int event578,
      CallbackInfo callbackInfo
   ) {
      RenderFirstPersonItem_2Event renderFirstPersonItem2Event = new RenderFirstPersonItem_2Event(hand, stack, event577, matrices);
      EventBusImpl.INSTANCE.computeEvent2(renderFirstPersonItem2Event);
      if (renderFirstPersonItem2Event.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
      )
   )
   private void hookRenderFirstPersonItem(
      AbstractClientPlayerEntity matrix165,
      float event579,
      float event580,
      Hand hand,
      float event581,
      ItemStack stack,
      float event582,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumerProvider,
      int event583,
      CallbackInfo callbackInfo
   ) {
      RenderFirstPersonItemEvent renderFirstPersonItemEvent = new RenderFirstPersonItemEvent(hand, stack, event582, matrices);
      EventBusImpl.INSTANCE.computeEvent2(renderFirstPersonItemEvent);
   }

   @Inject(method = "applyEatOrDrinkTransformation(Lnet/minecraft/client/util/math/MatrixStack;FLnet/minecraft/util/Arm;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/PlayerEntity;)V", at = @At("HEAD"), cancellable = true)
   private void hookApplyEatOrDrinkTransformation(MatrixStack matrices, float event584, Arm event585, ItemStack stack, PlayerEntity event586, CallbackInfo callbackInfo) {
      callbackInfo.cancel();
      float event587 = this.client.player.getItemUseTimeLeft() - event584 + 1.0F;
      float event588 = event587 / stack.getMaxUseTime(Mc.client.player);
      if (event588 < 0.8F) {
         float event589 = MathHelper.abs(MathHelper.cos(event587 / 4.0F * (float) Math.PI) * 0.1F);
         ApplyEatOrDrinkTransformationEvent applyEatOrDrinkTransformationEvent = new ApplyEatOrDrinkTransformationEvent();
         EventBusImpl.INSTANCE.computeEvent2(applyEatOrDrinkTransformationEvent);
         matrices.translate(0.0F, applyEatOrDrinkTransformationEvent.isCancelled() ? event589 * applyEatOrDrinkTransformationEvent.getEvent12() : event589, 0.0F);
      }

      float event590 = 1.0F - (float)Math.pow(event588, 27.0);
      int event591 = event585 == Arm.RIGHT ? 1 : -1;
      matrices.translate(event590 * 0.6F * event591, event590 * -0.5F, event590 * 0.0F);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(event591 * event590 * 90.0F));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(event590 * 10.0F));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(event591 * event590 * 30.0F));
   }

   @ModifyArg(method = "updateHeldItems()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;clamp(FFF)F", ordinal = 2), index = 0)
   private float hookEquipProgressMainhand(float event592) {
      EquipProgressMainhandEvent equipProgressMainhandEvent = new EquipProgressMainhandEvent();
      EventBusImpl.INSTANCE.computeEvent2(equipProgressMainhandEvent);
      float event593 = Mc.client.player.getAttackCooldownProgress(1.0F);
      float event594 = equipProgressMainhandEvent.isCancelled() ? 1.0F : event593 * event593 * event593;
      return (ItemStack.areEqual(this.mainHand, Mc.client.player.getMainHandStack()) ? event594 : 0.0F) - this.equipProgressMainHand;
   }

   @Inject(method = "updateHeldItems()V", at = @At("HEAD"), cancellable = true)
   private void hookUpdateHeldItems(CallbackInfo callbackInfo) {
      ItemStack stack = Mc.client.player.getMainHandStack();
      ItemStack event595 = Mc.client.player.getOffHandStack();
      UpdateHeldItemsEvent updateHeldItemsEvent = new UpdateHeldItemsEvent();
      EventBusImpl.INSTANCE.computeEvent2(updateHeldItemsEvent);
      if (updateHeldItemsEvent.isCancelled()) {
         callbackInfo.cancel();
         this.equipProgressMainHand = 1.0F;
         this.equipProgressOffHand = 1.0F;
         this.prevEquipProgressMainHand = 1.0F;
         this.prevEquipProgressOffHand = 1.0F;
         this.mainHand = stack;
         this.offHand = event595;
      }
   }

   @WrapOperation(method = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V", ordinal = 12))
   private void suppressNormalSwing(MatrixStack matrices, float config61, float config62, float config63, Operation operation, @Local(argsOnly = true) ItemStack stack) {
      if (!SpearFix.createTexture3().isEnabled() || !SpearFix.createTexture3().isTexture() || !SpearFix.isEvent32(stack)) {
         operation.call(new Object[]{matrices, config61, config62, config63});
      }
   }

   @WrapOperation(
      method = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V", ordinal = 8)
   )
   private void suppressSwapAnimation(
      HeldItemRenderer heldItemRenderer,
      MatrixStack matrices,
      Arm config64,
      float config65,
      Operation operation,
      @Local(argsOnly = true) AbstractClientPlayerEntity config66,
      @Local(argsOnly = true) ItemStack stack
   ) {
      if (SpearFix.createTexture3().isEnabled() && SpearFix.createTexture3().isTexture() && SpearFix.isEvent32(stack)) {
         operation.call(new Object[]{heldItemRenderer, matrices, config64, 0.0F});
      } else {
         operation.call(new Object[]{heldItemRenderer, matrices, config64, config65});
      }
   }

   @WrapOperation(
      method = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applySwingOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V")
   )
   private void spearAnimation(HeldItemRenderer heldItemRenderer, MatrixStack matrices, Arm config67, float config68, Operation operation, @Local(argsOnly = true) ItemStack stack) {
      if (SpearFix.createTexture3().isEnabled() && SpearFix.createTexture3().isTexture() && SpearFix.isEvent32(stack)) {
         if (SpearFix.crystal66 > 0.0) {
            float config69 = 1.0F - (float)MathHelper.lerp(Mc.client.getRenderTickCounter().getTickDelta(true), SpearFix.crystal67, SpearFix.crystal66) / 2.0F;
            config68 = config69;
         }

         if (config68 > 0.0F) {
            float config70 = -(MathHelper.cos((float) Math.PI * MathHelper.clamp(MathHelper.getLerpProgress(config68, 0.0F, 0.05F), 0.0F, 1.0F)) - 1.0F) / 2.0F;
            float config71 = MathHelper.clamp(MathHelper.getLerpProgress(config68, 0.05F, 0.2F), 0.0F, 1.0F);
            config71 *= config71;
            float oldYaw = MathHelper.clamp(MathHelper.getLerpProgress(config68, 0.4F, 1.0F), 0.0F, 1.0F);
            if (oldYaw < 0.5F) {
               oldYaw = oldYaw == 0.0F ? 0.0F : (float)(Math.pow(2.0, 20.0 * oldYaw - 10.0) / 2.0);
            } else {
               oldYaw = oldYaw == 1.0F ? 1.0F : (float)((2.0 - Math.pow(2.0, -20.0 * oldYaw + 10.0)) / 2.0);
            }

            matrices.translate(oldYaw * 0.1F * (config70 - config71), -0.075F * (config70 - oldYaw), 0.0F + 0.65F * (config70 - config71));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-70.0F * (config70 - oldYaw)));
            matrices.translate(0.0, 0.0, -0.25 * (oldYaw - config71));
         }
      } else {
         operation.call(new Object[]{heldItemRenderer, matrices, config67, config68});
      }
   }
}
