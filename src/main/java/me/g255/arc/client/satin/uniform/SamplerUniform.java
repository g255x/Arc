package me.g255.arc.client.satin.uniform;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.AbstractTexture;

public interface SamplerUniform {
   void set(AbstractTexture shader172);

   void set(Framebuffer shader173);

   void set(int shader174);
}
