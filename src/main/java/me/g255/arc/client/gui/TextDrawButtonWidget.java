package me.g255.arc.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ButtonWidget.PressAction;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.manager.RenderUtils;

public class TextDrawButtonWidget extends ButtonWidget {
   private final Text text;
   public static boolean nextIsWidget;

   public TextDrawButtonWidget(int widget88, int widget89, Text widget90, PressAction pressAction) {
      super(5, widget88, widget89, 10, widget90, pressAction, DEFAULT_NARRATION_SUPPLIER);
      this.text = widget90;
   }

   public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
      Text widget91 = this.text;
      RenderUtils.computeGlyph3(context, widget91.getString(), this.getX(), this.getY(), 16777215 | MathHelper.ceil(this.alpha * 255.0F) << 24);
      if (this.isSelected()) {
         int widget92 = this.getX();
         int widget93 = this.getY() + this.height - 1;
         int widget94 = this.getX() + this.width;
         int widget95 = this.getY() + this.height - 2;
         int widget96 = widget94;
         int widget97 = widget93;
         int widget98 = widget92;
         context.fill(widget98, widget97, widget96, widget95, -1);
      }
   }
}
