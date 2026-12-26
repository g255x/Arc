package me.g255.arc.client.model.chat;

public enum BetterChatNormalGrayMode {
   NORMAL,
   otherCOLOR,
   COLOR,
   nextCOLOR;

   private static final BetterChatNormalGrayMode[] currentColor = createColor13();

   private static BetterChatNormalGrayMode[] createColor13() {
      return new BetterChatNormalGrayMode[]{NORMAL, otherCOLOR, COLOR, nextCOLOR};
   }
}
