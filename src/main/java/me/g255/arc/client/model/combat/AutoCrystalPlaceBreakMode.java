package me.g255.arc.client.model.combat;

public enum AutoCrystalPlaceBreakMode {
   PLACE,
   BREAK,
   ROTATE,
   newCRYSTAL,
   oldCRYSTAL,
   CRYSTAL2,
   RENDER;

   private static final AutoCrystalPlaceBreakMode[] crystal6 = createCrystal4();

   public boolean isCrystal() {
      boolean isCrystal48;
      if (this == PLACE) {
         isCrystal48 = true;
      } else {
         isCrystal48 = false;
      }

      return isCrystal48;
   }

   public boolean isFlag2() {
      boolean isFlag87;
      if (this == BREAK) {
         isFlag87 = true;
      } else {
         isFlag87 = false;
      }

      return isFlag87;
   }

   public boolean isFlag3() {
      boolean isFlag88;
      if (this == ROTATE) {
         isFlag88 = true;
      } else {
         isFlag88 = false;
      }

      return isFlag88;
   }

   public boolean isFlag4() {
      boolean isFlag89;
      if (this == newCRYSTAL) {
         isFlag89 = true;
      } else {
         isFlag89 = false;
      }

      return isFlag89;
   }

   public boolean isFlag5() {
      boolean isFlag90;
      if (this == oldCRYSTAL) {
         isFlag90 = true;
      } else {
         isFlag90 = false;
      }

      return isFlag90;
   }

   public boolean isFlag6() {
      boolean isFlag91;
      if (this == CRYSTAL2) {
         isFlag91 = true;
      } else {
         isFlag91 = false;
      }

      return isFlag91;
   }

   public boolean isCrystal2() {
      boolean isCrystal49;
      if (this == RENDER) {
         isCrystal49 = true;
      } else {
         isCrystal49 = false;
      }

      return isCrystal49;
   }

   private static AutoCrystalPlaceBreakMode[] createCrystal4() {
      return new AutoCrystalPlaceBreakMode[]{PLACE, BREAK, ROTATE, newCRYSTAL, oldCRYSTAL, CRYSTAL2, RENDER};
   }
}
