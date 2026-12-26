package me.g255.arc.client.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.ArrayUtils;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.gui.DrawScreenScreen;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class MathHelperIdentifierHelper extends DrawBase {
   private final Identifier id = Identifier.of("arc", "textures/sync_clickgui.png");
   private final EasingAnimation unidentifiedHelper7 = new EasingAnimation(false, '\u0000', 200.0F, 496665058, '楚', Easing.CUBIC_OUT);
   private final Stopwatch stopwatch = new StopwatchImpl();
   private boolean isSetting98;
   private float[] setting106;
   private boolean isSetting99;
   private char[] setting107;
   private boolean isSetting100;
   private int setting108;
   private boolean isSetting101;

   public MathHelperIdentifierHelper(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper, Setting setting979, float setting980, float setting981) {
      super(categoryPanel, drawMatrixHelper, setting979, setting980, setting981);
      float[] setting982 = ((ColorSetting)setting979).createColor16();
      this.setting106 = new float[]{setting982[0], setting982[1], 1.0F - setting982[2], setting982[3]};
      this.setting107 = Integer.toHexString(((ColorSetting)setting979).createColor14()).toCharArray();
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @Override
   public void drawAt(DrawContext context, float setting983, float setting984, int setting985, int setting986) {
      this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
      this.module140 = setting983;
      this.module141 = setting984;
      int setting987 = ((ColorSetting)this.setting).createColor14();
      boolean isSetting245 = this.isFlag59(setting985, setting986);
      this.createIndex(context, this.createColor49(false, isSetting245).getRGB());
      computeValue13(context, setting983 + this.module142 - 11.0F, setting984 + (this.module143 - 10.0F) / 2.0F, 10.0, 10.0, setting987);
      int setting988 = UI.isFlag41() ? -16777216 : -1;
      this.getValue95(context, getIndex4(this.setting.getLocalizedName()), setting983 + 2.0F, setting984 + UI.createSetting81().computeColor30(), setting988);
      if (this.unidentifiedHelper7.getEasedProgress() <= 0.01F) {
         this.getSetting37();
         return;
      }

      ColorSetting colorSetting = (ColorSetting)this.setting;
      if (colorSetting.isColor9()) {
         Color color = ColorHelper3.getInstance().createSetting87();
         float[] setting989 = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
         this.setting106 = new float[]{setting989[0], setting989[1], 1.0F - setting989[2], this.setting106[3]};
      }

      if (DrawScreenScreen.colorBase == this) {
         if (this.setting108 == 0) {
            float setting990 = this.module140 + 1.0F;
            float setting991 = this.module140 + this.module142 - 1.0F;
            float setting992 = this.module141 + this.module143 + 0.5F;
            float setting993 = this.module141 + this.module143 + this.module142;
            float setting994 = setting991 - setting990;
            this.setting106[1] = MathHelper.clamp((setting985 - setting990) / setting994, 0.001F, 0.999F);
            float setting995 = setting993 - setting992;
            this.setting106[2] = MathHelper.clamp((setting986 - setting992) / setting995, 0.001F, 0.999F);
         }

         if (this.setting108 == 1 && !colorSetting.isColor9()) {
            this.setting106[0] = MathHelper.clamp((setting985 - (this.module140 + 1.0F)) / (this.module142 - 1.0F), 0.001F, 0.999F);
         }

         if (colorSetting.isColor8() && this.setting108 == 2) {
            this.setting106[3] = MathHelper.clamp((setting985 - (this.module140 + 1.0F)) / (this.module142 - 1.0F), 0.001F, 0.999F);
         }

         Color setting996 = Color.getHSBColor(this.setting106[0], this.setting106[1], 1.0F - this.setting106[2]);
         setting996 = new Color(setting996.getRed() / 255.0F, setting996.getGreen() / 255.0F, setting996.getBlue() / 255.0F, MathHelper.clamp(this.setting106[3], 0.0F, 1.0F));
         this.isSetting99 = true;
         colorSetting.setValue(setting996);
         this.isSetting99 = false;
      }

      float[] setting997 = this.setting106;
      int setting998 = Color.HSBtoRGB(setting997[0], 1.0F, 1.0F);
      this.createWidget14(this.module140, this.module141 + this.module143, this.module140 + this.module142, this.module141 + this.module143 + this.getSetting36() * this.getTimestamp3());

      for (float setting999 = 0.0F; setting999 < this.module142 - 1.0F; setting999++) {
         float setting1000 = setting999 / (this.module142 - 1.0F);
         computeValue13(context, this.module140 + 0.5 + setting999, this.module141 + this.module143 + 0.5 + this.module142, 1.0, 8.0, Color.getHSBColor(setting1000, 1.0F, 1.0F).getRGB());
      }

      computeValue13(context, this.module140 + (this.module142 - 1.0F) * setting997[0], this.module141 + this.module143 + 0.5 + this.module142, 1.0, 8.0, -1);
      this.createMatrix13(context, this.module140 + 0.5F, this.module141 + this.module143 + 0.5F, this.module140 + this.module142 - 0.5F, this.module141 + this.module143 - 0.5F + this.module142, -1, setting998, true);
      this.createMatrix13(context, this.module140 + 0.5F, this.module141 + this.module143 + 0.5F, this.module140 + this.module142 - 0.5F, this.module141 + this.module143 - 0.5F + this.module142, 0, -16777216, false);
      computeValue13(context, this.module140 + this.module142 * setting997[1] - 1.0F, this.module141 + this.module143 - 0.5 + this.module142 * setting997[2], 2.0, 2.0, -1);
      if (colorSetting.isColor8()) {
         float setting1001 = 0.0F;

         while (setting1001 < this.module142 - 1.0) {
            float setting1002 = this.module140 + 0.5F + setting1001;
            double setting1003 = 4.0;
            if (setting1002 + 4.0 > this.module142 - 1.0) {
               setting1003 = this.module142 - 1.0 - setting1001;
            }

            computeValue13(context, setting1002, this.module141 + this.module143 + 9.0F + this.module142, setting1003, 4.0, -7303024);
            computeValue13(context, setting1002, this.module141 + this.module143 + 13.0F + this.module142, setting1003, 4.0, -1);
            setting1001 += 4.0F;
            if (setting1001 >= this.module142 - 1.0) {
               break;
            }

            float amount159 = this.module140 + 0.5F + setting1001;
            double amount160 = 4.0;
            if (amount159 + 4.0 > this.module142 - 1.0) {
               amount160 = this.module142 - 1.0 - setting1001;
            }

            computeValue13(context, amount159, this.module141 + this.module143 + 9.0F + this.module142, amount160, 4.0, -1);
            computeValue13(context, amount159, this.module141 + this.module143 + 13.0F + this.module142, amount160, 4.0, -7303024);
            setting1001 += 4.0F;
         }

         setMatrix6(context, this.module140 + 0.5, this.module141 + this.module143 + 9.0F + this.module142, this.module142 - 1.0, 8.0, 0, setting998);
         computeValue13(context, this.module140 + (this.module142 - 1.0F) * setting997[3], this.module141 + this.module143 + 9.0F + this.module142, 1.0, 8.0, -1);
      }

      String str = this.isSetting100 ? new String(this.setting107) + this.getTimestamp11() : new String(this.setting107);
      float setting1004 = this.module140 + 1.0F + this.module142 - 14.0F;
      float setting1005 = this.module141 + this.module143 + (colorSetting.isColor8() ? 17.5F : 9.0F) + this.module142;
      if (this.setting.getLocalizedName().equalsIgnoreCase("Theme") || colorSetting.isColor9()) {
         computeValue13(context, this.module140 + 1.0F + this.module142 - 15.0F, setting1005, 13.5, 12.0, UI.createSetting81().computeColor27(1.0F));
      }

      computeValue13(context, this.module140 + 0.5, setting1005, this.module142 - 15.0F, 12.0, 814780560);
      this.getValue95(context, "#" + str, this.module140 + 1.0F, setting1005 + 3.0F, setting988);
      RenderSystem.setShaderTexture(0, this.id);
      this.createMatrix14(context, setting1004 + 0.5F, setting1005 + 1.0F);
      this.drawMatrixHelper.getValue56((float)(this.getSetting36() * this.unidentifiedHelper7.getEasedProgress()));
      ((CategoryPanel)this.renderHelper2).computeConfig12((float)(this.getSetting36() * this.unidentifiedHelper7.getEasedProgress() * this.drawMatrixHelper.computeModule5()));
      this.createFramebuffer10();
   }

   @Override
   public void drawPanelHeader(int setting1006, int setting1007, int setting1008) {
      ColorSetting colorSetting = (ColorSetting)this.setting;
      float setting1009 = this.module141 + this.module143 + (colorSetting.isColor8() ? 17.5F : 9.0F) + this.module142;
      boolean isSetting246 = this.isFlag60(setting1006, setting1007, this.module140 + 0.5, setting1009, this.module142 - 15.5F, 12.0);
      if (!isSetting246) {
         this.getSetting37();
      }

      if (this.isFlag59(setting1006, setting1007) && setting1008 == 1) {
         this.isSetting98 = !this.isSetting98;
         this.unidentifiedHelper7.setReverse(this.isSetting98);
         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }
      }

      if (setting1008 == 0 && this.isSetting98) {
         if (this.isFlag60(setting1006, setting1007, this.module140 + 0.5, this.module141 + this.module143 + 0.5F, this.module142 - 1.0F, this.module142 - 1.0F)) {
            DrawScreenScreen.colorBase = this;
            this.setting108 = 0;
         } else if (this.isFlag60(setting1006, setting1007, this.module140 + 0.5, this.module141 + this.module143 + 0.5F + this.module142, this.module142 - 1.0F, 8.0)) {
            DrawScreenScreen.colorBase = this;
            this.setting108 = 1;
         } else if (this.isFlag60(setting1006, setting1007, this.module140 + 0.5, this.module141 + this.module143 + 9.0F + this.module142, this.module142 - 1.0F, 8.0)) {
            DrawScreenScreen.colorBase = this;
            this.setting108 = 2;
         }

         if (isSetting246) {
            if (this.isSetting100) {
               ColorSetting setting1010 = colorSetting;

               try {
                  Color color = setting1010.createConfig3((new String(this.setting107)).trim());
                  this.setting.setValue(color);
               } catch (NumberFormatException numberFormatException) {
               }

               this.isSetting100 = false;
            } else {
               this.isSetting100 = true;
            }

            if (UI.createSetting81().isColor19()) {
               Managers.soundManager.createEvent63(SoundManager.event118);
            }
         }

         if (!this.setting.getText().equalsIgnoreCase("Global") && this.isFlag60(setting1006, setting1007, this.module140 + this.module142 - 14.5F, setting1009, 13.5, 12.0)) {
            boolean isSetting247 = !colorSetting.isColor9();
            colorSetting.getConfig(isSetting247);
            float[] setting1011 = ((ColorSetting)this.setting).createColor16();
            this.setting106 = new float[]{setting1011[0], setting1011[1], 1.0F - setting1011[2], setting1011[3]};
            if (UI.createSetting81().isColor19()) {
               Managers.soundManager.createEvent63(SoundManager.event118);
            }
         }
      }
   }

   @EventListener
   public void createSetting92(UnknownEvent3 unknownEvent3) {
      if (unknownEvent3.getSetting() == this.getSetting() && unknownEvent3.getEventPhase() == EventPhase.otherEVENT) {
         if (!this.isSetting99) {
            float[] setting1012 = ((ColorSetting)this.setting).createColor16();
            this.setting106 = new float[]{setting1012[0], setting1012[1], 1.0F - setting1012[2], setting1012[3]};
         }

         this.setting107 = Integer.toHexString(((ColorSetting)this.setting).createColor14()).toCharArray();
      }
   }

   @Override
   public void drawPanelFooter() {
   }

   @Override
   public void drawPanelButton(int setting1013) {
      if (this.isSetting100) {
         ColorSetting colorSetting = (ColorSetting)this.setting;
         switch (setting1013) {
            case 256:
               this.setting107 = Integer.toHexString(colorSetting.createColor14()).toCharArray();
               this.isSetting100 = false;
               break;
            case 257:
               ColorSetting setting1014 = colorSetting;

               try {
                  Color color = setting1014.createConfig3((new String(this.setting107)).trim());
                  this.setting.setValue(color);
               } catch (NumberFormatException numberFormatException) {
               }

               this.setting107 = Integer.toHexString(colorSetting.createColor14()).toCharArray();
               this.isSetting100 = false;
            case 258:
            default:
               break;
            case 259:
               if (this.setting107.length != 0) {
                  this.setting107 = ArrayUtils.remove(this.setting107, this.setting107.length - 1);
               }
         }
      }
   }

   @Override
   public void drawPanelKey(char movement130) {
      if (this.isSetting100 && this.setting107.length < 8 && this.isSetting40(movement130)) {
         this.setting107 = ArrayUtils.add(this.setting107, movement130);
      }
   }

   public boolean isSetting40(char setting1015) {
      return setting1015 >= '0' && setting1015 <= '9' || setting1015 >= 'A' && setting1015 <= 'F' || setting1015 >= 'a' && setting1015 <= 'f';
   }

   public float getSetting36() {
      float setting1016 = 20.5F;
      if (((ColorSetting)this.setting).isColor8()) {
         setting1016 = 29.5F;
      }

      return setting1016 + this.module142;
   }

   public void getSetting37() {
      this.isSetting100 = false;
   }

   public String getTimestamp11() {
      if (this.stopwatch.hasElapsed(250)) {
         this.isSetting101 = !this.isSetting101;
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
      }

      return this.isSetting101 && this.isSetting100 ? "_" : "";
   }

   public boolean isTimestamp2() {
      return this.isSetting100;
   }

   public float getTimestamp3() {
      return (float)this.unidentifiedHelper7.getEasedProgress();
   }
}
