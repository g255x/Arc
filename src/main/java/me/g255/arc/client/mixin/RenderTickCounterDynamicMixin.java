package me.g255.arc.client.mixin;

import net.minecraft.client.render.RenderTickCounter.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.render.BeginRenderTickEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(Dynamic.class)
public class RenderTickCounterDynamicMixin {
   @Shadow
   private float lastFrameDuration;
   @Shadow
   private float tickDelta;
   @Shadow
   private long prevTimeMillis;
   @Final
   @Shadow
   private float tickTime;

   @Inject(method = "beginRenderTick(J)I", at = @At("HEAD"), cancellable = true)
   private void hookBeginRenderTick(long event688, CallbackInfoReturnable callbackInfoReturnable) {
      BeginRenderTickEvent beginRenderTickEvent = new BeginRenderTickEvent();
      EventBusImpl.INSTANCE.computeEvent2(beginRenderTickEvent);
      if (beginRenderTickEvent.isCancelled()) {
         this.lastFrameDuration = (float)(event688 - this.prevTimeMillis) / this.tickTime * beginRenderTickEvent.getEvent64();
         this.prevTimeMillis = event688;
         this.tickDelta = this.tickDelta + this.lastFrameDuration;
         int event689 = (int)this.tickDelta;
         this.tickDelta -= event689;
         callbackInfoReturnable.setReturnValue(event689);
      }
   }
}
