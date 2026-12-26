package me.g255.arc.client.model.combat;

public enum SurroundVanillaSequentialMode {
   VANILLA,
   SEQUENTIAL;

   private static final SurroundVanillaSequentialMode[] targetSurroundBlock = createSurroundBlock7();

   private static SurroundVanillaSequentialMode[] createSurroundBlock7() {
      return new SurroundVanillaSequentialMode[]{VANILLA, SEQUENTIAL};
   }
}
