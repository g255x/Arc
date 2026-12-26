package me.g255.arc.client.model.combat;

public enum SurroundAlwaysMiningMode {
   Always,
   Mining,
   Disable;

   private static final SurroundAlwaysMiningMode[] otherSurroundBlock = createSurroundBlock4();

   private static SurroundAlwaysMiningMode[] createSurroundBlock4() {
      return new SurroundAlwaysMiningMode[]{Always, Mining, Disable};
   }
}
