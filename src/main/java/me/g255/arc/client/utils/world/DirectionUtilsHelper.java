package me.g255.arc.client.utils.world;

import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Axis;

public class DirectionUtilsHelper {
   static final int[] index4 = new int[Direction.values().length];
   static final int[] index5 = new int[Axis.values().length];

   static {
      try {
         index4[Direction.UP.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index4[Direction.DOWN.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index4[Direction.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index4[Direction.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index4[Direction.EAST.ordinal()] = 5;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index4[Direction.WEST.ordinal()] = 6;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index5[Axis.X.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index5[Axis.Y.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         index5[Axis.Z.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
