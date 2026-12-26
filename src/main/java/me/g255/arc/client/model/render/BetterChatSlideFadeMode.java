package me.g255.arc.client.model.render;

public enum BetterChatSlideFadeMode {
   SLIDE,
   nextCHAT,
   targetCHAT;

   private static final BetterChatSlideFadeMode[] otherChat = createChat15();

   private static BetterChatSlideFadeMode[] createChat15() {
      return new BetterChatSlideFadeMode[]{SLIDE, nextCHAT, targetCHAT};
   }
}
