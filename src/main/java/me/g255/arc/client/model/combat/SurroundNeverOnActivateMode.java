package me.g255.arc.client.model.combat;

public enum SurroundNeverOnActivateMode {
   Never,
   OnActivate,
   Always;

   private static final SurroundNeverOnActivateMode[] nextSurroundBlock = createSurroundBlock8();

   private static SurroundNeverOnActivateMode[] createSurroundBlock8() {
      return new SurroundNeverOnActivateMode[]{Never, OnActivate, Always};
   }
}
