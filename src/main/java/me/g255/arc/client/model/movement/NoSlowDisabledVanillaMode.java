package me.g255.arc.client.model.movement;

public enum NoSlowDisabledVanillaMode {
   Disabled,
   Vanilla,
   MOVEMENT2,
   GrimMineable;

   private static final NoSlowDisabledVanillaMode[] movement3 = createMovement20();

   private static NoSlowDisabledVanillaMode[] createMovement20() {
      return new NoSlowDisabledVanillaMode[]{Disabled, Vanilla, MOVEMENT2, GrimMineable};
   }
}
