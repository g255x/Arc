package me.g255.arc.client.event.render;

import net.minecraft.client.util.math.MatrixStack;
import me.g255.arc.client.event.Event;

public class RenderWorldEvent2 extends Event {
   private final MatrixStack matrices;
   private final float event79;
   public static boolean isEvent132;

   public RenderWorldEvent2(MatrixStack matrices2, float event262) {
      this.matrices = matrices2;
      this.event79 = event262;
   }

   public MatrixStack getMatrices() {
      return this.matrices;
   }

   public float computeEvent43() {
      return this.event79;
   }
}
