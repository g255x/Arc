package me.g255.arc.client.mixin;

import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LightmapTextureManager.class)
public interface LightmapTextureManagerMixin2 {
   @Accessor("dirty")
   void setUpdateLightmap(boolean newIsTexture);
}
