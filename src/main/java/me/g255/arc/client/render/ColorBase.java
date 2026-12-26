package me.g255.arc.client.render;

import java.awt.Color;
import me.g255.arc.client.api.RenderInputHandler;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.ColorHelper2;
import me.g255.arc.client.utils.render.RenderHelper2;

public abstract class ColorBase extends BufferVertexBase implements RenderInputHandler {
   public final RenderHelper2 renderHelper2;
   public final ColorHelper2 colorHelper2 = new ColorHelper2();
   private static final Color module145 = new Color(255, 255, 255, 40);
   private static final Color module146 = new Color(0, 0, 0, 0);
   private static final long module144 = 0L;
   private static final long color6 = 0L;

   public ColorBase(RenderHelper2 renderHelper22, float color630, float color631, float color632) {
      this.renderHelper2 = renderHelper22;
      this.module140 = color630;
      this.module141 = color631;
      this.module142 = color632;
      this.module143 = 13.0F;
   }

   public Color createColor49(boolean isColor33, boolean isColor34) {
      Color color;
      if (isColor33) {
         int color633 = UI.createSetting81().getColor20(this.module141);
         if (isColor34) {
            color = new Color(ColorUtils.createColor43(color633, 200), true);
         } else {
            color = new Color(ColorUtils.createColor43(color633, 160), true);
         }
      } else if (isColor34) {
         int color634 = UI.createSetting81().getColor20(this.module141);
         color = new Color(ColorUtils.createColor43(color634, 60), true);
      } else {
         color = module146;
      }

      return this.colorHelper2.createColor32(color, 150L, Easing.QUINT_OUT);
   }

   @Override
   public abstract void drawPanelHeader(int color635, int color636, int color637);

   @Override
   public abstract void drawPanelFooter();

   @Override
   public abstract void drawPanelButton(int color638);

   public RenderHelper2 getRenderHelper2() {
      return this.renderHelper2;
   }
}
