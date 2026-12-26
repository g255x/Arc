package me.g255.arc.client.model.player;

public enum DisableLimitMode {
   Disable,
   Limit,
   Force;

   private static final DisableLimitMode[] nextPlayer = createPlayer8();

   private static DisableLimitMode[] createPlayer8() {
      return new DisableLimitMode[]{Disable, Limit, Force};
   }
}
