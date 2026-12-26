package me.g255.arc.client.utils.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.api.RenderInputHandler;
import me.g255.arc.client.render.BufferVertexBase;

public class RenderHelper2 extends BufferVertexBase implements RenderInputHandler {
   public float widget6;
   public float widget7;
   public float widget8;

   public RenderHelper2(float widget427) {
      this.module140 = widget427;
      this.module141 = 15.0F;
      this.module142 = 105.0F;
      this.module143 = 15.0F;
   }

   @Override
   public void renderAt(DrawContext context, int value174, int value175) {
   }

   @Override
   public void drawPanelHeader(int value176, int value177, int value178) {
   }

   @Override
   public void drawPanelFooter() {
   }

   @Override
   public void drawPanelButton(int value179) {
   }

   @Override
   public void drawPanelKey(char character6) {
   }
}
