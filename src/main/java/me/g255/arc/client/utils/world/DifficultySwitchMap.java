package me.g255.arc.client.utils.world;

import net.minecraft.world.Difficulty;

public class DifficultySwitchMap {
   static final int[] index6 = new int[Difficulty.values().length];

   static {
      try {
         index6[Difficulty.EASY.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index6[Difficulty.HARD.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
