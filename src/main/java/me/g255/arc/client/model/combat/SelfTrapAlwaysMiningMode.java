package me.g255.arc.client.model.combat;

public enum SelfTrapAlwaysMiningMode {
   Always,
   Mining,
   Disable;

   private static final SelfTrapAlwaysMiningMode[] otherMineTarget = createMineTarget2();

   private static SelfTrapAlwaysMiningMode[] createMineTarget2() {
      return new SelfTrapAlwaysMiningMode[]{Always, Mining, Disable};
   }
}
