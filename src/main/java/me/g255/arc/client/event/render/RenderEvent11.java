package me.g255.arc.client.event.render;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.UnknownEvent2;

@CancellableEvent
public class RenderEvent11 extends UnknownEvent2 {
   private final Text text;
   private final DrawContext context;
   private final TextRenderer textRenderer;
   private final double event61;
   private final double event62;
   private final int event63;
   public static boolean isEvent117;

   public RenderEvent11(Text event237, DrawContext context2, TextRenderer textRenderer2, double event238, double event239, int event240) {
      this.context = context2;
      this.textRenderer = textRenderer2;
      this.text = event237;
      this.event61 = event238;
      this.event62 = event239;
      this.event63 = event240;
   }

   public DrawContext getContext() {
      return this.context;
   }

   public MatrixStack renderMatrix32() {
      return this.context.getMatrices();
   }

   public TextRenderer getTextRenderer() {
      return this.textRenderer;
   }

   public double computeMatrix12() {
      return this.event61;
   }

   public double computeAmount2() {
      return this.event62;
   }

   public int computeValue5() {
      return this.event63;
   }

   public Text getText() {
      return this.text;
   }
}
