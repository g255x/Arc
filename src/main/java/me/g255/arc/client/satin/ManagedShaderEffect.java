package me.g255.arc.client.satin;

import net.minecraft.client.gl.PostEffectProcessor;
import me.g255.arc.client.satin.uniform.SamplerUniform;
import me.g255.arc.client.satin.uniform.SamplerUniformV2;
import me.g255.arc.client.satin.uniform.UniformFinder;

public interface ManagedShaderEffect extends UniformFinder {
   PostEffectProcessor getShaderEffect();

   void release();

   void render(float shader79);

   ManagedFramebuffer getTarget(String shader80);

   void setUniformValue(String shader81, int shader82);

   void setUniformValue(String shader83, float shader84);

   void setUniformValue(String shader85, float shader86, float shader87);

   void setUniformValue(String shader88, float shader89, float shader90, float shader91);

   void setUniformValue(String shader92, float shader93, float shader94, float shader95, float shader96);

   SamplerUniformV2 findSampler(String shader97);

   default SamplerUniform findSampler_2(String str) {
      return this.findSampler(str);
   }
}
