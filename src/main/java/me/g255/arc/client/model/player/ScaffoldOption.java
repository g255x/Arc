package me.g255.arc.client.model.player;

public enum ScaffoldOption {
   lastPLAYER,
   firstPLAYER,
   tempPLAYER;

   private static final ScaffoldOption[] oldPlayer = new ScaffoldOption[]{lastPLAYER, firstPLAYER, tempPLAYER};
   private static final long newPlayer = 0L;

   private static ScaffoldOption[] createPlayer13() {
      return new ScaffoldOption[]{lastPLAYER, firstPLAYER, tempPLAYER};
   }
}
