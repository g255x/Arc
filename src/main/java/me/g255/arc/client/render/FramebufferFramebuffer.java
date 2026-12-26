package me.g255.arc.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.opengl.GL30;
import java.util.HashMap;

public class FramebufferFramebuffer extends Framebuffer {
   public static final int prevFramebuffer = GL30.glGetInteger(36183);
   private static final Map INSTANCES = new HashMap();
   private final int currentFramebuffer;
   private int lastFramebuffer;
   private int firstFramebuffer;
   public static int tempFramebuffer;
   private static final long targetFramebuffer = 0L;

   public FramebufferFramebuffer(int framebuffer46) {
      super(true);
      this.currentFramebuffer = framebuffer46;
      this.setClearColor(1.0F, 1.0F, 1.0F, 0.0F);
   }

   public static FramebufferFramebuffer createFramebuffer6(int framebuffer47) {
      Map framebuffer48 = INSTANCES;
      Integer framebuffer49 = framebuffer47;
      final int framebuffer50 = framebuffer47;
      Function function2 = new Function() {
         @Override
         public Object apply(Object framebuffer51) {
            return FramebufferFramebuffer.createFramebuffer8(framebuffer50, (Integer)framebuffer51);
         }
      };
      Integer integer = framebuffer49;
      return (FramebufferFramebuffer)framebuffer48.computeIfAbsent(integer, function2);
   }

   public static void createFramebuffer7(int framebuffer52, Runnable runnable) {
      computeFramebuffer7(Math.min(16, prevFramebuffer), MinecraftClient.getInstance().getFramebuffer(), runnable);
   }

   public static void computeFramebuffer7(int framebuffer53, Framebuffer framebuffer, Runnable runnable) {
      RenderSystem.assertOnRenderThreadOrInit();
      FramebufferFramebuffer framebufferFramebuffer = createFramebuffer6(framebuffer53);
      framebufferFramebuffer.resize(framebuffer.textureWidth, framebuffer.textureHeight, false);
      GlStateManager._glBindFramebuffer(36008, framebuffer.fbo);
      GlStateManager._glBindFramebuffer(36009, framebufferFramebuffer.fbo);
      tempFramebuffer = framebufferFramebuffer.fbo;
      GlStateManager._glBlitFrameBuffer(0, 0, framebufferFramebuffer.textureWidth, framebufferFramebuffer.textureHeight, 0, 0, framebufferFramebuffer.textureWidth, framebufferFramebuffer.textureHeight, 16384, 9729);
      framebufferFramebuffer.beginWrite(true);
      runnable.run();
      framebufferFramebuffer.endWrite();
      GlStateManager._glBindFramebuffer(36008, framebufferFramebuffer.fbo);
      GlStateManager._glBindFramebuffer(36009, framebuffer.fbo);
      GlStateManager._glBlitFrameBuffer(0, 0, framebufferFramebuffer.textureWidth, framebufferFramebuffer.textureHeight, 0, 0, framebufferFramebuffer.textureWidth, framebufferFramebuffer.textureHeight, 16384, 9729);
      framebufferFramebuffer.clear(false);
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
      int framebuffer54 = GlStateManager.glGenFramebuffers();
      this.fbo = framebuffer54;
      GlStateManager._glBindFramebuffer(36160, this.fbo);
      this.lastFramebuffer = GlStateManager.glGenRenderbuffers();
      GlStateManager._glBindRenderbuffer(36161, this.lastFramebuffer);
      GL30.glRenderbufferStorageMultisample(36161, this.currentFramebuffer, 32856, width, height);
      GlStateManager._glBindRenderbuffer(36161, 0);
      this.firstFramebuffer = GlStateManager.glGenRenderbuffers();
      GlStateManager._glBindRenderbuffer(36161, this.firstFramebuffer);
      GL30.glRenderbufferStorageMultisample(36161, this.currentFramebuffer, 6402, width, height);
      GlStateManager._glBindRenderbuffer(36161, 0);
      GL30.glFramebufferRenderbuffer(36160, 36064, 36161, this.lastFramebuffer);
      GL30.glFramebufferRenderbuffer(36160, 36096, 36161, this.firstFramebuffer);
      int framebuffer55 = MinecraftClient.getInstance().getFramebuffer().getColorAttachment();
      this.colorAttachment = framebuffer55;
      int framebuffer56 = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
      this.depthAttachment = framebuffer56;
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

      if (this.lastFramebuffer > -1) {
         GlStateManager._glDeleteRenderbuffers(this.lastFramebuffer);
         this.lastFramebuffer = -1;
      }

      if (this.firstFramebuffer > -1) {
         GlStateManager._glDeleteRenderbuffers(this.firstFramebuffer);
         this.firstFramebuffer = -1;
      }

      this.colorAttachment = -1;
      this.depthAttachment = -1;
      this.textureWidth = -1;
      this.textureHeight = -1;
   }

   static FramebufferFramebuffer createFramebuffer8(int framebuffer57, Integer integer) {
      return new FramebufferFramebuffer(framebuffer57);
   }
}
