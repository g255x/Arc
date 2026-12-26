package me.g255.arc.client.utils.world;

import net.minecraft.util.math.Direction;

public class BoxRendererDirectionUtils {
   public static final byte lastWorld = 2;
   public static final byte firstWorld = 4;
   public static final byte nextFile = 8;
   public static final byte targetFile = 16;
   public static final byte index2 = 32;
   public static final byte index3 = 64;
   public static boolean otherIsIndex;
   private static final long oldIndex = 0L;

   private BoxRendererDirectionUtils() {
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static byte getIndex(Direction direction) {
      return switch (BoxDirectionSwitchMap.index8[direction.ordinal()]) {
         case 1 -> 2;
         case 2 -> 4;
         case 3 -> 8;
         case 4 -> 16;
         case 5 -> 32;
         case 6 -> 64;
         default -> throw createChat();
      };
   }

   public static boolean isFlag27(int value212, byte prevByteValue) {
      boolean isFlag153;
      if ((value212 & prevByteValue) == prevByteValue) {
         isFlag153 = true;
      } else {
         isFlag153 = false;
      }

      return isFlag153;
   }

   public static boolean isFlag28(int value213, byte currentByteValue) {
      return !isFlag27(value213, currentByteValue);
   }

   private static MatchException createChat() {
      return new MatchException(null, null);
   }
}
