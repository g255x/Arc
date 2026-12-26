package me.g255.arc.client.module;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.module.client.HUD;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;

public class Watermark extends RenderModule {
   private static final Identifier module16 = Identifier.of("arc", "textures/logo.png");
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Logo", "Replace watermark with logo", false));
   Setting numberSetting1_1 = this.registerSetting(new NumberSetting("Scale", "", 0.1F, 1.0F, 3.0F, this::isNumberSetting1Visible));
   public String text;

   public Watermark() {
      super("Watermark", "");
      Object[] setting844 = new Object[]{"Arc", "1.1.1"};
      this.text = String.format("%s §fv%s", setting844);
      this.computeSetting();
      this.numberSetting1_1.setValue(0.0F);
      this.numberSetting2.setValue(0.0F);
   }

   @Override
   public void onPreRender() {
   }

   @Override
   public void render(DrawContext context) {
      if ((Boolean)this.booleanSetting1_1.getValue()) {
         int setting845 = HUD.createSetting137().computeEvent100((this.computeSetting21() + 18.0) / RenderUtils.getTextHeight());
         RenderSystem.setShaderColor((setting845 >> 16 & 0xFF) / 255.0F, (setting845 >> 8 & 0xFF) / 255.0F, (setting845 & 0xFF) / 255.0F, 1.0F);
         RenderSystem.enableBlend();
         Identifier setting846 = module16;
         int setting847 = (int)this.add();
         int setting848 = (int)this.computeSetting21();
         int setting849 = (int)(75.0F * (Float)this.numberSetting1_1.getValue());
         int setting850 = (int)(27.0F * (Float)this.numberSetting1_1.getValue());
         int setting851 = (int)(75.0F * (Float)this.numberSetting1_1.getValue());
         int setting852 = (int)(27.0F * (Float)this.numberSetting1_1.getValue());
         int setting853 = setting851;
         int setting854 = setting850;
         int setting855 = setting849;
         int setting856 = setting848;
         int setting857 = setting847;
         Identifier id = setting846;
         context.drawTexture(id, setting857, setting856, 0.0F, 0.0F, setting855, setting854, setting853, setting852);
         RenderSystem.disableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      } else {
         this.createColor25(context, this.text, this.add(), this.computeSetting21());
      }
   }

   @Override
   public float getCornerOffsetX() {
      return super.getCornerOffsetX() + ((Boolean)this.booleanSetting1_1.getValue() ? 75.0F * (Float)this.numberSetting1_1.getValue() : RenderUtils.getTextWidth(this.text));
   }

   @Override
   public float getCornerOffsetY() {
      return super.getCornerOffsetY() + ((Boolean)this.booleanSetting1_1.getValue() ? 27.0F * (Float)this.numberSetting1_1.getValue() : RenderUtils.getTextHeight());
   }

   private Boolean isNumberSetting1Visible() {
      return (Boolean)this.booleanSetting1_1.getValue();
   }
}
