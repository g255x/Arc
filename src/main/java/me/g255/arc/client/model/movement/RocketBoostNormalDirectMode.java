package me.g255.arc.client.model.movement;

public enum RocketBoostNormalDirectMode {
   Normal,
   Direct,
   MOVEMENT8;

   private static final RocketBoostNormalDirectMode[] movement6 = createMovement26();

   private static RocketBoostNormalDirectMode[] createMovement26() {
      return new RocketBoostNormalDirectMode[]{Normal, Direct, MOVEMENT8};
   }
}
