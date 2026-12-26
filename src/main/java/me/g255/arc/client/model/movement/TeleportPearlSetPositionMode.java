package me.g255.arc.client.model.movement;

public enum TeleportPearlSetPositionMode {
   Pearl,
   SetPosition,
   Vanilla,
   MOVEMENT16;

   private static final TeleportPearlSetPositionMode[] movement11 = createMovement9();

   private static TeleportPearlSetPositionMode[] createMovement9() {
      return new TeleportPearlSetPositionMode[]{Pearl, SetPosition, Vanilla, MOVEMENT16};
   }
}
