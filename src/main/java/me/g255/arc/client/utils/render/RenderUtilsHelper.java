package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.render.DisableNormalMode;

public class RenderUtilsHelper {
   public static final int[] lastIndex = new int[DisableNormalMode.values().length];

   static {
      try {
         lastIndex[DisableNormalMode.OUTLINE.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         lastIndex[DisableNormalMode.NORMAL.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         lastIndex[DisableNormalMode.DISABLE.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
