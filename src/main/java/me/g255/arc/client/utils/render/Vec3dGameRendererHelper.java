package me.g255.arc.client.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.nio.ByteBuffer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4fStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.system.MemoryUtil;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.render.LinesTrianglesMode;
import me.g255.arc.client.model.render.ShaderUniformType;
import me.g255.arc.client.render.ColorManager;

public class Vec3dGameRendererHelper {
   public static boolean currentIsMatrix;
   public boolean lastIsMatrix;
   public double color11;
   private final LinesTrianglesMode linesTrianglesMode;
   private final int color12;
   private final int color13;
   private final int color14;
   private final int color15;
   private ByteBuffer byteBuffer;
   private long vector;
   private long otherVector;
   private ByteBuffer byteBuffer2;
   private long nextVector;
   private int targetVector;
   private int prevVector;
   private boolean otherIsVector;
   private boolean nextIsVector;
   private double currentVector;
   private double lastVector;
   private boolean targetIsVector;

   public Vec3dGameRendererHelper(LinesTrianglesMode linesTrianglesMode2, ShaderUniformType... value) {
      this.lastIsMatrix = false;
      this.color11 = 1.0;
      int vector233 = 0;

      for (int index290 = 0; index290 < value.length; index290++) {
         vector233 += value[index290].newColor;
      }

      this.linesTrianglesMode = linesTrianglesMode2;
      this.color12 = vector233 * linesTrianglesMode2.value37;
      this.byteBuffer = BufferUtils.createByteBuffer(this.color12 * 256 * 4);
      this.vector = MemoryUtil.memAddress0(this.byteBuffer);
      this.byteBuffer2 = BufferUtils.createByteBuffer(linesTrianglesMode2.value37 * 512 * 4);
      this.nextVector = MemoryUtil.memAddress0(this.byteBuffer2);
      this.color13 = RenderUtils2.getTexture2();
      RenderUtils2.setFramebuffer(this.color13);
      this.color14 = RenderUtils2.getFramebuffer5();
      RenderUtils2.setValue4(this.color14);
      this.color15 = RenderUtils2.getFramebuffer5();
      RenderUtils2.setFramebuffer2(this.color15);
      int index291 = 0;

      for (int index292 = 0; index292 < value.length; index292++) {
         ShaderUniformType unidentifiedOption = value[index292];
         RenderUtils2.createShader6(index292);
         RenderUtils2.createShader7(index292, unidentifiedOption.tempColor, unidentifiedOption.getColor3(), unidentifiedOption.otherIsColor, vector233, (long)index291);
         index291 += unidentifiedOption.newColor;
      }

      RenderUtils2.setFramebuffer(0);
      RenderUtils2.setValue4(0);
      RenderUtils2.setFramebuffer2(0);
   }

   public void createValue68() {
      RenderUtils2.getShader5(this.color15);
      RenderUtils2.getShader5(this.color14);
      RenderUtils2.getShader6(this.color13);
   }

   public void createVector31() {
      if (this.otherIsVector) {
         throw new IllegalStateException("Mesh.begin() called while already building.");
      }

      this.otherVector = this.vector;
      this.targetVector = 0;
      this.prevVector = 0;
      this.otherIsVector = true;
      this.nextIsVector = VertexSorterState.isFlag75;
      if (this.nextIsVector) {
         Vec3d vec = Mc.client.gameRenderer.getCamera().getPos();
         this.currentVector = vec.x;
         this.lastVector = vec.z;
      } else {
         this.currentVector = 0.0;
         this.lastVector = 0.0;
      }
   }

   public Vec3dGameRendererHelper putPosition(double vector234, double vector235, double vector236) {
      long vector237 = this.otherVector;
      MemoryUtil.memPutFloat(vector237, (float)(vector234 - this.currentVector));
      MemoryUtil.memPutFloat(vector237 + 4L, (float)vector235);
      MemoryUtil.memPutFloat(vector237 + 8L, (float)(vector236 - this.lastVector));
      this.otherVector += 12L;
      return this;
   }

   public Vec3dGameRendererHelper putTexture(double color868, double color869) {
      long color870 = this.otherVector;
      MemoryUtil.memPutFloat(color870, (float)color868);
      MemoryUtil.memPutFloat(color870 + 4L, (float)color869);
      this.otherVector += 8L;
      return this;
   }

   public Vec3dGameRendererHelper computeColor35(Color color) {
      long color871 = this.otherVector;
      MemoryUtil.memPutByte(color871, (byte)color.getRed());
      MemoryUtil.memPutByte(color871 + 1L, (byte)color.getGreen());
      MemoryUtil.memPutByte(color871 + 2L, (byte)color.getBlue());
      MemoryUtil.memPutByte(color871 + 3L, (byte)(color.getAlpha() * (float)this.color11));
      this.otherVector += 4L;
      return this;
   }

   public int nextVertexIndex() {
      return this.targetVector++;
   }

   public void putIndex(int color872, int color873) {
      long color874 = this.nextVector + (long)this.prevVector * 4L;
      MemoryUtil.memPutInt(color874, color872);
      MemoryUtil.memPutInt(color874 + 4L, color873);
      this.prevVector += 2;
      this.createValue63();
   }

   public void getValue91(int value192, int value193, int value194, int value195) {
      long timestamp59 = this.nextVector + (long)this.prevVector * 4L;
      MemoryUtil.memPutInt(timestamp59, value192);
      MemoryUtil.memPutInt(timestamp59 + 4L, value193);
      MemoryUtil.memPutInt(timestamp59 + 8L, value194);
      MemoryUtil.memPutInt(timestamp59 + 12L, value194);
      MemoryUtil.memPutInt(timestamp59 + 16L, value195);
      MemoryUtil.memPutInt(timestamp59 + 20L, value192);
      this.prevVector += 6;
      this.createValue63();
   }

   public void getValue92(int value196, int value197, int value198) {
      long timestamp60 = this.nextVector + (long)this.prevVector * 4L;
      MemoryUtil.memPutInt(timestamp60, value196);
      MemoryUtil.memPutInt(timestamp60 + 4L, value197);
      MemoryUtil.memPutInt(timestamp60 + 8L, value198);
      this.prevVector += 3;
      this.createValue63();
   }

   public void createValue63() {
      if ((this.targetVector + 1) * this.color12 >= this.byteBuffer.capacity()) {
         int value199 = this.getValue93();
         int value200 = this.byteBuffer.capacity() * 2;
         if (value200 % this.color12 != 0) {
            value200 += value200 % this.color12;
         }

         ByteBuffer byteBuffer3 = BufferUtils.createByteBuffer(value200);
         MemoryUtil.memCopy(MemoryUtil.memAddress0(this.byteBuffer), MemoryUtil.memAddress0(byteBuffer3), value199);
         this.byteBuffer = byteBuffer3;
         this.vector = MemoryUtil.memAddress0(this.byteBuffer);
         this.otherVector = this.vector + value199;
      }

      if (this.prevVector * 4 >= this.byteBuffer2.capacity()) {
         int value201 = this.byteBuffer2.capacity() * 2;
         if (value201 % this.linesTrianglesMode.value37 != 0) {
            value201 += value201 % (this.linesTrianglesMode.value37 * 4);
         }

         ByteBuffer byteBuffer4 = BufferUtils.createByteBuffer(value201);
         MemoryUtil.memCopy(MemoryUtil.memAddress0(this.byteBuffer2), MemoryUtil.memAddress0(byteBuffer4), this.prevVector * 4L);
         this.byteBuffer2 = byteBuffer4;
         this.nextVector = MemoryUtil.memAddress0(this.byteBuffer2);
      }
   }

   public void createValue64() {
      if (!this.otherIsVector) {
         throw new IllegalStateException("Mesh.end() called while not building.");
      }

      if (this.prevVector > 0) {
         RenderUtils2.setValue4(this.color14);
         RenderUtils2.getFramebuffer3(34962, this.byteBuffer.limit(this.getValue93()));
         RenderUtils2.setValue4(0);
         RenderUtils2.setFramebuffer2(this.color15);
         RenderUtils2.getFramebuffer3(34963, this.byteBuffer2.limit(this.prevVector * 4));
         RenderUtils2.setFramebuffer2(0);
      }

      this.otherIsVector = false;
   }

   public void renderMatrix39(long matrix656, int matrix657, MatrixStack matrices) {
      label30: {
         label29: {
            RenderUtils2.getFramebuffer11();
            if (this.lastIsMatrix) {
               RenderUtils2.getValue18();
               if (matrix656 <= 0L) {
                  break label29;
               }
            } else {
               RenderUtils2.getValue19();
            }

            if (matrix656 <= 0L) {
               break label30;
            }
         }

         if (currentIsMatrix) {
            RenderUtils2.getValue21();
         } else {
            RenderUtils2.getValue20();
         }
      }

      RenderUtils2.getValue24();
      Vec3dGameRendererHelper matrix658 = this;
      if (matrix657 < 0) {
         if (this.nextIsVector) {
            Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
            matrix4fStack.pushMatrix();
            if (matrix657 < 0 && matrices != null) {
               matrix4fStack.mul(matrices.peek().getPositionMatrix());
            }

            Vec3d vec = Mc.client.gameRenderer.getCamera().getPos();
            matrix4fStack.translate(0.0F, (float)(-vec.y), 0.0F);
         }

         matrix658 = this;
      }

      matrix658.targetIsVector = true;
   }

   public void renderMatrix40(MatrixStack matrices) {
      if (this.otherIsVector) {
         this.createValue64();
      }

      if (this.prevVector > 0) {
         boolean isMatrix12 = this.targetIsVector;
         if (!isMatrix12) {
            this.renderMatrix39(4604L, -883759551, matrices);
         }

         this.getColor2();
         ColorManager.colorManager.computeMatrix15();
         RenderUtils2.setFramebuffer(this.color13);
         RenderUtils2.getFramebuffer4(this.linesTrianglesMode.createValue55(), this.prevVector);
         RenderUtils2.setFramebuffer(0);
         if (!isMatrix12) {
            this.computeColor36();
         }
      }
   }

   public void computeColor36() {
      if (this.nextIsVector) {
         RenderSystem.getModelViewStack().popMatrix();
      }

      RenderUtils2.getValue17();
      this.targetIsVector = false;
   }

   public boolean isItemStack12() {
      return this.otherIsVector;
   }

   protected void getColor2() {
   }

   private int getValue93() {
      return (int)(this.otherVector - this.vector);
   }
}
