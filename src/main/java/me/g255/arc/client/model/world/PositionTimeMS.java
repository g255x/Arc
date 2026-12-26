package me.g255.arc.client.model.world;

import net.minecraft.util.math.Vec3d;

public record PositionTimeMS(Vec3d position, long timeMS, int teleportID) {
   public long getPosition13() {
      return System.currentTimeMillis() - this.timeMS;
   }
}
