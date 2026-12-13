package me.g255.arc.client.event.movement;

import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.UnknownEvent8;

@UnidentifiedInterface2
public class TravelHeadEvent extends UnknownEvent8 {
   private final Vec3d vec;
   public static boolean r;

   public TravelHeadEvent(Vec3d vec2) {
      this.vec = vec2;
   }

   public Vec3d getVec() {
      return this.vec;
   }
}
