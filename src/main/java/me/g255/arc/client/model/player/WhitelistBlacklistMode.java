package me.g255.arc.client.model.player;

public enum WhitelistBlacklistMode {
   Whitelist,
   Blacklist,
   PLAYER2;

   private static final WhitelistBlacklistMode[] player4 = createPlayer10();

   private static WhitelistBlacklistMode[] createPlayer10() {
      return new WhitelistBlacklistMode[]{Whitelist, Blacklist, PLAYER2};
   }
}
