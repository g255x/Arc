package me.g255.arc.client.model.player;

import me.g255.arc.client.api.SlotSwapStrategy;

public enum SwapMode {
   Screen,
   Hotbar,
   WIDGET;

   private static final SwapMode[] firstWidget = createWidget13();

   public SlotSwapStrategy createWidget12() {
      return (SlotSwapStrategy)(switch (this) {
         case Screen -> SwapModeInstanceMode3.INSTANCE;
         case WIDGET -> SwapModeInstanceMode.INSTANCE;
         default -> SwapModeInstanceMode2.INSTANCE;
      });
   }

   private static SwapMode[] createWidget13() {
      return new SwapMode[]{Screen, Hotbar, WIDGET};
   }
}
