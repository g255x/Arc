package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.player.SelectedSlotXEvent;
import me.g255.arc.client.event.render.RenderCrosshairEvent;
import me.g255.arc.client.event.render.RenderEvent;
import me.g255.arc.client.event.render.RenderHeldItemTooltipEvent;
import me.g255.arc.client.event.render.RenderHotbarEvent;
import me.g255.arc.client.event.render.RenderOverlayEvent;
import me.g255.arc.client.event.render.RenderOverlayEvent2;
import me.g255.arc.client.event.render.RenderPortalOverlayEvent;
import me.g255.arc.client.event.render.RenderScoreboardSidebarEvent;
import me.g255.arc.client.event.render.RenderSpyglassOverlayEvent;
import me.g255.arc.client.event.render.RenderStatusEffectOverlayEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(InGameHud.class)
public class InGameHudMixin {
   @Shadow
   @Final
   private static Identifier PUMPKIN_BLUR;
   @Shadow
   @Final
   private static Identifier POWDER_SNOW_OUTLINE;

   @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("TAIL"))
   private void hookRender(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      RenderEvent renderEvent = new RenderEvent(context, renderTickCounter.getTickDelta(true));
      EventBusImpl.INSTANCE.computeEvent2(renderEvent);
   }

   @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V", at = @At("HEAD"), cancellable = true)
   private void onRenderScoreboardSidebar(DrawContext context, ScoreboardObjective scoreboardObjective, CallbackInfo callbackInfo) {
      RenderScoreboardSidebarEvent renderScoreboardSidebarEvent = new RenderScoreboardSidebarEvent();
      EventBusImpl.INSTANCE.computeEvent2(renderScoreboardSidebarEvent);
      if (renderScoreboardSidebarEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
   private void onRenderScoreboardSidebar(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      RenderScoreboardSidebarEvent renderScoreboardSidebarEvent = new RenderScoreboardSidebarEvent();
      EventBusImpl.INSTANCE.computeEvent2(renderScoreboardSidebarEvent);
      if (renderScoreboardSidebarEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderStatusEffectOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
   private void hookRenderStatusEffectOverlay(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      RenderStatusEffectOverlayEvent renderStatusEffectOverlayEvent = new RenderStatusEffectOverlayEvent(context);
      EventBusImpl.INSTANCE.computeEvent2(renderStatusEffectOverlayEvent);
      if (renderStatusEffectOverlayEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderPortalOverlay(Lnet/minecraft/client/gui/DrawContext;F)V", at = @At("HEAD"), cancellable = true)
   private void hookRenderPortalOverlay(DrawContext context, float event596, CallbackInfo callbackInfo) {
      RenderPortalOverlayEvent renderPortalOverlayEvent = new RenderPortalOverlayEvent(context);
      EventBusImpl.INSTANCE.computeEvent2(renderPortalOverlayEvent);
      if (renderPortalOverlayEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderSpyglassOverlay(Lnet/minecraft/client/gui/DrawContext;F)V", at = @At("HEAD"), cancellable = true)
   private void hookRenderSpyglassOverlay(DrawContext context, float event597, CallbackInfo callbackInfo) {
      RenderSpyglassOverlayEvent renderSpyglassOverlayEvent = new RenderSpyglassOverlayEvent(context);
      EventBusImpl.INSTANCE.computeEvent2(renderSpyglassOverlayEvent);
      if (renderSpyglassOverlayEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "renderOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;F)V", at = @At("HEAD"), cancellable = true)
   private void hookRenderOverlay(DrawContext context, Identifier id, float event598, CallbackInfo callbackInfo) {
      if (id.getPath().equals(PUMPKIN_BLUR.getPath())) {
         RenderOverlayEvent2 renderOverlayEvent2 = new RenderOverlayEvent2(context);
         EventBusImpl.INSTANCE.computeEvent2(renderOverlayEvent2);
         if (renderOverlayEvent2.isCancelled()) {
            callbackInfo.cancel();
         }
      } else if (id.getPath().equals(POWDER_SNOW_OUTLINE.getPath())) {
         RenderOverlayEvent renderOverlayEvent = new RenderOverlayEvent(context);
         EventBusImpl.INSTANCE.computeEvent2(renderOverlayEvent);
         if (renderOverlayEvent.isCancelled()) {
            callbackInfo.cancel();
         }
      }
   }

   @WrapOperation(
      method = "renderHeldItemTooltip(Lnet/minecraft/client/gui/DrawContext;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithBackground(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIII)I")
   )
   private int hookRenderHeldItemTooltip(DrawContext context, TextRenderer textRenderer2, Text event599, int event600, int event601, int event602, int event603, Operation operation) {
      RenderHeldItemTooltipEvent renderHeldItemTooltipEvent = new RenderHeldItemTooltipEvent(context, event599);
      EventBusImpl.INSTANCE.computeEvent2(renderHeldItemTooltipEvent);
      if (renderHeldItemTooltipEvent.isCancelled()) {
         return renderHeldItemTooltipEvent.isEvent25() ? context.drawText(Mc.client.textRenderer, renderHeldItemTooltipEvent.getText(), renderHeldItemTooltipEvent.getValue76(), renderHeldItemTooltipEvent.computeValue10(), event603, true) : 0;
      } else {
         return (Integer)operation.call(new Object[]{context, textRenderer2, event599, event600, event601, event602, event603});
      }
   }

   @Inject(method = "renderMainHud(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("TAIL"))
   private void hookRenderHotbar(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      RenderHotbarEvent renderHotbarEvent = new RenderHotbarEvent(context);
      EventBusImpl.INSTANCE.computeEvent2(renderHotbarEvent);
   }

   @Inject(method = "renderCrosshair(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
   private void hookRenderCrosshair(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      RenderCrosshairEvent renderCrosshairEvent = new RenderCrosshairEvent(context);
      EventBusImpl.INSTANCE.computeEvent2(renderCrosshairEvent);
      if (renderCrosshairEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @WrapOperation(
      method = "renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V", ordinal = 1)
   )
   private void selectedSlotX(DrawContext context, Identifier id, int event604, int event605, int event606, int event607, Operation operation) {
      SelectedSlotXEvent selectedSlotXEvent = new SelectedSlotXEvent(context, id, event604, event605, event606, event607);
      EventBusImpl.INSTANCE.computeEvent2(selectedSlotXEvent);
      if (!selectedSlotXEvent.isCancelled()) {
         operation.call(new Object[]{context, id, event604, event605, event606, event607});
      }
   }
}
