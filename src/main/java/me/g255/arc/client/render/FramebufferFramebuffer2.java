package me.g255.arc.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import me.g255.arc.client.Mc;

public class FramebufferFramebuffer2 extends Framebuffer {
   private static final FramebufferFramebuffer2 oldFramebuffer = new FramebufferFramebuffer2();
   private int framebuffer3;
   private int framebuffer4;
   private static final long newFramebuffer = 0L;

   public FramebufferFramebuffer2() {
      super(true);
      this.setClearColor(1.0F, 1.0F, 1.0F, 0.0F);
   }

   public static void setFramebuffer4(Runnable runnable) {
      setFramebuffer5(Mc.client.getFramebuffer(), runnable);
   }

   public static void setFramebuffer5(Framebuffer framebuffer, Runnable runnable) {
      RenderSystem.assertOnRenderThreadOrInit();
      oldFramebuffer.resize(framebuffer.textureWidth, framebuffer.textureHeight, false);
      GlStateManager._glBindFramebuffer(36008, framebuffer.fbo);
      GlStateManager._glBindFramebuffer(36009, oldFramebuffer.fbo);
      GlStateManager._glBlitFrameBuffer(0, 0, oldFramebuffer.textureWidth, oldFramebuffer.textureHeight, 0, 0, oldFramebuffer.textureWidth, oldFramebuffer.textureHeight, 16384, 9729);
      oldFramebuffer.beginWrite(true);
      runnable.run();
      oldFramebuffer.endWrite();
      GlStateManager._glBindFramebuffer(36008, oldFramebuffer.fbo);
      GlStateManager._glBindFramebuffer(36009, framebuffer.fbo);
      GlStateManager._glBlitFrameBuffer(0, 0, oldFramebuffer.textureWidth, oldFramebuffer.textureHeight, 0, 0, oldFramebuffer.textureWidth, oldFramebuffer.textureHeight, 16384, 9729);
      oldFramebuffer.clear(false);
      framebuffer.beginWrite(false);
   }

   public void resize(int width, int height, boolean getError) {
      if (this.textureWidth != width || this.textureHeight != height) {
         super.resize(width, height, false);
      }
   }

   public void initFbo(int width, int height, boolean getError) {
      RenderSystem.assertOnRenderThreadOrInit();
      this.viewportWidth = width;
      this.viewportHeight = height;
      this.textureWidth = width;
      this.textureHeight = height;
      int framebuffer58 = GlStateManager.glGenFramebuffers();
      this.fbo = framebuffer58;
      GlStateManager._glBindFramebuffer(36160, this.fbo);
      this.framebuffer3 = GlStateManager.glGenRenderbuffers();
      GlStateManager._glBindRenderbuffer(36161, this.framebuffer3);
      GlStateManager._glRenderbufferStorage(36161, 32856, width, height);
      GlStateManager._glBindRenderbuffer(36161, 0);
      this.framebuffer4 = GlStateManager.glGenRenderbuffers();
      GlStateManager._glBindRenderbuffer(36161, this.framebuffer4);
      GlStateManager._glRenderbufferStorage(36161, 6402, width, height);
      GlStateManager._glBindRenderbuffer(36161, 0);
      GlStateManager._glFramebufferRenderbuffer(36160, 36064, 36161, this.framebuffer3);
      GlStateManager._glFramebufferRenderbuffer(36160, 36096, 36161, this.framebuffer4);
      int framebuffer59 = MinecraftClient.getInstance().getFramebuffer().getColorAttachment();
      this.colorAttachment = framebuffer59;
      int framebuffer60 = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
      this.depthAttachment = framebuffer60;
      this.checkFramebufferStatus();
      this.clear(getError);
      this.endRead();
   }

   public void delete() {
      RenderSystem.assertOnRenderThreadOrInit();
      this.endRead();
      this.endWrite();
      if (this.fbo > -1) {
         GlStateManager._glBindFramebuffer(36160, 0);
         GlStateManager._glDeleteFramebuffers(this.fbo);
         this.fbo = -1;
      }

      if (this.framebuffer3 > -1) {
         GlStateManager._glDeleteRenderbuffers(this.framebuffer3);
         this.framebuffer3 = -1;
      }

      if (this.framebuffer4 > -1) {
         GlStateManager._glDeleteRenderbuffers(this.framebuffer4);
         this.framebuffer4 = -1;
      }

      this.colorAttachment = -1;
      this.depthAttachment = -1;
      this.textureWidth = -1;
      this.textureHeight = -1;
   }
}
