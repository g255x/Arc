package me.g255.arc.client.utils.world;

import net.minecraft.util.math.Direction;

public class DirectionSwitchMap {
   static final int[] index7 = new int[Direction.values().length];

   static {
      try {
         index7[Direction.NORTH.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index7[Direction.SOUTH.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index7[Direction.EAST.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index7[Direction.WEST.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index7[Direction.UP.ordinal()] = 5;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index7[Direction.DOWN.ordinal()] = 6;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
