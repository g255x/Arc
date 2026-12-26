package me.g255.arc.client.model.combat;

public enum AutoCrystalFullSemiMode {
   otherCRYSTAL,
   nextCRYSTAL,
   targetCRYSTAL;

   private static final AutoCrystalFullSemiMode[] newCrystal = createCrystal15();

   private static AutoCrystalFullSemiMode[] createCrystal15() {
      return new AutoCrystalFullSemiMode[]{otherCRYSTAL, nextCRYSTAL, targetCRYSTAL};
   }
}
