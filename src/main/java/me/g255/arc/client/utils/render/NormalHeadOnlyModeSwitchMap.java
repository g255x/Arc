package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.render.NormalHeadOnlyMode;

public class NormalHeadOnlyModeSwitchMap {
   static final int[] tempIndex = new int[NormalHeadOnlyMode.values().length];

   static {
      try {
         tempIndex[NormalHeadOnlyMode.Normal.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         tempIndex[NormalHeadOnlyMode.BodyFixed.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         tempIndex[NormalHeadOnlyMode.HeadOnly.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
