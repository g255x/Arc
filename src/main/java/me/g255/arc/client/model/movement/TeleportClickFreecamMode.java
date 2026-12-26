package me.g255.arc.client.model.movement;

public enum TeleportClickFreecamMode {
   Click,
   Freecam;

   private static final TeleportClickFreecamMode[] movement10 = createMovement3();

   private static TeleportClickFreecamMode[] createMovement3() {
      return new TeleportClickFreecamMode[]{Click, Freecam};
   }
}
