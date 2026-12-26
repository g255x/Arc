package me.g255.arc.client.utils.render;

import me.g255.arc.client.Mc;

public class ChamsFramebufferHelper {
   private int framebuffer5;
   public int framebuffer6;
   public double framebuffer7 = 1.0;
   public int framebuffer8;
   public int framebuffer9;

   public ChamsFramebufferHelper(double framebuffer66) {
      this.framebuffer7 = framebuffer66;
      this.computeFramebuffer2();
   }

   public ChamsFramebufferHelper() {
      this.computeFramebuffer2();
   }

   private void computeFramebuffer2() {
      this.framebuffer5 = RenderUtils2.getFramebuffer7();
      this.computeFramebuffer3();
      this.framebuffer6 = RenderUtils2.getFramebuffer6();
      RenderUtils2.setTexture(this.framebuffer6);
      RenderUtils2.getValue16();
      RenderUtils2.computeMatrix5(10242, 33071);
      RenderUtils2.computeMatrix5(10243, 33071);
      RenderUtils2.computeMatrix5(10241, 9729);
      RenderUtils2.computeMatrix5(10240, 9729);
      this.framebuffer8 = (int)(Mc.client.getWindow().getFramebufferWidth() * this.framebuffer7);
      this.framebuffer9 = (int)(Mc.client.getWindow().getFramebufferHeight() * this.framebuffer7);
      RenderUtils2.getValue15(6407, this.framebuffer8, this.framebuffer9, 6407, null);
      RenderUtils2.getFramebuffer9(this.framebuffer6);
      this.computeFramebuffer5();
   }

   public void computeFramebuffer3() {
      RenderUtils2.getFramebuffer2(this.framebuffer5);
   }

   public void computeFramebuffer4() {
      RenderUtils2.computeShader(this.framebuffer8, this.framebuffer9);
   }

   public void computeFramebuffer5() {
      Mc.client.getFramebuffer().beginWrite(false);
   }

   public void computeFramebuffer6() {
      RenderUtils2.setShader2(this.framebuffer5);
      RenderUtils2.getShader8(this.framebuffer6);
      this.computeFramebuffer2();
   }
}
