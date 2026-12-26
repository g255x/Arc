package me.g255.arc.client.module;

import java.awt.Color;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.SmoothedValue;
import java.util.HashMap;

public abstract class DrawRenderModule extends RenderModule {
   SmoothedValue unidentifiedHelper9_1;
   SmoothedValue unidentifiedHelper92_1;
   Setting setting;
   public String text;
   float prevSetting;
   private static final long nextSetting = 0L;
   private static final String targetSetting = "Animation";
   private static final Map currentSetting = new HashMap();

   public DrawRenderModule(String str, String setting384) {
      super(str, "");
      this.unidentifiedHelper9_1 = new SmoothedValue();
      this.unidentifiedHelper92_1 = new SmoothedValue();
      this.setting = this.registerSetting(new BooleanSetting(targetSetting, "", true));
   }

   @Override
   public void onPreRender() {
      if ((Boolean)this.setting.getValue()) {
         this.prevSetting = (float)this.unidentifiedHelper9_1.createAmount((double)this.add(), 300L, Easing.BACK_OUT);
      } else {
         this.prevSetting = this.add();
      }
   }

   @Override
   public void render(DrawContext context) {
      if (this.text != null) {
         this.createColor25(context, this.text, this.prevSetting, this.computeSetting21());
      }
   }

   @Override
   public void renderWithRoundedCorners(DrawContext context) {
      RenderUtils.renderGlyph3(context.getMatrices(), this.prevSetting, this.computeSetting21(), this.getCornerOffsetX(), this.getCornerOffsetY(), (Float)this.numberSetting3.getValue(), (Color)this.colorSetting1.getValue());
   }

   @Override
   public float getCornerOffsetX() {
      if (this.text == null) {
         return 1.0F;
      }

      if ((Boolean)this.setting.getValue()) {
         return (float)this.unidentifiedHelper92_1.createAmount((double)(RenderUtils.getTextWidth(this.text) + super.getCornerOffsetX()), 300L, Easing.BACK_OUT);
      }

      return RenderUtils.getTextWidth(this.text) + super.getCornerOffsetX();
   }

   @Override
   public float getCornerOffsetY() {
      return RenderUtils.getTextHeight() + super.getCornerOffsetY();
   }
}
