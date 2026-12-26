package me.g255.arc.client.model.world;

public enum SetPositionVanillaMode {
   SetPosition,
   Vanilla,
   POSITION;

   private static final SetPositionVanillaMode[] otherPosition = createPosition17();

   private static SetPositionVanillaMode[] createPosition17() {
      return new SetPositionVanillaMode[]{SetPosition, Vanilla, POSITION};
   }
}
