package me.g255.arc.client.utils.world;

import me.g255.arc.client.manager.TextManager;
import java.util.Arrays;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.DrawMatrixHelper;

public class SoundEventHelper extends DrawBase {
   private final EasingAnimation unidentifiedHelper7;
   private int module178;
   private int module179;
   private boolean isModule102;
   private float setting112;
   private static final long setting111 = 0L;

   public SoundEventHelper(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper2, Setting setting1120, float setting1121, float setting1122) {
      super(categoryPanel, drawMatrixHelper2, setting1120, setting1121, setting1122);
      this.unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 200.0F, 496665058, '楚', Easing.CUBIC_OUT);
      this.module178 = -1;
   }

   @Override
   public void drawAt(DrawContext context, float setting1123, float setting1124, int setting1125, int setting1126) {
      if (this.isModule102 != this.unidentifiedHelper7.isTimestamp10()) {
         this.unidentifiedHelper7.setReverse(this.isModule102);
      }

      this.setting112 = this.module179 * (RenderUtils.getTextHeight() + 1.0F) + 3.0F;
      this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
      this.module140 = setting1123;
      this.module141 = setting1124;
      String str = TextManager.computeText((Enum)this.setting.getValue(), DirectionUtils.getWorld2((Enum)this.setting.getValue()));
      boolean isSetting256 = this.isFlag59(setting1125, setting1126);
      int setting1127 = this.createColor49(true, isSetting256).getRGB();
      this.createIndex(context, setting1127);
      int setting1128 = UI.isFlag41() ? -16777216 : -1;
      String setting1129 = getIndex4(this.setting.getLocalizedName());
      this.getValue95(context, setting1129, setting1123 + 2.0F, setting1124 + UI.createSetting81().computeColor30(), setting1128);
      float setting1130 = RenderUtils.getTextWidth(getIndex4(str));
      this.getValue95(context, getIndex4(str), setting1123 + this.module142 - setting1130 - 2.0F, setting1124 + UI.createSetting81().computeColor30(), -5592406);
      if (this.unidentifiedHelper7.getEasedProgress() > 0.01F) {
         this.createWidget14(this.module140, this.module141 + this.module143, this.module140 + this.module142, this.module141 + this.module143 + this.getAmount47() * this.getSetting40());
         computeValue13(context, this.module140, this.module141 + this.module143, 0.5, this.getAmount47() * this.getSetting40() - 0.5, setting1127);
         computeValue13(context, this.module140 + this.module142 - 0.5, this.module141 + this.module143, 0.5, this.getAmount47() * this.getSetting40() - 0.5, setting1127);
         computeValue13(context, this.module140 + 0.5, this.module141 + this.module143 + this.getAmount47() * this.getSetting40() - 1.0, this.module142 - 1.0F, 0.5, setting1127);
         int setting1131 = 0;

         for (Enum enumValue : (Enum[])((Enum)this.setting.getValue()).getDeclaringClass().getEnumConstants()) {
            String setting1132 = getIndex4(TextManager.computeText(enumValue, DirectionUtils.createIndex10(enumValue.name())));
            float setting1133 = setting1123 + UI.createSetting81().computeColor30();
            float setting1134 = setting1124 + (this.module143 + 2.0F) + setting1131 * (RenderUtils.getTextHeight() + 1);
            int setting1135 = setting1131 == this.module178 ? setting1128 : -5592406;
            float setting1136 = setting1134;
            float setting1137 = setting1133;
            String setting1138 = setting1132;
            this.getValue95(context, setting1138, setting1137, setting1136, setting1135);
            setting1131++;
         }

         this.drawMatrixHelper.getValue56(this.getAmount47() * this.getSetting40());
         ((CategoryPanel)this.renderHelper2).computeConfig12(this.getAmount47() * this.getSetting40() * this.drawMatrixHelper.computeModule5());
         this.createFramebuffer10();
      }
   }

   @Override
   public void drawPanelHeader(int setting1139, int setting1140, int setting1141) {
      if (this.isFlag59(setting1139, setting1140)) {
         Enum enumValue = (Enum)this.setting.getValue();
         Stream setting1142 = Arrays.stream((Enum[])enumValue.getDeclaringClass().getEnumConstants());
         Function function2 = new Function() {
            @Override
            public Object apply(Object setting1143) {
               return ((Enum)setting1143).name();
            }
         };
         setting1142 = setting1142.map(function2);
         IntFunction intFunction = SoundEventHelper::createText6;
         String[] setting1144 = (String[])setting1142.toArray(intFunction);
         int event1597 = 0;

         for (Enum enumValue2 : (Enum[])enumValue.getDeclaringClass().getEnumConstants()) {
            if (enumValue.equals(enumValue2)) {
               this.module178 = event1597;
            }

            event1597++;
         }

         if (setting1141 == 0) {
            this.module178 = this.module178 + 1 > setting1144.length - 1 ? 0 : this.module178 + 1;
            Setting setting1145 = this.setting;
            Class setting1146 = enumValue.getDeclaringClass();
            String str = setting1144[this.module178];
            setting1145.setValue(Enum.valueOf(setting1146, str));
         } else if (setting1141 == 1) {
            this.module179 = setting1144.length;
            this.isModule102 = !this.isModule102;
         }

         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }
      } else if (this.isModule102 && this.isFlag60(setting1139, setting1140, this.module140, this.module141 + this.module143, this.module142, this.getAmount47() - 1.0F)) {
         if (setting1141 == 0) {
            Enum enumValue3 = (Enum)this.setting.getValue();
            Stream stream2 = Arrays.stream((Enum[])enumValue3.getDeclaringClass().getEnumConstants());
            Function function3 = new Function() {
               @Override
               public Object apply(Object setting1147) {
                  return ((Enum)setting1147).name();
               }
            };
            stream2 = stream2.map(function3);
            IntFunction intFunction2 = SoundEventHelper::createText5;
            String[] setting1148 = (String[])stream2.toArray(intFunction2);
            int setting1149 = 0;

            for (String setting1150 : setting1148) {
               if (this.isFlag60(setting1139, setting1140, this.module140, this.module141 + this.module143 + setting1149 * (RenderUtils.getTextHeight() + 1), this.module142, RenderUtils.getTextHeight() + 1)) {
                  this.module178 = setting1149;
                  break;
               }

               setting1149++;
            }

            Setting setting1151 = this.setting;
            Class classValue = enumValue3.getDeclaringClass();
            String setting1152 = setting1148[this.module178];
            setting1151.setValue(Enum.valueOf(classValue, setting1152));
         }

         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }
      }
   }

   public float getSetting40() {
      return (float)this.unidentifiedHelper7.getEasedProgress();
   }

   public float getAmount47() {
      return this.setting112;
   }

   @Override
   public void drawPanelFooter() {
   }

   @Override
   public void drawPanelButton(int value216) {
   }

   @Override
   public void drawPanelKey(char character11) {
   }

   private static String[] createText5(int value217) {
      return new String[value217];
   }

   private static String[] createText6(int value218) {
      return new String[value218];
   }
}
