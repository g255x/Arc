package me.g255.arc.client.utils.world;

import me.g255.arc.client.model.player.SwapMode;

public class SwapModeSwitchMap {
   static final int[] widget14 = new int[SwapMode.values().length];

   static {
      try {
         widget14[SwapMode.WIDGET.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         widget14[SwapMode.Hotbar.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         widget14[SwapMode.Screen.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
