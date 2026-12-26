package me.g255.arc.client.utils.render;

import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.gl.Framebuffer;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.satin.ManagedShaderEffect;

public class FramebufferWindowUtils {
   public static void createShader25(Runnable runnable, float shader223, float shader224) {
      Framebuffer framebuffer = Mc.client.getFramebuffer();
      ManagedShaderEffect managedShaderEffect = Managers.framebufferBuilderHelper.getManagedShaderEffect3();
      ManagedShaderEffect shader225 = managedShaderEffect;
      Framebuffer shader226 = framebuffer;
      ManagedShaderEffect shader227 = managedShaderEffect;
      final float shader228 = shader224;
      final float shader229 = shader223;
      final ManagedShaderEffect managedShaderEffect2 = shader227;
      final Framebuffer framebuffer2 = shader226;
      Managers.framebufferBuilderHelper.createShader14(shader225, new Runnable() {
         @Override
         public void run() {
            FramebufferWindowUtils.setShader4(framebuffer2, managedShaderEffect2, shader229, shader228);
         }
      }, runnable);
   }

   static void setShader4(Framebuffer framebuffer, ManagedShaderEffect managedShaderEffect, float shader230, float shader231) {
      GlStateManager._activeTexture(33985);
      GlStateManager._bindTexture(framebuffer.getColorAttachment());
      managedShaderEffect.setUniformValue("radius", shader230);
      managedShaderEffect.setUniformValue("texelSize", 1.0F / Mc.client.getWindow().getScaledWidth(), 1.0F / Mc.client.getWindow().getScaledHeight());
      managedShaderEffect.setUniformValue("imageTexture", 1);
      managedShaderEffect.render(shader231);
   }
}
