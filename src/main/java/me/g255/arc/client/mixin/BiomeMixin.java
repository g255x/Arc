package me.g255.arc.client.mixin;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.render.GetDefaultColorEvent;
import me.g255.arc.client.event.render.GetFogColorOverrideEvent;
import me.g255.arc.client.event.render.GetGrassColorAtEvent;
import me.g255.arc.client.event.render.GetWaterColorEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(Biome.class)
public class BiomeMixin {
   @Shadow
   @Final
   private BiomeEffects effects;

   @Inject(method = "getFogColor()I", at = @At("HEAD"), cancellable = true)
   private void hookGetFogColor(CallbackInfoReturnable callbackInfoReturnable) {
      GetFogColorOverrideEvent getFogColorOverrideEvent = new GetFogColorOverrideEvent(0.0F);
      EventBusImpl.INSTANCE.computeEvent2(getFogColorOverrideEvent);
      if (getFogColorOverrideEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getFogColorOverrideEvent.createColor31());
      }
   }

   @Inject(method = "getWaterColor()I", at = @At("HEAD"), cancellable = true)
   private void hookGetWaterColor(CallbackInfoReturnable callbackInfoReturnable) {
      GetWaterColorEvent getWaterColorEvent = new GetWaterColorEvent();
      EventBusImpl.INSTANCE.computeEvent2(getWaterColorEvent);
      if (getWaterColorEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getWaterColorEvent.computeEvent27());
      }
   }

   @Inject(method = "getWaterFogColor()I", at = @At("HEAD"), cancellable = true)
   private void hookGetWaterFogColor(CallbackInfoReturnable callbackInfoReturnable) {
      GetWaterColorEvent getWaterColorEvent = new GetWaterColorEvent();
      EventBusImpl.INSTANCE.computeEvent2(getWaterColorEvent);
      if (getWaterColorEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getWaterColorEvent.computeEvent27());
      }
   }

   @Inject(method = "getGrassColorAt(DD)I", at = @At("HEAD"), cancellable = true)
   private void hookGetGrassColorAt(double event415, double event416, CallbackInfoReturnable callbackInfoReturnable) {
      GetGrassColorAtEvent getGrassColorAtEvent = new GetGrassColorAtEvent();
      EventBusImpl.INSTANCE.computeEvent2(getGrassColorAtEvent);
      if (getGrassColorAtEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         int event417 = this.effects.getGrassColorModifier().getModifiedGrassColor(event415, event416, getGrassColorAtEvent.computeEvent27());
         callbackInfoReturnable.setReturnValue(event417);
      }
   }

   @Inject(method = "getDefaultGrassColor()I", at = @At("HEAD"), cancellable = true)
   private void hookGetDefaultGrassColor(CallbackInfoReturnable callbackInfoReturnable) {
      GetGrassColorAtEvent getGrassColorAtEvent = new GetGrassColorAtEvent();
      EventBusImpl.INSTANCE.computeEvent2(getGrassColorAtEvent);
      if (getGrassColorAtEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getGrassColorAtEvent.computeEvent27());
      }
   }

   @Inject(method = "getFoliageColor()I", at = @At("HEAD"), cancellable = true)
   private void hookGetFoliageColor(CallbackInfoReturnable callbackInfoReturnable) {
      GetDefaultColorEvent getDefaultColorEvent = new GetDefaultColorEvent();
      EventBusImpl.INSTANCE.computeEvent2(getDefaultColorEvent);
      if (getDefaultColorEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getDefaultColorEvent.computeEvent27());
      }
   }
}
