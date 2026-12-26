package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.render.FadeButtonMode;

public class FadeButtonModeSwitchMap {
   public static final int[] firstIndex = new int[FadeButtonMode.values().length];

   static {
      try {
         firstIndex[FadeButtonMode.UNIDENTIFIEDOPTION3.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         firstIndex[FadeButtonMode.otherUNIDENTIFIEDOPTION3.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         firstIndex[FadeButtonMode.nextUNIDENTIFIEDOPTION3.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
