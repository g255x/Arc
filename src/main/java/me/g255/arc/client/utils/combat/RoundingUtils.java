package me.g255.arc.client.utils.combat;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RoundingUtils {
   public static boolean otherIsScale;

   public static double createScale(double scale26, int scale27) {
      BigDecimal scale28 = new BigDecimal(scale26);
      RoundingMode roundingMode = RoundingMode.HALF_UP;
      return scale28.setScale(scale27, roundingMode).doubleValue();
   }
}
