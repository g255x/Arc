package me.g255.arc.client.utils.render;

import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.ArrayUtils;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.gui.DrawScreenScreen;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;

public class MathHelperHelper extends DrawBase {
   private final int module167;
   private final Stopwatch stopwatch = new StopwatchImpl();
   private char[] module168;
   private boolean isSetting96;
   private boolean isSetting97;

   public MathHelperHelper(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper, Setting setting948, float setting949, float setting950) {
      super(categoryPanel, drawMatrixHelper, setting948, setting949, setting950);
      this.module167 = ((NumberSetting)setting948).computeValue2();
      if (setting948.getValue() instanceof Integer) {
         this.module168 = String.valueOf(((Number)setting948.getValue()).intValue()).toCharArray();
      } else if (setting948.getValue() instanceof Float) {
         this.module168 = String.valueOf(((Number)setting948.getValue()).floatValue()).toCharArray();
      } else if (setting948.getValue() instanceof Double) {
         this.module168 = String.valueOf(((Number)setting948.getValue()).doubleValue()).toCharArray();
      }
   }

   @Override
   public void drawAt(DrawContext context, float setting951, float setting952, int setting953, int setting954) {
      this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
      this.module140 = setting951;
      this.module141 = setting952;
      boolean isSetting244 = this.isFlag59(setting953, setting954);
      Number number = ((NumberSetting)this.setting).getSetting23();
      Number number2 = ((NumberSetting)this.setting).getSetting24();
      if (DrawScreenScreen.colorBase == this) {
         float setting955 = (setting953 - setting951) / this.module142;
         if (this.setting.getValue() instanceof Integer) {
            int setting956 = (int)MathHelper.clamp(number.floatValue() + setting955 * (number2.intValue() - number.intValue()), number.intValue(), number2.intValue());
            ((NumberSetting)this.setting).computeConfig10(setting956);
         } else if (this.setting.getValue() instanceof Float) {
            float setting957 = MathHelper.clamp(number.floatValue() + setting955 * (number2.floatValue() - number.floatValue()), number.floatValue(), number2.floatValue());
            BigDecimal setting958 = new BigDecimal(setting957);
            RoundingMode roundingMode = RoundingMode.HALF_UP;
            int setting959 = this.module167;
            setting957 = setting958.setScale(setting959, roundingMode).floatValue();
            ((NumberSetting)this.setting).computeConfig10(setting957);
         } else if (this.setting.getValue() instanceof Double) {
            double setting960 = MathHelper.clamp(number.doubleValue() + setting955 * (number2.doubleValue() - number.doubleValue()), number.doubleValue(), number2.doubleValue());
            BigDecimal bigDecimal = new BigDecimal(setting960);
            RoundingMode roundingMode2 = RoundingMode.HALF_UP;
            int setting961 = this.module167;
            setting960 = bigDecimal.setScale(setting961, roundingMode2).doubleValue();
            ((NumberSetting)this.setting).computeConfig10(setting960);
         }

         float setting962 = MathHelper.ceil(this.module140 + 1.0F);
         float setting963 = MathHelper.floor(this.module140 + this.module142 - 1.0F);
         if (setting953 < setting962) {
            this.setting.setValue(number);
         } else if (setting953 >= setting963) {
            this.setting.setValue(number2);
         }
      }

      if (!this.isSetting96) {
         if (this.setting.getValue() instanceof Integer) {
            this.module168 = String.valueOf(((Number)this.setting.getValue()).intValue()).toCharArray();
         } else if (this.setting.getValue() instanceof Float) {
            this.module168 = String.valueOf(((Number)this.setting.getValue()).floatValue()).toCharArray();
         } else if (this.setting.getValue() instanceof Double) {
            this.module168 = String.valueOf(((Number)this.setting.getValue()).doubleValue()).toCharArray();
         }

         float setting964 = (((Number)this.setting.getValue()).floatValue() - number.floatValue()) / (number2.floatValue() - number.floatValue());
         getIndex5(context, setting951, setting952, setting964 * this.module142, this.module143, this.createColor49(true, isSetting244).getRGB());
      }

      int setting965 = UI.isFlag41() ? -16777216 : -1;
      String setting966 = this.isSetting96 ? new String(this.module168) + this.getTimestamp22() : getIndex4(this.setting.getLocalizedName());
      float setting967 = setting951 + 2.0F;
      float setting968 = setting952 + UI.createSetting81().computeColor30();
      int setting969 = setting965;
      float setting970 = setting968;
      float setting971 = setting967;
      String str = setting966;
      this.getValue95(context, str, setting971, setting970, setting969);
      if (!this.isSetting96) {
         String setting972 = String.valueOf(this.setting.getValue());
         this.getValue95(context, setting972, setting951 + this.module142 - 2.0F - RenderUtils.getTextWidth(setting972), setting952 + UI.createSetting81().computeColor30(), -5592406);
      }
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void drawPanelHeader(int setting973, int setting974, int setting975) {
      if (this.isFlag59(setting973, setting974)) {
         if (setting975 != 1) {
            if (setting975 == 0) {
               DrawScreenScreen.colorBase = this;
            }
         } else if (this.isSetting96) {
            String str = new String(this.module168);
            MathHelperHelper setting976 = this;

            label52: {
               try {
                  if (setting976.setting.getValue() instanceof Integer) {
                     ((NumberSetting)this.setting).computeConfig10(Integer.parseInt(str));
                     break label52;
                  }
               } catch (NumberFormatException numberFormatException) {
                  break label52;
               }

               setting976 = this;

               try {
                  if (setting976.setting.getValue() instanceof Float) {
                     ((NumberSetting)this.setting).computeConfig10(Float.parseFloat(str));
                  } else if (this.setting.getValue() instanceof Double) {
                     ((NumberSetting)this.setting).computeConfig10(Double.parseDouble(str));
                  }
               } catch (NumberFormatException numberFormatException2) {
               }
            }

            this.isSetting96 = false;
         } else {
            this.isSetting96 = true;
         }

         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }
      } else {
         this.isSetting96 = false;
      }
   }

   @Override
   public void drawPanelFooter() {
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void drawPanelButton(int setting977) {
      if (this.isSetting96) {
         switch (setting977) {
            case 256:
               if (this.setting.getValue() instanceof Integer) {
                  this.module168 = String.valueOf(((Number)this.setting.getValue()).intValue()).toCharArray();
               } else if (this.setting.getValue() instanceof Float) {
                  this.module168 = String.valueOf(((Number)this.setting.getValue()).floatValue()).toCharArray();
               } else if (this.setting.getValue() instanceof Double) {
                  this.module168 = String.valueOf(((Number)this.setting.getValue()).doubleValue()).toCharArray();
               }

               this.isSetting96 = false;
               break;
            case 257:
               String str = new String(this.module168);
               MathHelperHelper setting978 = this;

               label62: {
                  try {
                     if (setting978.setting.getValue() instanceof Integer) {
                        ((NumberSetting)this.setting).computeConfig10(Integer.parseInt(str));
                        break label62;
                     }
                  } catch (NumberFormatException numberFormatException) {
                     break label62;
                  }

                  setting978 = this;

                  try {
                     if (setting978.setting.getValue() instanceof Float) {
                        ((NumberSetting)this.setting).computeConfig10(Float.parseFloat(str));
                     } else if (this.setting.getValue() instanceof Double) {
                        ((NumberSetting)this.setting).computeConfig10(Double.parseDouble(str));
                     }
                  } catch (NumberFormatException numberFormatException2) {
                  }
               }

               if (this.setting.getValue() instanceof Integer) {
                  this.module168 = String.valueOf(((Number)this.setting.getValue()).intValue()).toCharArray();
               } else if (this.setting.getValue() instanceof Float) {
                  this.module168 = String.valueOf(((Number)this.setting.getValue()).floatValue()).toCharArray();
               } else if (this.setting.getValue() instanceof Double) {
                  this.module168 = String.valueOf(((Number)this.setting.getValue()).doubleValue()).toCharArray();
               }

               this.isSetting96 = false;
            case 258:
            default:
               break;
            case 259:
               if (this.module168.length != 0) {
                  this.module168 = ArrayUtils.remove(this.module168, this.module168.length - 1);
               }
         }
      }
   }

   @Override
   public void drawPanelKey(char movement129) {
      if (this.isSetting96 && (Character.isDigit(movement129) || movement129 == '.' || movement129 == '-')) {
         this.module168 = ArrayUtils.add(this.module168, movement129);
      }
   }

   public String getTimestamp22() {
      if (this.stopwatch.hasElapsed(250)) {
         this.isSetting97 = !this.isSetting97;
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
      }

      return this.isSetting97 && this.isSetting96 ? "_" : "";
   }

   public void getTimestamp23() {
      this.isSetting96 = false;
   }

   public boolean isTimestamp9() {
      return this.isSetting96;
   }
}
