package me.g255.arc.client.event.render;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderArmEvent extends Event {
   public final MatrixStack matrices;
   public final VertexConsumerProvider vertexConsumerProvider;
   public final int event57;
   public final Arm event56;
   public final float event58;
   public final float event59;
   public final PlayerEntityRenderer playerEntityRenderer;

   public RenderArmEvent(MatrixStack matrices2, VertexConsumerProvider vertexConsumerProvider2, int event231, float event232, float event233, Arm event234, PlayerEntityRenderer playerEntityRenderer2) {
      this.matrices = matrices2;
      this.vertexConsumerProvider = vertexConsumerProvider2;
      this.event57 = event231;
      this.event58 = event232;
      this.event59 = event233;
      this.event56 = event234;
      this.playerEntityRenderer = playerEntityRenderer2;
   }
}
