package me.g255.arc.client.event.movement;

import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.UnknownEvent8;

@CancellableEvent
public class TravelHeadEvent extends UnknownEvent8 {
   private final Vec3d vec;
   public static boolean isEvent69;

   public TravelHeadEvent(Vec3d event174) {
      this.vec = event174;
   }

   public Vec3d getVec() {
      return this.vec;
   }
}
