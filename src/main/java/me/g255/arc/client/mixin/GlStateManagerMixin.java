package me.g255.arc.client.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.utils.config.GlStateManagerFileUtils;

@Mixin(GlStateManager.class)
public class GlStateManagerMixin {
   @Inject(method = "glShaderSource", at = @At("HEAD"), cancellable = true)
   private static void readSource(int config60, List list, CallbackInfo callbackInfo) {
      GlStateManagerFileUtils.onShader(config60, list, callbackInfo);
   }
}
