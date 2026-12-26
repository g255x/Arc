package me.g255.arc.client.utils.render;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.gui.ScreenDrawScreen;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.Setting;

public class RenderHelper3 extends DrawBase {
   public RenderHelper3(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper, Setting module408, float module409, float module410) {
      super(categoryPanel, drawMatrixHelper, module408, module409, module410);
   }

   @Override
   public void drawAt(DrawContext context, float setting1059, float setting1060, int setting1061, int setting1062) {
      this.getValue96(RenderUtils.getTextHeight() + UI.createSetting81().computeColor29());
      this.module140 = setting1059;
      this.module141 = setting1060;
      boolean isSetting254 = this.isFlag59(setting1061, setting1062);
      this.createIndex(context, this.createColor49(true, isSetting254).getRGB());
      int setting1063 = UI.isFlag41() ? -16777216 : -1;
      String str = getIndex4(this.setting.getLocalizedName());
      this.getValue95(context, str, setting1059 + 2.0F, setting1060 + UI.createSetting81().computeColor30(), setting1063);
      this.getValue95(context, "§7[edit]", setting1059 + this.module142 - 2.0F - RenderUtils.getTextWidth("[edit]"), setting1060 + UI.createSetting81().computeColor30(), setting1063);
   }

   @Override
   public void drawPanelHeader(int setting1064, int setting1065, int setting1066) {
      if (this.isFlag59(setting1064, setting1065) && setting1066 == 0) {
         if (UI.createSetting81().isColor19()) {
            Managers.soundManager.createEvent63(SoundManager.event118);
         }

         MinecraftClient setting1067 = client;
         ScreenDrawScreen screenDrawScreen = new ScreenDrawScreen(new DrawBufferHelper((List)this.setting.getValue(), this.setting instanceof BlockListSetting));
         setting1067.setScreen(screenDrawScreen);
      }
   }

   @Override
   public void drawPanelFooter() {
   }

   @Override
   public void drawPanelButton(int setting1068) {
   }

   @Override
   public void drawPanelKey(char character7) {
   }
}
