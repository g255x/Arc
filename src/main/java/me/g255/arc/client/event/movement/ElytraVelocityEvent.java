package me.g255.arc.client.event.movement;

import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class ElytraVelocityEvent extends Event {
   private final Vec3d vec;
   public static boolean dq;

   public ElytraVelocityEvent(Vec3d vec2) {
      this.vec = vec2;
   }

   public Vec3d getVec() {
      return this.vec;
   }
}
