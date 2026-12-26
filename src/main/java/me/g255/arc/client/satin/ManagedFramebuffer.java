package me.g255.arc.client.satin;

import net.minecraft.client.gl.Framebuffer;

public interface ManagedFramebuffer {
   Framebuffer getFramebuffer();

   void beginWrite(boolean targetIsFramebuffer);

   void draw();

   void draw(int framebuffer63, int framebuffer64, boolean prevIsFramebuffer);

   void clear();

   void clear(boolean currentIsFramebuffer);
}
