package me.g255.arc.client.event.movement;

import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class ElytraVelocityEvent extends Event {
   private final Vec3d vec;
   public static boolean isEvent60;

   public ElytraVelocityEvent(Vec3d event167) {
      this.vec = event167;
   }

   public Vec3d getVec() {
      return this.vec;
   }
}
