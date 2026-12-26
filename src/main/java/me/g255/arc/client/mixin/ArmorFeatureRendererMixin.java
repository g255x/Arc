package me.g255.arc.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.trim.ArmorTrim;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.RenderArmorGlintEvent;
import me.g255.arc.client.event.render.RenderArmorPartsEvent;
import me.g255.arc.client.event.render.RenderArmorTrimEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ArmorFeatureRenderer.class)
public class ArmorFeatureRendererMixin {
   @Inject(method = "renderArmorParts(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/model/BipedEntityModel;ILnet/minecraft/util/Identifier;)V", at = @At("HEAD"), cancellable = true)
   private void onRenderArmorParts(MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event404, BipedEntityModel bipedEntityModel, int event405, Identifier id, CallbackInfo callbackInfo) {
      RenderArmorPartsEvent renderArmorPartsEvent = new RenderArmorPartsEvent();
      EventBusImpl.INSTANCE.computeEvent2(renderArmorPartsEvent);
      if (renderArmorPartsEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderTrim(Lnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/item/trim/ArmorTrim;Lnet/minecraft/client/render/entity/model/BipedEntityModel;Z)V", at = @At("HEAD"), cancellable = true)
   private void onRenderArmorTrim(
      RegistryEntry registryEntry, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event406, ArmorTrim armorTrim, BipedEntityModel bipedEntityModel, boolean isEvent173, CallbackInfo callbackInfo
   ) {
      RenderArmorTrimEvent renderArmorTrimEvent = new RenderArmorTrimEvent();
      EventBusImpl.INSTANCE.computeEvent2(renderArmorTrimEvent);
      if (renderArmorTrimEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderGlint(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/model/BipedEntityModel;)V", at = @At("HEAD"), cancellable = true)
   private void onRenderArmorGlint(MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int event407, BipedEntityModel bipedEntityModel, CallbackInfo callbackInfo) {
      RenderArmorGlintEvent renderArmorGlintEvent = new RenderArmorGlintEvent();
      EventBusImpl.INSTANCE.computeEvent2(renderArmorGlintEvent);
      if (renderArmorGlintEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
