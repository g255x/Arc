package me.g255.arc.client.model.combat;

public enum AutoCrystalNoneBypassMode {
   prevCRYSTAL,
   Bypass;

   private static final AutoCrystalNoneBypassMode[] crystal2 = createCrystal20();

   private static AutoCrystalNoneBypassMode[] createCrystal20() {
      return new AutoCrystalNoneBypassMode[]{prevCRYSTAL, Bypass};
   }
}
