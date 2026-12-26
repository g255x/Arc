package me.g255.arc.client.event.render;

import net.minecraft.client.util.math.MatrixStack;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class BobViewEvent extends Event {
   private final MatrixStack matrices;
   private final float event50;
   private float event51;

   public BobViewEvent(MatrixStack matrices2, float event223) {
      this.matrices = matrices2;
      this.event50 = event223;
   }

   public float computeEvent20() {
      return this.event51;
   }

   public void computeEvent21(float event224) {
      this.event51 = event224;
   }

   public MatrixStack getMatrices() {
      return this.matrices;
   }

   public float computeMatrix6() {
      return this.event50;
   }
}
