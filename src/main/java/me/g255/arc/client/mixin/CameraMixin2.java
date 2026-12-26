package me.g255.arc.client.mixin;

import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.ClipToSpaceEvent;
import me.g255.arc.client.event.player.UpdateRotationEvent;
import me.g255.arc.client.event.render.RenderUnderwaterOverlayEvent;
import me.g255.arc.client.event.world.UpdatePositionEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(Camera.class)
public abstract class CameraMixin2 {
   @Shadow
   private float lastTickDelta;

   @Shadow
   protected abstract void setPos(double event419, double event420, double event421);

   @Shadow
   protected abstract void setRotation(float event422, float event423);

   @Inject(method = "getSubmersionType()Lnet/minecraft/block/enums/CameraSubmersionType;", at = @At("HEAD"), cancellable = true)
   private void hookGetSubmersionType(CallbackInfoReturnable callbackInfoReturnable) {
      RenderUnderwaterOverlayEvent renderUnderwaterOverlayEvent = new RenderUnderwaterOverlayEvent(null);
      EventBusImpl.INSTANCE.computeEvent2(renderUnderwaterOverlayEvent);
      if (renderUnderwaterOverlayEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(CameraSubmersionType.NONE);
         callbackInfoReturnable.cancel();
      }
   }

   @Inject(method = "clipToSpace(F)F", at = @At("HEAD"), cancellable = true)
   private void hookClipToSpace(float event424, CallbackInfoReturnable callbackInfoReturnable) {
      ClipToSpaceEvent clipToSpaceEvent = new ClipToSpaceEvent(event424);
      EventBusImpl.INSTANCE.computeEvent2(clipToSpaceEvent);
      if (clipToSpaceEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(clipToSpaceEvent.getEvent24());
         callbackInfoReturnable.cancel();
      }
   }

   @Redirect(method = "update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"))
   private void hookUpdatePosition(Camera camera, double event425, double event426, double event427) {
      UpdatePositionEvent updatePositionEvent = new UpdatePositionEvent(event425, event426, event427, this.lastTickDelta);
      EventBusImpl.INSTANCE.computeEvent2(updatePositionEvent);
      this.setPos(updatePositionEvent.getEvent8(), updatePositionEvent.getAmount3(), updatePositionEvent.getAmount2());
   }

   @Redirect(method = "update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
   private void hookUpdateRotation(Camera camera, float event428, float event429) {
      UpdateRotationEvent updateRotationEvent = new UpdateRotationEvent(event428, event429, this.lastTickDelta);
      EventBusImpl.INSTANCE.computeEvent2(updateRotationEvent);
      this.setRotation(updateRotationEvent.getEvent9(), updateRotationEvent.getAmount4());
   }
}
