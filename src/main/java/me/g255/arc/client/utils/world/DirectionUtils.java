package me.g255.arc.client.utils.world;

import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Axis;

public class DirectionUtils {
   public static String getWorld2(Enum enumValue) {
      return createIndex10(enumValue.name());
   }

   public static String createIndex10(String str) {
      if (!str.contains("_")) {
         char index300 = str.charAt(0);
         String index301 = String.valueOf(index300);
         String index302 = str.split(index301, 2)[1];
         return String.valueOf(index300).toUpperCase() + index302.toLowerCase();
      }

      String[] index303 = str.split("_");
      StringBuilder stringBuilder = new StringBuilder();
      int index304 = index303.length;

      for (int index305 = 0; index305 < index304; index305++) {
         String index306 = index303[index305];
         char index307 = index306.charAt(0);
         String index308 = index306;
         String index309 = String.valueOf(index307);
         String index310 = index308.split(index309, 2)[1];
         StringBuilder index311 = stringBuilder;
         String index312 = String.valueOf(index307).toUpperCase();
         StringBuilder index313 = index311.append(index312);
         String index314 = index310.toLowerCase();
         index313.append(index314);
      }

      return stringBuilder.toString();
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static String createIndex11(Direction direction) {
      return switch (DirectionUtilsHelper.index4[direction.ordinal()]) {
         case 1 -> "Up";
         case 2 -> "Down";
         case 3 -> "North";
         case 4 -> "South";
         case 5 -> "East";
         case 6 -> "West";
         default -> throw createChat();
      };
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static String createIndex12(Axis index315) {
      return switch (DirectionUtilsHelper.index5[index315.ordinal()]) {
         case 1 -> "X";
         case 2 -> "Y";
         case 3 -> "Z";
         default -> throw createChat();
      };
   }

   private static MatchException createChat() {
      return new MatchException(null, null);
   }
}
