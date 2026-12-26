package me.g255.arc.client.model.combat;

public enum AutoCrystalNormalSilentMode {
   NORMAL,
   SILENT,
   firstCRYSTAL;

   private static final AutoCrystalNormalSilentMode[] crystal4 = createCrystal22();

   private static AutoCrystalNormalSilentMode[] createCrystal22() {
      return new AutoCrystalNormalSilentMode[]{NORMAL, SILENT, firstCRYSTAL};
   }
}
