package me.g255.arc.client.mixin;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.RenderEvent7;
import me.g255.arc.client.model.render.FastHideMode;
import me.g255.arc.client.module.render.NoRender;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin extends EntityRenderer {
   @Final
   @Shadow
   private ItemRenderer itemRenderer;
   @Final
   @Shadow
   private Random random;

   protected ItemEntityRendererMixin(Context context) {
      super(context);
   }

   @Unique
   private static int getRenderedAmount(ItemStack stack) {
      int entity12 = stack.getCount();
      if (entity12 <= 1) {
         return 1;
      } else if (entity12 <= 16) {
         return 2;
      } else if (entity12 <= 32) {
         return 3;
      } else {
         return entity12 <= 48 ? 4 : 5;
      }
   }

   @Inject(method = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
   private void hookRender(ItemEntity itemEntity, float event608, float event609, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event610, CallbackInfo callbackInfo) {
      RenderEvent7 renderEvent7 = new RenderEvent7(itemEntity);
      EventBusImpl.INSTANCE.computeEvent2(renderEvent7);
      if (renderEvent7.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "render*", at = @At("HEAD"), cancellable = true)
   public void render(ItemEntity itemEntity, float event611, float event612, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event613, CallbackInfo callbackInfo) {
      if (NoRender.createSetting109().isEnabled() && NoRender.createSetting109().items.getValue() == FastHideMode.nextMOVEMENT) {
         matrices.push();
         ItemStack stack = itemEntity.getStack();
         long event614 = stack.isEmpty() ? 187L : Item.getRawId(stack.getItem()) + stack.getDamage();
         this.random.setSeed(event614);
         BakedModel bakedModel = this.itemRenderer.getModel(stack, itemEntity.getWorld(), null, itemEntity.getId());
         boolean tempIsMatrix = bakedModel.hasDepth();
         this.shadowRadius = (Boolean)NoRender.createSetting109().castShadow.getValue() ? 0.15F : 0.0F;
         float matrix166 = MathHelper.sin((itemEntity.getItemAge() + event612) / 10.0F + itemEntity.uniqueOffset) * 0.1F + 0.1F;
         float matrix167 = bakedModel.getTransformation().getTransformation(ModelTransformationMode.GROUND).scale.y();
         matrices.translate(0.0F, matrix166 + 0.25F * matrix167, 0.0F);
         matrices.multiply(this.dispatcher.getRotation());
         float yaw2 = bakedModel.getTransformation().ground.scale.x();
         float yaw3 = bakedModel.getTransformation().ground.scale.y();
         float yaw4 = bakedModel.getTransformation().ground.scale.z();
         int yaw5 = getRenderedAmount(stack);
         if (!tempIsMatrix) {
            float yaw6 = -0.0F * (yaw5 - 1) * 0.5F * yaw2;
            float yaw7 = -0.0F * (yaw5 - 1) * 0.5F * yaw3;
            float yaw8 = -0.09375F * (yaw5 - 1) * 0.5F * yaw4;
            matrices.translate(yaw6, yaw7, yaw8);
         }

         for (int index67 = 0; index67 < yaw5; index67++) {
            matrices.push();
            if (index67 > 0) {
               if (tempIsMatrix) {
                  float texture18 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                  float texture19 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                  float texture20 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                  matrices.translate(texture18, texture19, texture20);
               } else {
                  float texture21 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                  float texture22 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                  matrices.translate(texture21, texture22, 0.0F);
               }
            }

            this.itemRenderer.renderItem(stack, ModelTransformationMode.GROUND, false, matrices, vertexConsumerProvider, event613, OverlayTexture.DEFAULT_UV, bakedModel);
            matrices.pop();
            if (!tempIsMatrix) {
               matrices.translate(0.0F * yaw2, 0.0F * yaw3, 0.0425F * yaw4);
            }
         }

         matrices.pop();
         super.render(itemEntity, event611, event612, matrices, vertexConsumerProvider, event613);
         callbackInfo.cancel();
      }
   }
}
