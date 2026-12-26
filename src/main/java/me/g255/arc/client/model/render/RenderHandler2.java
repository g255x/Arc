package me.g255.arc.client.model.render;

import net.minecraft.client.gl.Framebuffer;
import me.g255.arc.client.api.MixinAccessorMarker;

@MixinAccessorMarker
public interface RenderHandler2 {
   void createFramebuffer(String framebuffer35, Framebuffer framebuffer36);
}
