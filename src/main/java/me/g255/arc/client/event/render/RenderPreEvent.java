package me.g255.arc.client.event.render;

import java.util.List;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderPreEvent extends Event {
   public final LivingEntityRenderer livingEntityRenderer;
   public final LivingEntity living;
   public final float event75;
   public final float event76;
   public final MatrixStack matrices;
   public final VertexConsumerProvider vertexConsumerProvider;
   public final int event77;
   public final RenderLayer renderLayer;
   public final EntityModel entityModel;
   public final List list;
   public static boolean y;

   public RenderPreEvent(
      LivingEntityRenderer livingEntityRenderer2,
      LivingEntity living2,
      float event257,
      float event258,
      MatrixStack matrices2,
      VertexConsumerProvider vertexConsumerProvider2,
      int event259,
      EntityModel entityModel2,
      RenderLayer renderLayer2,
      List event260
   ) {
      this.livingEntityRenderer = livingEntityRenderer2;
      this.living = living2;
      this.event75 = event257;
      this.event76 = event258;
      this.matrices = matrices2;
      this.vertexConsumerProvider = vertexConsumerProvider2;
      this.event77 = event259;
      this.entityModel = entityModel2;
      this.renderLayer = renderLayer2;
      this.list = event260;
   }
}
