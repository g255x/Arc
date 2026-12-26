package me.g255.arc.client.event.render;

import net.minecraft.client.util.math.MatrixStack;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderWorldEvent extends Event {
   private final MatrixStack matrices;
   private final float event78;
   public static boolean isEvent131;

   public RenderWorldEvent(MatrixStack matrices2, float event261) {
      this.matrices = matrices2;
      this.event78 = event261;
   }

   public MatrixStack getMatrices() {
      return this.matrices;
   }

   public float computeEvent81() {
      return this.event78;
   }
}
