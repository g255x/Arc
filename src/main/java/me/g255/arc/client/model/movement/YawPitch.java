package me.g255.arc.client.model.movement;

public record YawPitch(double x, double y, double z, float otherYaw, float pitch) {
   public float getYaw() {
      return this.otherYaw;
   }
}
