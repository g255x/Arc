package me.g255.arc.client.mixin;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.model.render.FastHideMode;
import me.g255.arc.client.module.exploit.SpearFix;
import me.g255.arc.client.module.render.NoRender;
import me.g255.arc.client.utils.render.ItemRendererBakedModelDirectionHelper;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin2 {
   @Unique
   private static final ItemRendererBakedModelDirectionHelper p = new ItemRendererBakedModelDirectionHelper();
   @Unique
   private ModelTransformationMode a;

   @Shadow
   public abstract void renderItem(
      ItemStack matrix174, ModelTransformationMode matrix175, boolean newIsMatrix, MatrixStack matrix176, VertexConsumerProvider matrix177, int matrix178, int matrix179, BakedModel matrix180
   );

   @Inject(method = "renderItem*", at = @At("HEAD"))
   private void getRenderType(
      ItemStack stack,
      ModelTransformationMode modelTransformationMode,
      boolean isConfig18,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumerProvider,
      int config72,
      int config73,
      BakedModel bakedModel,
      CallbackInfo callbackInfo
   ) {
      this.a = modelTransformationMode;
   }

   @ModifyVariable(method = "renderBakedItemModel(Lnet/minecraft/client/render/model/BakedModel;Lnet/minecraft/item/ItemStack;IILnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;)V", at = @At("HEAD"), index = 1, argsOnly = true, require = 0)
   private BakedModel replaceItemModelClass(BakedModel bakedModel, BakedModel bakedModel2, ItemStack stack, int config74, int config75, MatrixStack matrices, VertexConsumer vertexConsumer) {
      if (NoRender.createSetting109().isEnabled()
         && NoRender.createSetting109().items.getValue() == FastHideMode.nextMOVEMENT
         && !(Boolean)NoRender.createSetting109().sidesOfItems.getValue()
         && !stack.isEmpty()
         && !bakedModel.hasDepth()
         && this.a == ModelTransformationMode.GROUND) {
         p.setBakedModel(bakedModel);
         return p;
      } else {
         return bakedModel;
      }
   }

   @Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/world/World;III)V", at = @At("HEAD"), cancellable = true)
   private void renderItem$HEAD(
      LivingEntity living,
      ItemStack stack,
      ModelTransformationMode modelTransformationMode,
      boolean oldIsMatrix,
      MatrixStack matrices,
      VertexConsumerProvider vertexConsumerProvider,
      World world2,
      int matrix181,
      int matrix182,
      int matrix183,
      CallbackInfo callbackInfo
   ) {
      if (modelTransformationMode != ModelTransformationMode.GUI) {
         SpearFix spearFix = SpearFix.createTexture3();
         if (spearFix.isEnabled() && spearFix.isTexture() && SpearFix.isEvent32(stack)) {
            callbackInfo.cancel();
            BakedModel bakedModel = spearFix.computeTexture7(stack, true);
            this.renderItem(stack, modelTransformationMode, oldIsMatrix, matrices, vertexConsumerProvider, matrix181, matrix182, bakedModel);
         }
      }
   }

   @Inject(method = "getModel(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;I)Lnet/minecraft/client/render/model/BakedModel;", at = @At("HEAD"), cancellable = true)
   private void getModel$HEAD(ItemStack stack, World world2, LivingEntity living, int entity13, CallbackInfoReturnable callbackInfoReturnable) {
      SpearFix spearFix = SpearFix.createTexture3();
      if (spearFix.isEnabled() && spearFix.isTexture() && SpearFix.isEvent32(stack)) {
         callbackInfoReturnable.setReturnValue(spearFix.computeTexture7(stack, false));
      }
   }
}
