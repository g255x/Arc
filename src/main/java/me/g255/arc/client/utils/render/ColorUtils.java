package me.g255.arc.client.utils.render;

import java.awt.Color;

public class ColorUtils {
   public static boolean nextIsColor;

   public static int getColor24(int color701) {
      return color701 >> 16 & 0xFF;
   }

   public static int getColor25(int color702) {
      return color702 >> 8 & 0xFF;
   }

   public static int createColor44(int color703) {
      return color703 & 0xFF;
   }

   public static int createColor45(int color704) {
      return color704 >> 24 & 0xFF;
   }

   public static Color createColor46(float color705, float color706, float color707, float color708) {
      if (color706 < 0.0F || color706 > 100.0F) {
         throw new IllegalArgumentException("Color parameter outside of expected range - Saturation");
      }

      if (color707 < 0.0F || color707 > 100.0F) {
         throw new IllegalArgumentException("Color parameter outside of expected range - Lightness");
      }

      if (!(color708 < 0.0F) && !(color708 > 1.0F)) {
         color705 %= 360.0F;
         float color709;
         if (color707 < 0.5) {
            color709 = color707 * (1.0F + color706);
         } else {
            float color710;
            color709 = (color707 /= 100.0F) + (color710 = color706 / 100.0F) - color710 * color707;
         }

         color706 = 2.0F * color707 - color709;
         float color711;
         color707 = Math.max(0.0F, createColor39(color706, color709, (color711 = color705 / 360.0F) + 0.33333334F));
         float color712 = Math.max(0.0F, createColor39(color706, color709, color711));
         color706 = Math.max(0.0F, createColor39(color706, color709, color711 - 0.33333334F));
         color707 = Math.min(color707, 1.0F);
         color712 = Math.min(color712, 1.0F);
         color706 = Math.min(color706, 1.0F);
         return new Color(color707, color712, color706, color708);
      } else {
         throw new IllegalArgumentException("Color parameter outside of expected range - Alpha");
      }
   }

   public static Color createColor38(float color713, Color color, Color color714) {
      float color715 = color.getRed() / 255.0F;
      float color716 = color.getGreen() / 255.0F;
      float color717 = color.getBlue() / 255.0F;
      float color718 = color.getAlpha() / 255.0F;
      float color719 = color714.getRed() / 255.0F;
      float color720 = color714.getGreen() / 255.0F;
      float color721 = color714.getBlue() / 255.0F;
      float color722 = color714.getAlpha() / 255.0F;
      return new Color(
         color715 * color713 + color719 * (1.0F - color713), color716 * color713 + color720 * (1.0F - color713), color717 * color713 + color721 * (1.0F - color713), color718 * color713 + color722 * (1.0F - color713)
      );
   }

   private static float createColor39(float color723, float color724, float color725) {
      if (color725 < 0.0F) {
         color725++;
      }

      if (color725 > 1.0F) {
         color725--;
      }

      if (6.0F * color725 < 1.0F) {
         return color723 + (color724 - color723) * 6.0F * color725;
      } else if (2.0F * color725 < 1.0F) {
         return color724;
      } else {
         return 3.0F * color725 < 2.0F ? color723 + (color724 - color723) * 6.0F * (0.6666667F - color725) : color723;
      }
   }

   public static Color createColor40(Color color, double color726) {
      float[] color727 = new float[3];
      Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), color727);
      double color728 = System.currentTimeMillis() * 1.0 % 2000.0;
      Float.floatToIntBits(0.0013786979F);
      Float.intBitsToFloat(1148846080);
      color728 /= 1000.0;
      double color729 = color726 / 10.0;
      Float.floatToIntBits(0.09192204F);
      Float.intBitsToFloat(1073741824);
      color728 += color729 * 2.0;
      Float.floatToIntBits(0.7858098F);
      Float.intBitsToFloat(1073741824);
      color728 %= 2.0;
      Float.floatToIntBits(6.46708F);
      Float.intBitsToFloat(1065353216);
      double color730 = Math.abs(color728 - 1.0);
      Float.floatToIntBits(18.996923F);
      Float.intBitsToFloat(1056964608);
      Float.floatToIntBits(2.7958195F);
      Float.intBitsToFloat(1056964608);
      color730 = 0.5 + 0.5 * color730;
      float[] color731 = color727;
      Float.floatToIntBits(0.8992331F);
      Float.intBitsToFloat(1073741824);
      color731[2] = (float)(color730 % 2.0);
      return new Color(Color.HSBtoRGB(color727[0], color727[1], color727[2]));
   }

   public static Color createColor41(Color color, Color color732, double color733) {
      color733 = Math.clamp(color733, 0.0, 1.0);
      int color734 = color.getRed();
      int color735 = color.getGreen();
      int color736 = color.getBlue();
      int color737 = color.getAlpha();
      int color738 = color732.getRed();
      int color739 = color732.getGreen();
      int color740 = color732.getBlue();
      int color741 = color732.getAlpha();
      return new Color(
         Math.min((int)(color734 + (color738 - color734) * color733), 255),
         Math.min((int)(color735 + (color739 - color735) * color733), 255),
         Math.min((int)(color736 + (color740 - color736) * color733), 255),
         Math.min((int)(color737 + (color741 - color737) * color733), 255)
      );
   }

   public static Color withAlpha(Color color, int color742) {
      color742 = Math.clamp(color742, 0, 255);
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), color742);
   }

   public static int createColor42(int color743, float color744) {
      return createColor43(color743, (int)(255.0F * color744));
   }

   public static int createColor43(int color745, int color746) {
      int color747 = 0xFF & color745 >> 16;
      int color748 = 0xFF & color745;
      int color749 = 0xFF & color745 >> 8;
      return color746 << 24 | color747 << 16 | color749 << 8 | color748;
   }

   public static int getValue79(int value161, float amount156) {
      if (amount156 == 1.0F) {
         return value161;
      }

      float amount157 = value161 >> 24 & 0xFF;
      amount156 = Math.clamp(amount156, 0.0F, 1.0F);
      return Math.max(10, (int)(amount157 * amount156)) << 24 | value161 & 16777215;
   }
}
