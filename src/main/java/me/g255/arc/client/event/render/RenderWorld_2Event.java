package me.g255.arc.client.event.render;

import net.minecraft.client.util.math.MatrixStack;
import me.g255.arc.client.event.Event;

public class RenderWorld_2Event extends Event {
   private final MatrixStack matrices;
   private final float event80;

   public RenderWorld_2Event(MatrixStack matrices2, float event263) {
      this.matrices = matrices2;
      this.event80 = event263;
   }

   public MatrixStack getMatrices() {
      return this.matrices;
   }

   public float computeEvent52() {
      return this.event80;
   }
}
