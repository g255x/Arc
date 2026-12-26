package me.g255.arc.client.utils;

import me.g255.arc.client.model.render.OffGradientMode;

public class UIHelper {
   public static final int[] targetIndex = new int[OffGradientMode.values().length];

   static {
      targetIndex[OffGradientMode.OFFGRADIENTMODE.ordinal()] = 1;
      targetIndex[OffGradientMode.STATIC.ordinal()] = 2;
      targetIndex[OffGradientMode.otherOFFGRADIENTMODE.ordinal()] = 3;
      targetIndex[OffGradientMode.GRADIENT.ordinal()] = 4;
      targetIndex[OffGradientMode.ASTOLFO.ordinal()] = 5;
      targetIndex[OffGradientMode.nextOFFGRADIENTMODE.ordinal()] = 6;
   }
}
