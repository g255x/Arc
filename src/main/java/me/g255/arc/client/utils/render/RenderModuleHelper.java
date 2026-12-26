package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.render.LeftMiddleMode;
import me.g255.arc.client.model.render.TopMiddleMode;

public class RenderModuleHelper {
   public static final int[] targetOffset = new int[LeftMiddleMode.values().length];
   public static final int[] prevOffset = new int[TopMiddleMode.values().length];

   static {
      try {
         targetOffset[LeftMiddleMode.OFFSET.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         targetOffset[LeftMiddleMode.RIGHT.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         targetOffset[LeftMiddleMode.LEFT_OFFSET.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         targetOffset[LeftMiddleMode.RIGHT_OFFSET.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         targetOffset[LeftMiddleMode.MIDDLE.ordinal()] = 5;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         prevOffset[TopMiddleMode.otherOFFSET.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         prevOffset[TopMiddleMode.BOTTOM.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         prevOffset[TopMiddleMode.TOP_OFFSET.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         prevOffset[TopMiddleMode.BOTTOM_OFFSET.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         prevOffset[TopMiddleMode.MIDDLE.ordinal()] = 5;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
