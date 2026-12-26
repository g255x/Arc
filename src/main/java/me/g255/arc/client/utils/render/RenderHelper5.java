package me.g255.arc.client.utils.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.ArrayUtils;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;

public class RenderHelper5 extends DrawBase {
   private final Stopwatch stopwatch;
   private char[] module171;
   private boolean isModule98;
   private boolean isSetting103;

   public RenderHelper5(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper2, Setting setting1069, float setting1070, float setting1071) {
      super(categoryPanel, drawMatrixHelper2, setting1069, setting1070, setting1071);
      this.stopwatch = new StopwatchImpl();
      this.module171 = ((String)setting1069.getValue()).toCharArray();
   }

   @Override
   public void drawAt(DrawContext context, float setting1072, float setting1073, int setting1074, int setting1075) {
      this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
      this.module140 = setting1072;
      this.module141 = setting1073;
      int setting1076 = UI.isFlag41() ? -16777216 : -1;
      boolean isSetting255 = this.isFlag59(setting1074, setting1075);
      this.createIndex(context, this.createColor49(false, isSetting255).getRGB());
      String str = this.isModule98 ? new String(this.module171) + this.getTimestamp5() : this.setting.getLocalizedName() + Formatting.GRAY + " " + new String(this.module171);
      this.getValue95(context, str, setting1072 + 2.0F, setting1073 + UI.createSetting81().computeColor30(), setting1076);
   }

   @Override
   public void drawPanelHeader(int setting1077, int setting1078, int setting1079) {
      if (this.isFlag59(setting1077, setting1078)) {
         if (setting1079 == 0) {
            if (this.isModule98) {
               this.setting.setValue(new String(this.module171));
               this.isModule98 = false;
            } else {
               this.isModule98 = true;
            }

            if (UI.createSetting81().isColor19()) {
               Managers.soundManager.createEvent63(SoundManager.event118);
            }
         }
      } else {
         this.getTimestamp4();
      }
   }

   @Override
   public void drawPanelFooter() {
   }

   @Override
   public void drawPanelButton(int setting1080) {
      if (this.isModule98) {
         switch (setting1080) {
            case 256:
               this.module171 = ((String)this.setting.getValue()).toCharArray();
               this.isModule98 = false;
               break;
            case 257:
               this.setting.setValue(new String(this.module171));
               this.isModule98 = false;
            case 258:
            default:
               break;
            case 259:
               if (this.module171.length != 0) {
                  this.module171 = ArrayUtils.remove(this.module171, this.module171.length - 1);
               }
         }
      }
   }

   @Override
   public void drawPanelKey(char movement131) {
      if (this.isModule98) {
         this.module171 = ArrayUtils.add(this.module171, movement131);
      }
   }

   public void getTimestamp4() {
      this.isModule98 = false;
   }

   public boolean isTimestamp3() {
      return this.isModule98;
   }

   public String getTimestamp5() {
      if (this.stopwatch.hasElapsed(250)) {
         this.isSetting103 = !this.isSetting103;
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
      }

      return this.isSetting103 && this.isModule98 ? "_" : "";
   }
}
