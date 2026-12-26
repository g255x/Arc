package me.g255.arc.client.model.combat;

public enum AutoCrystalNormalStrictMode {
   NORMAL,
   STRICT,
   tempCRYSTAL;

   private static final AutoCrystalNormalStrictMode[] crystal5 = createCrystal18();

   private static AutoCrystalNormalStrictMode[] createCrystal18() {
      return new AutoCrystalNormalStrictMode[]{NORMAL, STRICT, tempCRYSTAL};
   }
}
