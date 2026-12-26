package me.g255.arc.client.utils.world;

import net.minecraft.util.math.Direction;

public class BoxDirectionSwitchMap {
   static final int[] index8 = new int[Direction.values().length];

   static {
      try {
         index8[Direction.UP.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index8[Direction.DOWN.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index8[Direction.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index8[Direction.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index8[Direction.WEST.ordinal()] = 5;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index8[Direction.EAST.ordinal()] = 6;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
