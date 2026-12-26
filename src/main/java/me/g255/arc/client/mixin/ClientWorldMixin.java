package me.g255.arc.client.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.entity.EntityLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.render.GetCloudsColorEvent;
import me.g255.arc.client.event.render.GetSkyColorEvent;
import me.g255.arc.client.event.world.AddEntityEvent;
import me.g255.arc.client.event.world.AddEntity_2Event;
import me.g255.arc.client.event.world.PlaySoundEvent;
import me.g255.arc.client.event.world.RemoveEntityEvent;
import me.g255.arc.client.event.world.SetBlockStateEvent;
import me.g255.arc.client.event.world.TickEntityEvent;
import me.g255.arc.client.event.world.UnloadBlockEntitiesEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
   @Shadow
   protected abstract EntityLookup getEntityLookup();

   @Inject(method = "tickEntities()V", at = @At("HEAD"))
   private void tickEntities$Head(CallbackInfo callbackInfo) {
      TickEntitiesPreEvent tickEntitiesPreEvent = new TickEntitiesPreEvent();
      EventBusImpl.INSTANCE.computeEvent2(tickEntitiesPreEvent);
   }

   @Inject(method = "tickEntity(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
   public void onTickEntity(Entity event476, CallbackInfo callbackInfo) {
      TickEntityEvent tickEntityEvent = new TickEntityEvent(event476);
      EventBusImpl.INSTANCE.computeEvent2(tickEntityEvent);
      if (tickEntityEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "addEntity(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"))
   private void hookAddEntity(Entity event477, CallbackInfo callbackInfo) {
      AddEntityEvent addEntityEvent = new AddEntityEvent(event477);
      EventBusImpl.INSTANCE.computeEvent2(addEntityEvent);
   }

   @Inject(method = "addEntity(Lnet/minecraft/entity/Entity;)V", at = @At("TAIL"))
   private void hookAddEntity$2(Entity event478, CallbackInfo callbackInfo) {
      AddEntity_2Event addEntity2Event = new AddEntity_2Event(event478);
      EventBusImpl.INSTANCE.computeEvent2(addEntity2Event);
   }

   @Inject(method = "removeEntity(ILnet/minecraft/entity/Entity$RemovalReason;)V", at = @At("HEAD"))
   private void hookRemoveEntity(int event479, RemovalReason removalReason, CallbackInfo callbackInfo) {
      Entity event480 = (Entity)this.getEntityLookup().get(event479);
      if (event480 != null) {
         RemoveEntityEvent removeEntityEvent = new RemoveEntityEvent(event480, removalReason);
         EventBusImpl.INSTANCE.computeEvent2(removeEntityEvent);
      }
   }

   @Inject(method = "getSkyColor(Lnet/minecraft/util/math/Vec3d;F)Lnet/minecraft/util/math/Vec3d;", at = @At("HEAD"), cancellable = true)
   private void hookGetSkyColor(Vec3d vec, float event481, CallbackInfoReturnable callbackInfoReturnable) {
      GetSkyColorEvent getSkyColorEvent = new GetSkyColorEvent();
      EventBusImpl.INSTANCE.computeEvent2(getSkyColorEvent);
      if (getSkyColorEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getSkyColorEvent.createColor30());
      }
   }

   @Inject(method = "getCloudsColor(F)Lnet/minecraft/util/math/Vec3d;", at = @At("HEAD"), cancellable = true)
   private void hookGetCloudsColor(float event482, CallbackInfoReturnable callbackInfoReturnable) {
      GetCloudsColorEvent getCloudsColorEvent = new GetCloudsColorEvent();
      EventBusImpl.INSTANCE.computeEvent2(getCloudsColorEvent);
      if (getCloudsColorEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getCloudsColorEvent.createColor30());
      }
   }

   @Inject(method = "playSound(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZJ)V", at = @At("HEAD"), cancellable = true)
   private void hookPlaySound(
      double event483, double event484, double event485, SoundEvent soundEvent, SoundCategory soundCategory, float event486, float event487, boolean isEvent186, long event488, CallbackInfo callbackInfo
   ) {
      PlaySoundEvent playSoundEvent = new PlaySoundEvent(new Vec3d(event483, event484, event485), soundEvent, soundCategory);
      EventBusImpl.INSTANCE.computeEvent2(playSoundEvent);
      if (playSoundEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
   private void hookSetBlockState(BlockPos pos, BlockState state, int event489, int event490, CallbackInfoReturnable callbackInfoReturnable) {
      SetBlockStateEvent setBlockStateEvent = new SetBlockStateEvent(event489, pos, state);
      EventBusImpl.INSTANCE.computeEvent2(setBlockStateEvent);
      if (setBlockStateEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Inject(method = "unloadBlockEntities(Lnet/minecraft/world/chunk/WorldChunk;)V", at = @At("HEAD"))
   private void hookUnloadBlockEntities(WorldChunk worldChunk, CallbackInfo callbackInfo) {
      UnloadBlockEntitiesEvent unloadBlockEntitiesEvent = new UnloadBlockEntitiesEvent(worldChunk);
      EventBusImpl.INSTANCE.computeEvent2(unloadBlockEntitiesEvent);
   }
}
