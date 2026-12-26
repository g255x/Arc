package me.g255.arc.client.mixin;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PostEffectPass.class)
public interface PostEffectPassMixin {
   @Mutable
   @Accessor("input")
   void hookSetInput(Framebuffer framebuffer33);

   @Mutable
   @Accessor("output")
   void hookSetOutput(Framebuffer framebuffer34);
}
