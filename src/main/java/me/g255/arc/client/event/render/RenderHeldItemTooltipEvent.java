package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;

import net.minecraft.text.Text;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class RenderHeldItemTooltipEvent extends DrawContextEvent {
   private int event71;
   private int event72;
   private Text text;
   public static boolean isEvent124;

   public RenderHeldItemTooltipEvent(DrawContext context, Text event252) {
      super(context);
      this.text = event252;
   }

   public boolean isEvent25() {
      boolean isEvent168;
      if (this.event71 != 0 && this.event72 != 0) {
         isEvent168 = true;
      } else {
         isEvent168 = false;
      }

      return isEvent168;
   }

   public int getValue76() {
      return this.event71;
   }

   public void getValue77(int value70) {
      this.event71 = value70;
   }

   public int computeValue10() {
      return this.event72;
   }

   public void setValue5(int value71) {
      this.event72 = value71;
   }

   public Text getText() {
      return this.text;
   }

   public void setText(Text targetText) {
      this.text = targetText;
   }
}
