package me.g255.arc.client.model.player;

public enum FastPlaceWhitelistBlacklistMode {
   WHITELIST,
   BLACKLIST,
   targetPLAYER;

   private static final FastPlaceWhitelistBlacklistMode[] targetPlayer = createPlayer12();

   private static FastPlaceWhitelistBlacklistMode[] createPlayer12() {
      return new FastPlaceWhitelistBlacklistMode[]{WHITELIST, BLACKLIST, targetPLAYER};
   }
}
