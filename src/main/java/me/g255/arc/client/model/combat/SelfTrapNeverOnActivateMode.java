package me.g255.arc.client.model.combat;

public enum SelfTrapNeverOnActivateMode {
   Never,
   OnActivate,
   Always;

   private static final SelfTrapNeverOnActivateMode[] value19 = createValue38();

   private static SelfTrapNeverOnActivateMode[] createValue38() {
      return new SelfTrapNeverOnActivateMode[]{Never, OnActivate, Always};
   }
}
