package me.g255.arc.client.model.render;

public enum HUDMoveHideMode {
   MOVEMENT22,
   MOVEMENT23,
   MOVEMENT24;

   private static final HUDMoveHideMode[] movement15 = createMovement8();

   private static HUDMoveHideMode[] createMovement8() {
      return new HUDMoveHideMode[]{MOVEMENT22, MOVEMENT23, MOVEMENT24};
   }
}
