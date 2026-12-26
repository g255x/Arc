package me.g255.arc.client.model.render;

public enum HUDLegacyMoveHideMode {
   MOVEMENT19,
   MOVEMENT20,
   MOVEMENT21;

   private static final HUDLegacyMoveHideMode[] movement14 = createMovement21();

   private static HUDLegacyMoveHideMode[] createMovement21() {
      return new HUDLegacyMoveHideMode[]{MOVEMENT19, MOVEMENT20, MOVEMENT21};
   }
}
