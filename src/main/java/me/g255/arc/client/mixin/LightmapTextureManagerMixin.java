package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.UpdateEvent2;
import me.g255.arc.client.event.UpdateEvent3;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
   @Final
   @Shadow
   private NativeImageBackedTexture texture;
   @Final
   @Shadow
   private NativeImage image;
   @Shadow
   private boolean dirty;
   @Final
   @Shadow
   private MinecraftClient client;

   @WrapOperation(method = "update(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/NativeImage;setColor(III)V"))
   private void hookUpdate(NativeImage nativeImage, int event625, int event626, int event627, Operation operation) {
      UpdateEvent3 updateEvent3 = new UpdateEvent3(event627);
      EventBusImpl.INSTANCE.computeEvent2(updateEvent3);
      if (updateEvent3.isCancelled()) {
         nativeImage.setColor(event625, event626, updateEvent3.getEvent37());
      } else {
         operation.call(new Object[]{nativeImage, event625, event626, event627});
      }
   }

   @Inject(method = "update(F)V", at = @At("HEAD"), cancellable = true)
   private void hookUpdate(float event628, CallbackInfo callbackInfo) {
      UpdateEvent2 updateEvent2 = new UpdateEvent2();
      EventBusImpl.INSTANCE.computeEvent2(updateEvent2);
      Color color = updateEvent2.getColor();
      if (updateEvent2.isCancelled()) {
         if (this.dirty) {
            this.dirty = false;
            this.client.getProfiler().push("lightTex");
            ClientWorld world2 = this.client.world;
            if (world2 != null) {
               for (int index68 = 0; index68 < 16; index68++) {
                  for (int index69 = 0; index69 < 16; index69++) {
                     if (index69 < 15) {
                        this.image.setColor(index69, index68, color.getRGB());
                     } else {
                        this.image.setColor(index69, index68, -1);
                     }
                  }
               }

               this.texture.upload();
               this.client.getProfiler().pop();
            }
         }

         callbackInfo.cancel();
      }
   }
}
