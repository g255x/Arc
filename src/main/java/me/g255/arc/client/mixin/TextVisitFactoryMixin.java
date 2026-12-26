package me.g255.arc.client.mixin;

import net.minecraft.text.CharacterVisitor;
import net.minecraft.text.Style;
import net.minecraft.text.TextVisitFactory;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.network.VisitFormattedEvent;
import me.g255.arc.client.event.network.VisitFormatted_1Event;
import me.g255.arc.client.event.network.VisitFormatted_1Event2;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(TextVisitFactory.class)
public abstract class TextVisitFactoryMixin {
   @Shadow
   private static boolean visitRegularCharacter(Style style, CharacterVisitor characterVisitor, int event694, char event695) {
      return false;
   }

   @ModifyArg(
      method = "visitFormatted(Ljava/lang/String;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/text/TextVisitFactory;visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z",
         ordinal = 0
      ),
      index = 0
   )
   private static String hookVisitFormatted(String str) {
      if (str == null) {
         return "";
      }

      if (Mc.client.player == null) {
         return str;
      }

      VisitFormattedEvent visitFormattedEvent = new VisitFormattedEvent(str);
      EventBusImpl.INSTANCE.computeEvent2(visitFormattedEvent);
      return visitFormattedEvent.isCancelled() ? visitFormattedEvent.getText() : str;
   }

   @Inject(method = "visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z", at = @At("HEAD"), cancellable = true)
   private static void hookVisitFormatted$1(String str, int event696, Style style, Style style2, CharacterVisitor characterVisitor, CallbackInfoReturnable callbackInfoReturnable) {
      callbackInfoReturnable.cancel();
      int event697 = str.length();
      Style style3 = style;

      for (int event698 = event696; event698 < event697; event698++) {
         char event699 = str.charAt(event698);
         if (event699 == 167) {
            if (event698 + 1 >= event697) {
               break;
            }

            char event700 = str.charAt(event698 + 1);
            if (event700 == 's') {
               VisitFormatted_1Event2 visitFormatted1Event2 = new VisitFormatted_1Event2();
               EventBusImpl.INSTANCE.computeEvent2(visitFormatted1Event2);
               style3 = style3.withColor(visitFormatted1Event2.getEvent15());
            } else if (event700 == 'g') {
               VisitFormatted_1Event visitFormatted1Event = new VisitFormatted_1Event();
               EventBusImpl.INSTANCE.computeEvent2(visitFormatted1Event);
               style3 = style3.withColor(visitFormatted1Event.getEvent15());
            } else {
               Formatting formatting = Formatting.byCode(event700);
               if (formatting != null) {
                  style3 = formatting == Formatting.RESET ? style2 : style3.withExclusiveFormatting(formatting);
               }
            }

            event698++;
         } else if (Character.isHighSurrogate(event699)) {
            if (event698 + 1 >= event697) {
               if (!characterVisitor.accept(event698, style3, 65533)) {
                  callbackInfoReturnable.setReturnValue(false);
                  return;
               }
               break;
            }

            char currentCharacter = str.charAt(event698 + 1);
            if (Character.isLowSurrogate(currentCharacter)) {
               if (!characterVisitor.accept(event698, style3, Character.toCodePoint(event699, currentCharacter))) {
                  callbackInfoReturnable.setReturnValue(false);
                  return;
               }

               event698++;
            } else if (!characterVisitor.accept(event698, style3, 65533)) {
               callbackInfoReturnable.setReturnValue(false);
               return;
            }
         } else if (!visitRegularCharacter(style3, characterVisitor, event698, event699)) {
            callbackInfoReturnable.setReturnValue(false);
            return;
         }
      }

      callbackInfoReturnable.setReturnValue(true);
   }
}
