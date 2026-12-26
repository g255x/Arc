package me.g255.arc.client.utils;

import me.g255.arc.client.model.combat.CurrentAverageMode;

public class CurrentAverageModeSwitchMap {
   public static final int[] prevIndex = new int[CurrentAverageMode.values().length];

   static {
      try {
         prevIndex[CurrentAverageMode.AVERAGE.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         prevIndex[CurrentAverageMode.CURRENT.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         prevIndex[CurrentAverageMode.MINIMAL.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         prevIndex[CurrentAverageMode.CURRENTAVERAGEMODE.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
