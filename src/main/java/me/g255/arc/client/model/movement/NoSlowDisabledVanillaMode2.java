package me.g255.arc.client.model.movement;

public enum NoSlowDisabledVanillaMode2 {
   Disabled,
   Vanilla,
   MOVEMENT3,
   MOVEMENT4,
   MOVEMENT5,
   GrimLegacy;

   private static final NoSlowDisabledVanillaMode2[] movement4 = createValue3();

   private static NoSlowDisabledVanillaMode2[] createValue3() {
      return new NoSlowDisabledVanillaMode2[]{Disabled, Vanilla, MOVEMENT3, MOVEMENT4, MOVEMENT5, GrimLegacy};
   }
}
