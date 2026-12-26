package me.g255.arc.client.model.movement;

public enum VelocityNormalGrimMode {
   NORMAL,
   VELOCITY;

   private static final VelocityNormalGrimMode[] otherVelocity = createVelocity2();

   private static VelocityNormalGrimMode[] createVelocity2() {
      return new VelocityNormalGrimMode[]{NORMAL, VELOCITY};
   }
}
