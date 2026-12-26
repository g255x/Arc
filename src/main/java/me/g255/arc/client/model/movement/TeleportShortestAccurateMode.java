package me.g255.arc.client.model.movement;

public enum TeleportShortestAccurateMode {
   Shortest,
   Accurate,
   Longest;

   private static final TeleportShortestAccurateMode[] movement12 = createMovement12();

   private static TeleportShortestAccurateMode[] createMovement12() {
      return new TeleportShortestAccurateMode[]{Shortest, Accurate, Longest};
   }
}
