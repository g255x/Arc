package me.g255.arc.client.model.player;

public enum GhostHandIgnoreTargetMode {
   IGNORE,
   TARGET;

   private static final GhostHandIgnoreTargetMode[] prevTarget = createTarget10();

   private static GhostHandIgnoreTargetMode[] createTarget10() {
      return new GhostHandIgnoreTargetMode[]{IGNORE, TARGET};
   }
}
