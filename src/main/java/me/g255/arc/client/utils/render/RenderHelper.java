package me.g255.arc.client.utils.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.setting.Setting;

public class RenderHelper extends DrawBase {
   public RenderHelper(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper, Setting module401, float module402, float module403) {
      super(categoryPanel, drawMatrixHelper, module401, module402, module403);
   }

   @Override
   public void drawAt(DrawContext context, float module404, float module405, int module406, int module407) {
      this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
      this.module140 = module404;
      this.module141 = module405;
      boolean isSetting252 = this.isFlag59(module406, module407);
      this.createIndex(context, this.createColor49((Boolean)this.setting.getValue(), isSetting252).getRGB());
      int setting1055 = UI.isFlag41() ? -16777216 : -1;
      this.getValue95(context, getIndex4(this.setting.getLocalizedName()), module404 + 2.0F, module405 + UI.createSetting81().computeColor30(), setting1055);
   }

   @Override
   public void drawPanelHeader(int setting1056, int setting1057, int setting1058) {
      if (this.isFlag59(setting1056, setting1057) && setting1058 == 0) {
         boolean isSetting253 = (Boolean)this.setting.getValue();
         this.setting.setValue(!isSetting253);
         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }
      }
   }

   @Override
   public void drawPanelFooter() {
   }

   @Override
   public void drawPanelButton(int value173) {
   }

   @Override
   public void drawPanelKey(char character5) {
   }
}
