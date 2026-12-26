package me.g255.arc.client.satin;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.texture.AbstractTexture;

public final class ManagedSamplerUniformV1 extends ManagedSamplerUniformBase {
   public ManagedSamplerUniformV1(String str) {
      super(str);
   }

   @Override
   public void set(AbstractTexture abstractTexture) {
      this.set((Object)abstractTexture);
   }

   @Override
   public void set(Framebuffer framebuffer) {
      this.set((Object)framebuffer);
   }

   @Override
   public void set(int shader74) {
      this.set(Integer.valueOf(shader74));
   }

   @Override
   protected void set(Object shader75) {
      SamplerAccess[] samplerAccesss = this.targets;
      if (samplerAccesss.length > 0 && this.cachedValue != shader75) {
         int shader76 = samplerAccesss.length;

         for (int index250 = 0; index250 < shader76; index250++) {
            ((ShaderProgram)samplerAccesss[index250]).addSampler(this.name, shader75);
         }

         this.cachedValue = shader75;
      }
   }
}
