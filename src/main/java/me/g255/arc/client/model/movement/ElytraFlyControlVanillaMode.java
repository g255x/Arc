package me.g255.arc.client.model.movement;

public enum ElytraFlyControlVanillaMode {
   CONTROL,
   VANILLA;

   private static final ElytraFlyControlVanillaMode[] otherMovement = createMovement25();

   private static ElytraFlyControlVanillaMode[] createMovement25() {
      return new ElytraFlyControlVanillaMode[]{CONTROL, VANILLA};
   }
}
