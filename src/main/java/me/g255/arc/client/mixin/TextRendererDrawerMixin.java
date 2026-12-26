package me.g255.arc.client.mixin;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.render.VertexConsumerProvider;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.module.client.Font;

@Mixin(targets = "net/minecraft/client/font/TextRenderer$Drawer")
public class TextRendererDrawerMixin {
   @Final
   @Mutable
   @Shadow
   private float brightnessMultiplier;
   @Final
   @Mutable
   @Shadow
   private float red;
   @Final
   @Mutable
   @Shadow
   private float green;
   @Final
   @Mutable
   @Shadow
   private float blue;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void onNew(
      TextRenderer textRenderer,
      VertexConsumerProvider vertexConsumerProvider,
      float matrix148,
      float matrix149,
      int matrix150,
      boolean firstIsMatrix,
      Matrix4f matrix4f,
      TextLayerType textLayerType,
      int matrix151,
      CallbackInfo callbackInfo
   ) {
      if (firstIsMatrix && Font.createSetting116() != null) {
         this.brightnessMultiplier = Font.createSetting116().getOffset3();
         this.red = (matrix150 >> 16 & 0xFF) / 255.0F * this.brightnessMultiplier;
         this.green = (matrix150 >> 8 & 0xFF) / 255.0F * this.brightnessMultiplier;
         this.blue = (matrix150 & 0xFF) / 255.0F * this.brightnessMultiplier;
      }
   }
}
