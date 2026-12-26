package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.player.CollectPlayerEntriesEvent;
import me.g255.arc.client.event.player.GetPlayerNameEvent;
import me.g255.arc.client.event.render.RenderEvent11;
import me.g255.arc.client.event.render.RenderEvent2;
import me.g255.arc.client.event.render.RenderEvent8;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
   @Shadow
   @Final
   private static Comparator ENTRY_ORDERING;
   @Shadow
   @Final
   private MinecraftClient client;

   @Shadow
   protected abstract List collectPlayerEntries();

   @Shadow
   protected abstract Text applyGameModeFormatting(PlayerListEntry event677, MutableText event678);

   @Inject(method = "getPlayerName(Lnet/minecraft/client/network/PlayerListEntry;)Lnet/minecraft/text/Text;", at = @At("HEAD"), cancellable = true)
   private void hookGetPlayerName(PlayerListEntry playerListEntry, CallbackInfoReturnable callbackInfoReturnable) {
      Text event679;
      if (playerListEntry.getDisplayName() != null) {
         event679 = this.applyGameModeFormatting(playerListEntry, playerListEntry.getDisplayName().copy());
      } else {
         event679 = this.applyGameModeFormatting(playerListEntry, Team.decorateName(playerListEntry.getScoreboardTeam(), Text.literal(playerListEntry.getProfile().getName())));
      }

      GetPlayerNameEvent getPlayerNameEvent = new GetPlayerNameEvent(event679, playerListEntry.getProfile().getId());
      EventBusImpl.INSTANCE.computeEvent2(getPlayerNameEvent);
      if (getPlayerNameEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getPlayerNameEvent.getText());
      }
   }

   @WrapOperation(method = "render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/font/TextRenderer;getWidth(Lnet/minecraft/text/StringVisitable;)I"))
   private int hookRender(TextRenderer textRenderer, StringVisitable stringVisitable, Operation operation) {
      RenderEvent8 renderEvent8 = new RenderEvent8(stringVisitable.getString());
      EventBusImpl.INSTANCE.computeEvent2(renderEvent8);
      return renderEvent8.isCancelled() ? textRenderer.getWidth(stringVisitable) + 12 : (Integer)operation.call(new Object[]{textRenderer, stringVisitable});
   }

   @WrapOperation(
      method = "render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)I")
   )
   private int hookRender(DrawContext context, TextRenderer textRenderer, Text event680, int event681, int event682, int event683, Operation operation) {
      RenderEvent11 renderEvent11 = new RenderEvent11(event680, context, textRenderer, event681, event682, event683);
      EventBusImpl.INSTANCE.computeEvent2(renderEvent11);
      if (renderEvent11.isCancelled()) {
         int event684 = event681 + 12;
         context.drawTextWithShadow(textRenderer, event680, event684, event682, event683);
         return event684;
      } else {
         return (Integer)operation.call(new Object[]{context, textRenderer, event680, event681, event682, event683});
      }
   }

   @Inject(method = "collectPlayerEntries()Ljava/util/List;", at = @At("HEAD"), cancellable = true)
   private void hookCollectPlayerEntries(CallbackInfoReturnable callbackInfoReturnable) {
      CollectPlayerEntriesEvent collectPlayerEntriesEvent = new CollectPlayerEntriesEvent();
      EventBusImpl.INSTANCE.computeEvent2(collectPlayerEntriesEvent);
      if (collectPlayerEntriesEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(this.client.player.networkHandler.getListedPlayerListEntries().stream().sorted(ENTRY_ORDERING).limit(collectPlayerEntriesEvent.getEvent3()).toList());
      }
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I", shift = Shift.BEFORE))
   private void hookRender(CallbackInfo callbackInfo, @Local(ordinal = 5) LocalIntRef localIntRef, @Local(ordinal = 6) LocalIntRef localIntRef2) {
      int event685 = 1;
      int event686;
      int event687 = event686 = this.collectPlayerEntries().size();
      RenderEvent2 renderEvent2 = new RenderEvent2();
      EventBusImpl.INSTANCE.computeEvent2(renderEvent2);
      if (renderEvent2.isCancelled()) {
         while (event686 > renderEvent2.getEvent56()) {
            event685++;
            event686 = (event687 + event685 - 1) / event685;
         }

         localIntRef.set(event686);
         localIntRef2.set(event685);
      }
   }
}
