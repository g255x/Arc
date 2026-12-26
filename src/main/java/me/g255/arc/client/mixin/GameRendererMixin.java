package me.g255.arc.client.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererMixin {
   @Invoker("renderHand")
   void hookRenderHand(Camera matrix152, float matrix153, Matrix4f matrix154);
}
