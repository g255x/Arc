package me.g255.arc.client.model.player;

public enum TweakMarcoOption {
   newPLAYER,
   oldPLAYER;

   private static final TweakMarcoOption[] player3 = new TweakMarcoOption[]{newPLAYER, oldPLAYER};
   private static final long player2 = 0L;

   private static TweakMarcoOption[] createPlayer2() {
      return new TweakMarcoOption[]{newPLAYER, oldPLAYER};
   }
}
