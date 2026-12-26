package me.g255.arc.client.model.movement;

public enum ElytraFlyStaticTimerMode {
   Static,
   Timer,
   targetMOVEMENT;

   private static final ElytraFlyStaticTimerMode[] nextMovement = createMovement18();

   private static ElytraFlyStaticTimerMode[] createMovement18() {
      return new ElytraFlyStaticTimerMode[]{Static, Timer, targetMOVEMENT};
   }
}
