package me.g255.arc.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.EnderDragonEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.RenderEvent3;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(EndCrystalEntityRenderer.class)
public abstract class EndCrystalEntityRendererMixin extends EntityRenderer {
   @Shadow
   @Final
   private static RenderLayer END_CRYSTAL;
   @Shadow
   @Final
   private static float SINE_45_DEGREES;
   @Shadow
   @Final
   public ModelPart core;
   @Shadow
   @Final
   public ModelPart frame;
   @Shadow
   @Final
   public ModelPart bottom;

   protected EndCrystalEntityRendererMixin(Context context) {
      super(context);
   }

   @Inject(method = "render(Lnet/minecraft/entity/decoration/EndCrystalEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
   private void hookRender(EndCrystalEntity endCrystalEntity, float crystal135, float crystal136, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int crystal137, CallbackInfo callbackInfo) {
      RenderEvent3 renderEvent3 = new RenderEvent3(endCrystalEntity, crystal135, crystal136, matrices, crystal137, this.core, this.frame, this.dispatcher);
      EventBusImpl.INSTANCE.computeEvent2(renderEvent3);
      callbackInfo.cancel();
      if (!renderEvent3.isCancelled()) {
         if (renderEvent3.nextIsCrystal) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(1.0F, -2000000.0F);
         }

         matrices.push();
         float crystal138 = !renderEvent3.isEntity21() ? -1.2F : EndCrystalEntityRenderer.getYOffset(endCrystalEntity, crystal136);
         crystal138 += renderEvent3.lastCrystal;
         float crystal139 = (endCrystalEntity.endCrystalAge + crystal136) * renderEvent3.getCrystal3() * 3.0F;
         VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(END_CRYSTAL);
         matrices.push();
         matrices.scale(renderEvent3.getAmount39(), renderEvent3.getAmount39(), renderEvent3.getAmount39());
         matrices.scale(2.0F, 2.0F, 2.0F);
         matrices.translate(0.0F, -0.5F, 0.0F);
         int crystal140 = OverlayTexture.DEFAULT_UV;
         if (endCrystalEntity.shouldShowBottom()) {
            this.bottom.render(matrices, vertexConsumer, crystal137, crystal140);
         }

         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(crystal139));
         matrices.translate(0.0F, 1.5F + crystal138 / 2.0F, 0.0F);
         matrices.multiply(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SINE_45_DEGREES, 0.0F, SINE_45_DEGREES));
         this.frame.render(matrices, vertexConsumer, crystal137, crystal140);
         matrices.scale(0.875F, 0.875F, 0.875F);
         matrices.multiply(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SINE_45_DEGREES, 0.0F, SINE_45_DEGREES));
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(crystal139));
         this.frame.render(matrices, vertexConsumer, crystal137, crystal140);
         matrices.scale(0.875F, 0.875F, 0.875F);
         matrices.multiply(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SINE_45_DEGREES, 0.0F, SINE_45_DEGREES));
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(crystal139));
         this.core.render(matrices, vertexConsumer, crystal137, crystal140);
         matrices.scale(1.0F / renderEvent3.getAmount39(), 1.0F / renderEvent3.getAmount39(), 1.0F / renderEvent3.getAmount39());
         matrices.pop();
         matrices.pop();
         BlockPos pos = endCrystalEntity.getBeamTarget();
         if (pos != null) {
            float crystal141 = pos.getX() + 0.5F;
            float crystal142 = pos.getY() + 0.5F;
            float crystal143 = pos.getZ() + 0.5F;
            float crystal144 = (float)(crystal141 - endCrystalEntity.getX());
            float crystal145 = (float)(crystal142 - endCrystalEntity.getY());
            float crystal146 = (float)(crystal143 - endCrystalEntity.getZ());
            matrices.translate(crystal144, crystal145, crystal146);
            EnderDragonEntityRenderer.renderCrystalBeam(-crystal144, -crystal145 + crystal138, -crystal146, crystal136, endCrystalEntity.endCrystalAge, matrices, vertexConsumerProvider, crystal137);
         }

         super.render(endCrystalEntity, crystal135, crystal136, matrices, vertexConsumerProvider, crystal137);
         RenderSystem.polygonOffset(1.0F, 2000000.0F);
         RenderSystem.disablePolygonOffset();
      }
   }
}
