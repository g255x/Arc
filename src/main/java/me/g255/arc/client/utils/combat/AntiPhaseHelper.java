package me.g255.arc.client.utils.combat;

import net.minecraft.util.math.Direction;

public class AntiPhaseHelper {
   public static final int[] currentIndex = new int[Direction.values().length];

   static {
      try {
         currentIndex[Direction.EAST.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         currentIndex[Direction.WEST.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         currentIndex[Direction.SOUTH.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         currentIndex[Direction.NORTH.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
