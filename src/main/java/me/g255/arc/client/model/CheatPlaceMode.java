package me.g255.arc.client.model;

public enum CheatPlaceMode {
   CHEAT,
   PLACE,
   ATTACK,
   ROTATE;

   private static final CheatPlaceMode[] otherTarget = createTarget16();

   public boolean isTarget8() {
      boolean nextIsTarget;
      if (this == CHEAT) {
         nextIsTarget = true;
      } else {
         nextIsTarget = false;
      }

      return nextIsTarget;
   }

   public boolean isFlag61() {
      boolean isFlag86;
      if (this == PLACE) {
         isFlag86 = true;
      } else {
         isFlag86 = false;
      }

      return isFlag86;
   }

   public boolean isTarget9() {
      boolean targetIsTarget;
      if (this == ATTACK) {
         targetIsTarget = true;
      } else {
         targetIsTarget = false;
      }

      return targetIsTarget;
   }

   public boolean isTarget10() {
      boolean prevIsTarget;
      if (this == ROTATE) {
         prevIsTarget = true;
      } else {
         prevIsTarget = false;
      }

      return prevIsTarget;
   }

   private static CheatPlaceMode[] createTarget16() {
      return new CheatPlaceMode[]{CHEAT, PLACE, ATTACK, ROTATE};
   }
}
