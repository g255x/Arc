package me.g255.arc.client.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import org.lwjgl.BufferUtils;
import me.g255.arc.client.model.render.NearestLinearMode;
import me.g255.arc.client.model.render.RgbRgbaMode;

public class RenderHelper4 {
   public int otherThread;
   public int nextThread;
   private int targetThread;
   private boolean otherIsThread;

   public RenderHelper4(int thread29, char thread30, int thread31, byte[] thread32, RgbRgbaMode rgbRgbaMode, NearestLinearMode nearestLinearMode, int thread33, int thread34, NearestLinearMode nearestLinearMode2) {
      if (RenderSystem.isOnRenderThread()) {
         this.createIndex6(thread29, thread31, thread32, rgbRgbaMode, nearestLinearMode, nearestLinearMode2);
      } else {
         RenderSystem.recordRenderCall(() -> this.getValue31(thread29, thread31, thread32, rgbRgbaMode, nearestLinearMode, nearestLinearMode2));
      }
   }

   public RenderHelper4() {
   }

   protected void createIndex6(int index277, int index278, byte[] index279, RgbRgbaMode rgbRgbaMode, NearestLinearMode nearestLinearMode, NearestLinearMode nearestLinearMode2) {
      ByteBuffer byteBuffer = BufferUtils.createByteBuffer(index279.length).put(index279);
      this.createIndex7(index277, index278, byteBuffer, rgbRgbaMode, nearestLinearMode, nearestLinearMode2);
   }

   public void createIndex7(int index280, int index281, ByteBuffer byteBuffer, RgbRgbaMode rgbRgbaMode, NearestLinearMode nearestLinearMode, NearestLinearMode nearestLinearMode2) {
      this.otherThread = index280;
      this.nextThread = index281;
      if (!this.otherIsThread) {
         this.targetThread = RenderUtils2.getFramebuffer6();
         this.otherIsThread = true;
      }

      this.getValue29();
      RenderUtils2.getValue16();
      RenderUtils2.computeMatrix5(10242, 10497);
      RenderUtils2.computeMatrix5(10243, 10497);
      RenderUtils2.computeMatrix5(10241, nearestLinearMode.createValue75());
      RenderUtils2.computeMatrix5(10240, nearestLinearMode2.createValue75());
      byteBuffer.rewind();
      RenderUtils2.getValue15(rgbRgbaMode.createColor27(), index280, index281, rgbRgbaMode.createColor27(), byteBuffer);
      if (nearestLinearMode == NearestLinearMode.LinearMipmapLinear || nearestLinearMode2 == NearestLinearMode.LinearMipmapLinear) {
         RenderUtils2.getFramebuffer8();
      }
   }

   public boolean isFlag22() {
      return this.otherIsThread;
   }

   public void getValue28() {
      RenderUtils2.computeTexture4(this.targetThread);
   }

   public void getValue29() {
      this.getValue28();
   }

   public void getValue30() {
      RenderUtils2.getShader8(this.targetThread);
      this.otherIsThread = false;
   }

   private void getValue31(int value180, int value181, byte[] nextByteValue, RgbRgbaMode rgbRgbaMode, NearestLinearMode nearestLinearMode, NearestLinearMode nearestLinearMode2) {
      this.createIndex6(value180, value181, nextByteValue, rgbRgbaMode, nearestLinearMode, nearestLinearMode2);
   }
}
