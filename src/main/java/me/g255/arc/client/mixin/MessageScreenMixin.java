package me.g255.arc.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.gui.TextDrawScreen;

@Mixin(MessageScreen.class)
public abstract class MessageScreenMixin extends Screen {
   protected MessageScreenMixin(Text widget148) {
      super(widget148);
   }

   @Inject(method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"))
   public void hookBackground(DrawContext context, int widget149, int widget150, float widget151, CallbackInfo callbackInfo) {
      TextDrawScreen.getColor21(widget149, widget150, this.width, this.height);
   }
}
