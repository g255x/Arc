package me.g255.arc.client.model.player;

public enum ChestStealerEarlyLateMode {
   Early,
   otherPLAYER,
   nextPLAYER;

   private static final ChestStealerEarlyLateMode[] otherPlayer = createPlayer5();

   private static ChestStealerEarlyLateMode[] createPlayer5() {
      return new ChestStealerEarlyLateMode[]{Early, otherPLAYER, nextPLAYER};
   }
}
