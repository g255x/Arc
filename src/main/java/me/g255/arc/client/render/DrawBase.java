package me.g255.arc.client.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.DrawMatrixHelper;

public abstract class DrawBase extends ColorBase {
   public final Setting setting;
   public final DrawMatrixHelper drawMatrixHelper;

   public DrawBase(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper2, Setting setting858, float setting859, float setting860) {
      super(categoryPanel, setting859, setting860, 100.0F);
      this.drawMatrixHelper = drawMatrixHelper2;
      this.setting = setting858;
   }

   @Override
   public void renderAt(DrawContext context, int setting861, int setting862) {
      this.drawAt(context, this.module140, this.module141, setting861, setting862);
   }

   public abstract void drawAt(DrawContext setting863, float setting864, float setting865, int setting866, int setting867);

   public Setting getSetting() {
      return this.setting;
   }
}
