package me.g255.arc.client.model;

public enum AntiPortalNetherOverworldMode {
   NETHER,
   OVERWORLD,
   WORLD;

   private static final AntiPortalNetherOverworldMode[] otherWorld = createWorld2();

   private static AntiPortalNetherOverworldMode[] createWorld2() {
      return new AntiPortalNetherOverworldMode[]{NETHER, OVERWORLD, WORLD};
   }
}
