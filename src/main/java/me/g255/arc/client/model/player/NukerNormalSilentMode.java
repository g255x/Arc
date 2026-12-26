package me.g255.arc.client.model.player;

public enum NukerNormalSilentMode {
   NORMAL,
   SILENT,
   SILENT_ALT,
   prevPLAYER;

   private static final NukerNormalSilentMode[] currentPlayer = createPlayer6();

   private static NukerNormalSilentMode[] createPlayer6() {
      return new NukerNormalSilentMode[]{NORMAL, SILENT, SILENT_ALT, prevPLAYER};
   }
}
