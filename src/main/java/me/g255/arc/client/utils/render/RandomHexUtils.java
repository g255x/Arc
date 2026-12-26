package me.g255.arc.client.utils.render;

import java.util.Random;
import me.g255.arc.client.Mc;

public class RandomHexUtils {
   private static final String newIndex = "0123456789abcdef";

   public static String createIndex8(int index283) {
      StringBuilder stringBuilder = new StringBuilder(index283);

      for (int index284 = 0; index284 < index283; index284++) {
         Random index285 = Mc.random;
         int index286 = "0123456789abcdef".length();
         int index287 = index285.nextInt(index286);
         StringBuilder index288 = stringBuilder;
         char index289 = "0123456789abcdef".charAt(index287);
         index288.append(index289);
      }

      return stringBuilder.toString();
   }
}
