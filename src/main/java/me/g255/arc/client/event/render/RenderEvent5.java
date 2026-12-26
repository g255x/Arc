package me.g255.arc.client.event.render;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import me.g255.arc.client.event.Event;

public class RenderEvent5 extends Event {
   public final Entity entity;
   public final double event65;
   public final double event66;
   public final double event67;
   public final float event68;
   public final float event69;
   public final MatrixStack matrices;
   public final VertexConsumerProvider vertexConsumerProvider;

   public RenderEvent5(Entity event242, double event243, double event244, double event245, float event246, float event247, MatrixStack matrices2, VertexConsumerProvider vertexConsumerProvider2) {
      this.entity = event242;
      this.event65 = event243;
      this.event66 = event244;
      this.event67 = event245;
      this.event68 = event246;
      this.event69 = event247;
      this.matrices = matrices2;
      this.vertexConsumerProvider = vertexConsumerProvider2;
   }
}
