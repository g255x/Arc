package me.g255.arc.client.utils.player;

import me.g255.arc.client.model.player.SwapMode;

public class PlayerSwapModeSwitchMap {
   static final int[] widget5 = new int[SwapMode.values().length];

   static {
      try {
         widget5[SwapMode.WIDGET.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         widget5[SwapMode.Hotbar.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         widget5[SwapMode.Screen.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
