package me.g255.arc.client.utils.render;

import me.g255.arc.client.manager.TextManager;
import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.gui.DrawScreenScreen;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.KeybindAction;

public class DrawHelper extends DrawBase {
   private boolean isModule93;

   public DrawHelper(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper, Setting module372, float module373, float module374) {
      super(categoryPanel, drawMatrixHelper, module372, module373, module374);
   }

   @Override
   public void drawAt(DrawContext context, float setting923, float setting924, int setting925, int setting926) {
      this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
      this.module140 = setting923;
      this.module141 = setting924;
      KeybindAction unidentifiedHelper17 = (KeybindAction)this.setting.getValue();
      String str = this.isModule93 ? "..." : unidentifiedHelper17.createConfig6();
      boolean isSetting243 = this.isFlag59(setting925, setting926);
      this.createIndex(context, this.createColor49(false, isSetting243).getRGB());
      int setting927 = UI.isFlag41() ? -16777216 : -1;
      FontLoader.fontRenderer3.renderMatrix15(context.getMatrices(), "A", setting923 + 2.0F, setting924 + UI.createSetting81().computeColor30(), setting927);
      String setting928;
      if (isSetting243 && DrawScreenScreen.currentIsTexture) {
         setting928 = TextManager.computeConfig11(unidentifiedHelper17.lastIsConfig ? "arc-gui-bind-hold" : "arc-gui-bind-toggle");
      } else {
         setting928 = getIndex4(this.setting.getLocalizedName());
      }

      String setting929 = str.length() != 1 ? getIndex4(str) : str;
      float setting930 = RenderUtils.getTextWidth(setting929);
      this.getValue95(context, setting928, setting923 + 13.0F, setting924 + UI.createSetting81().computeColor30(), setting927);
      this.getValue95(context, setting929, setting923 + this.module142 - setting930 - 2.0F, setting924 + UI.createSetting81().computeColor30(), -5592406);
   }

   @Override
   public void drawPanelHeader(int setting931, int setting932, int setting933) {
      if (this.isModule93) {
         ((KeybindSetting)this.setting).computeSetting20(1000 + setting933);
         this.isModule93 = false;
      } else if (this.isFlag59(setting931, setting932)) {
         if (this.isModule93) {
            if (setting933 == 0) {
               this.isModule93 = false;
            }
         } else if (setting933 == 0) {
            if (DrawScreenScreen.currentIsTexture) {
               KeybindAction unidentifiedHelper17 = (KeybindAction)this.setting.getValue();
               unidentifiedHelper17.lastIsConfig = !unidentifiedHelper17.lastIsConfig;
            } else {
               this.isModule93 = true;
            }
         } else if (setting933 == 2) {
            ((KeybindSetting)this.setting).computeSetting20(-1);
         }

         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }
      }
   }

   @Override
   public void drawPanelFooter() {
   }

   @Override
   public void drawPanelButton(int setting934) {
      if (this.isModule93) {
         if (setting934 != 256 && setting934 != 259 && setting934 != 261) {
            ((KeybindSetting)this.setting).computeSetting20(setting934);
         } else {
            ((KeybindSetting)this.setting).computeSetting20(-1);
         }

         this.isModule93 = false;
      }
   }

   @Override
   public void drawPanelKey(char setting935) {
   }

   public boolean isFlag56() {
      return this.isModule93;
   }

   public void getValue86() {
      this.isModule93 = false;
   }
}
