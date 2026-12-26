package me.g255.arc.client.model.player;

public enum NukerWhitelistBlacklistMode {
   WHITELIST,
   BLACKLIST,
   currentPLAYER;

   private static final NukerWhitelistBlacklistMode[] firstPlayer = createPlayer9();

   private static NukerWhitelistBlacklistMode[] createPlayer9() {
      return new NukerWhitelistBlacklistMode[]{WHITELIST, BLACKLIST, currentPLAYER};
   }
}
