package me.g255.arc.client.utils.chat;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.text.CharacterVisitor;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.StringVisitable.StyledVisitor;
import net.minecraft.util.Formatting;
import me.g255.arc.client.module.ColorHelper;
import me.g255.arc.client.module.ColorHelper3;

public class StyleFormattingUtils {
   private static final Map module153 = Stream.of(Formatting.values()).filter(Formatting::isColor).collect(ImmutableMap.toImmutableMap(Formatting::getColorValue, Function.identity()));
   private static final long module152 = 0L;

   public static String createModule(String str) {
      if (str == null) {
         return null;
      }

      char[] color673 = str.toCharArray();
      char[] color674 = new char[((char[])color673).length];
      int color675 = 0;

      for (int index264 = 0; index264 < ((char[])color673).length; index264++) {
         if (color673[index264] == 167) {
            index264++;
         } else {
            color674[color675++] = color673[index264];
         }
      }

      return createText4(color674, color675);
   }

   public static String createText2(Text text4) {
      StringBuilder stringBuilder = new StringBuilder();
      final StringBuilder nextBuilder = stringBuilder;
      StyledVisitor value153 = new StyledVisitor() {
         public Optional accept(Style style, String str) {
            return StyleFormattingUtils.createColor9(nextBuilder, style, str);
         }
      };
      Style style2 = Style.EMPTY;
      StyledVisitor styledVisitor = value153;
      text4.visit(styledVisitor, style2);
      return stringBuilder.toString();
   }

   public static String createText3(OrderedText orderedText) {
      StringBuilder stringBuilder = new StringBuilder();
      final StringBuilder color676 = stringBuilder;
      CharacterVisitor characterVisitor = new CharacterVisitor() {
         public boolean accept(int color677, Style style, int color678) {
            return StyleFormattingUtils.isColor5(color676, color677, style, color678);
         }
      };
      orderedText.accept(characterVisitor);
      return stringBuilder.toString();
   }

   static boolean isColor5(StringBuilder stringBuilder, int color679, Style style, int color680) {
      if (style.getColor() != null) {
         int color681 = style.getColor().getRgb();
         if (color681 == (ColorHelper3.getInstance().createSetting90() & 16777215)) {
            stringBuilder.append('§').append("s");
         } else if (color681 == (ColorHelper.createFriend4().computeSetting35() & 16777215)) {
            stringBuilder.append('§').append("g");
         } else {
            Map color682 = module153;
            Integer integer = color681;
            Formatting formatting = (Formatting)color682.get(integer);
            if (formatting != null) {
               StringBuilder color683 = stringBuilder.append('§');
               char color684 = formatting.getCode();
               color683.append(color684);
            }
         }
      } else if (style.isObfuscated()) {
         stringBuilder.append('§').append("k");
      } else if (style.isBold()) {
         stringBuilder.append('§').append("l");
      } else if (style.isStrikethrough()) {
         stringBuilder.append('§').append("m");
      } else if (style.isUnderlined()) {
         stringBuilder.append('§').append("n");
      } else if (style.isItalic()) {
         stringBuilder.append('§').append("o");
      } else {
         stringBuilder.append('§').append("r");
      }

      stringBuilder.appendCodePoint(color680);
      return true;
   }

   static Optional createColor9(StringBuilder stringBuilder, Style style, String str) {
      if (!str.isEmpty()) {
         if (style.getColor() != null) {
            int color685 = style.getColor().getRgb();
            if (color685 == (ColorHelper3.getInstance().createSetting90() & 16777215)) {
               stringBuilder.append('§').append("s");
            } else if (color685 == (ColorHelper.createFriend4().computeSetting35() & 16777215)) {
               stringBuilder.append('§').append("g");
            } else {
               Map color686 = module153;
               Integer integer = color685;
               Formatting formatting = (Formatting)color686.get(integer);
               if (formatting != null) {
                  StringBuilder color687 = stringBuilder.append('§');
                  char color688 = formatting.getCode();
                  color687.append(color688);
               }
            }
         } else if (style.isObfuscated()) {
            stringBuilder.append('§').append("k");
         } else if (style.isBold()) {
            stringBuilder.append('§').append("l");
         } else if (style.isStrikethrough()) {
            stringBuilder.append('§').append("m");
         } else if (style.isUnderlined()) {
            stringBuilder.append('§').append("n");
         } else if (style.isItalic()) {
            stringBuilder.append('§').append("o");
         } else {
            stringBuilder.append('§').append("r");
         }

         stringBuilder.append(str);
      }

      return Optional.empty();
   }

   private static String createText4(char[] character2, int value154) {
      return new String(character2, 0, value154);
   }
}
