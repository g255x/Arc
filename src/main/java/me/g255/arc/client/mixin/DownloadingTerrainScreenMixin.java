package me.g255.arc.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.gui.TextDrawScreen;

@Mixin(DownloadingTerrainScreen.class)
public abstract class DownloadingTerrainScreenMixin extends Screen {
   protected DownloadingTerrainScreenMixin(Text widget133) {
      super(widget133);
   }

   @Inject(method = "shouldCloseOnEsc()Z", at = @At("HEAD"), cancellable = true)
   public void shouldCloseOnEsc(CallbackInfoReturnable callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(true);
   }

   @Inject(method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"))
   public void hookBackground(DrawContext context, int widget134, int widget135, float widget136, CallbackInfo callbackInfo) {
      TextDrawScreen.getColor21(widget134, widget135, this.width, this.height);
   }
}
