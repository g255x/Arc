package me.g255.arc.client.model;

public enum NoneNormalMode {
   NONENORMALMODE,
   Normal,
   SetAir;

   private static final NoneNormalMode[] lastValue = createValue54();

   public boolean isFlag47() {
      boolean isFlag94;
      if (this == Normal) {
         isFlag94 = true;
      } else {
         isFlag94 = false;
      }

      return isFlag94;
   }

   public boolean isFlag48() {
      boolean isFlag95;
      if (this == SetAir) {
         isFlag95 = true;
      } else {
         isFlag95 = false;
      }

      return isFlag95;
   }

   private static NoneNormalMode[] createValue54() {
      return new NoneNormalMode[]{NONENORMALMODE, Normal, SetAir};
   }
}
