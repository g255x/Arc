package me.g255.arc.client.model.player;

public enum ScaffoldNormalGreatestMode {
   NORMAL,
   GREATEST;

   private static final ScaffoldNormalGreatestMode[] tempPlayer = createPlayer4();

   private static ScaffoldNormalGreatestMode[] createPlayer4() {
      return new ScaffoldNormalGreatestMode[]{NORMAL, GREATEST};
   }
}
