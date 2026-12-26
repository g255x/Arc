package me.g255.arc.client.module.misc;

import java.util.List;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.model.AnvilRenameAllWhitelistMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.ItemListSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class AnvilRename extends ClientModule {
   Setting selection = this.registerSetting(new EnumSetting("Selection", "The selection of items to rename", AnvilRenameAllWhitelistMode.ANVILRENAMEALLWHITELISTMODE, AnvilRenameAllWhitelistMode.values()));
   Setting whitelist;
   Setting blacklist;
   Setting text;
   Setting delay;
   Setting debug;
   private final TickStopwatch unidentifiedHelper22;
   public static boolean isModule38;

   public AnvilRename() {
      super("AnvilRename", "Automatically renames items in anvils.", ModuleCategory.MOVEMENT25);
      Item[] items2 = new Item[]{Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE};
      this.whitelist = this.registerSetting(new ItemListSetting("Whitelist", "The items to rename.", items2));
      items2 = new Item[]{Items.EXPERIENCE_BOTTLE};
      this.blacklist = this.registerSetting(new ItemListSetting("Blacklist", "The items to not rename.", items2));
      this.text = this.registerSetting(createStringSetting("Text", "The text to rename the items to."));
      this.delay = this.registerSetting(new NumberSetting("Delay", "The delay between renaming items.", 0, 10, 100));
      this.debug = this.registerSetting(new BooleanSetting("Debug", "Prints debug information to chat.", false));
      this.unidentifiedHelper22 = new TickStopwatch();
   }

   @EventListener
   public void createSetting65(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (client.player != null && client.world != null && client.interactionManager != null) {
         Screen screen2 = client.currentScreen;
         if (screen2 instanceof AnvilScreen) {
            AnvilScreen anvilScreen = (AnvilScreen)screen2;
            if (!this.unidentifiedHelper22.hasElapsed((Number)this.delay.getValue())) {
               return;
            }

            this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
            if (client.player.experienceLevel <= 0 && !client.player.isCreative()) {
               if ((Boolean)this.debug.getValue()) {
                  this.createModule21("Not enough experience levels.");
               }

               return;
            }

            AnvilScreenHandler anvilScreenHandler = (AnvilScreenHandler)((AnvilScreen)screen2).getScreenHandler();
            if (!anvilScreenHandler.getSlot(1).getStack().isEmpty()) {
               this.computeWidget10(anvilScreenHandler, 1);
               return;
            }

            if (!anvilScreenHandler.getSlot(0).getStack().isEmpty()) {
               this.computeWidget10(anvilScreenHandler, 0);
               return;
            }

            if (!anvilScreenHandler.getSlot(2).getStack().isEmpty()) {
               this.computeWidget10(anvilScreenHandler, 2);
               return;
            }

            for (int widget231 = 3; widget231 < 39; widget231++) {
               AnvilScreenHandler widget232 = anvilScreenHandler;
               int widget233 = widget231;
               ItemStack stack = widget232.getSlot(widget233).getStack();
               String str;
               if (!((String)this.text.getValue()).trim().isEmpty()) {
                  str = (String)this.text.getValue();
               } else {
                  str = "";
               }

               if (!stack.isEmpty() && !this.isWidget7(stack, str)) {
                  if (this.selection.getValue() == AnvilRenameAllWhitelistMode.BLACKLIST) {
                     List list = (List)this.blacklist.getValue();
                     Item itemStack10 = stack.getItem();
                     if (list.contains(itemStack10)) {
                        continue;
                     }
                  }

                  if (this.selection.getValue() == AnvilRenameAllWhitelistMode.WHITELIST) {
                     List widget234 = (List)this.whitelist.getValue();
                     Item widget235 = stack.getItem();
                     if (!widget234.contains(widget235)) {
                        continue;
                     }
                  }

                  ClientPlayerEntity widget236 = client.player;
                  SlotActionType slotActionType = SlotActionType.PICKUP;
                  int widget237 = widget231;
                  int widget238 = anvilScreenHandler.syncId;
                  client.interactionManager.clickSlot(widget238, widget237, 0, slotActionType, (PlayerEntity)widget236);
                  ClientPlayerInteractionManager interaction = client.interactionManager;
                  int widget239 = anvilScreenHandler.syncId;
                  ClientPlayerEntity widget240 = client.player;
                  SlotActionType slotActionType2 = SlotActionType.PICKUP;
                  int widget241 = anvilScreenHandler.getSlot(0).id;
                  int widget242 = widget239;
                  interaction.clickSlot(widget242, widget241, 0, slotActionType2, (PlayerEntity)widget240);
                  anvilScreen.nameField.setText(str);
                  if ((Boolean)this.debug.getValue()) {
                     this.createModule21("Successfully renamed item in slot: " + widget231 + ".");
                  }

                  ClientPlayerInteractionManager interaction2 = client.interactionManager;
                  widget239 = anvilScreenHandler.syncId;
                  ClientPlayerEntity widget243 = client.player;
                  SlotActionType slotActionType3 = SlotActionType.PICKUP;
                  int widget244 = anvilScreenHandler.getSlot(2).id;
                  int widget245 = widget239;
                  interaction2.clickSlot(widget245, widget244, 0, slotActionType3, (PlayerEntity)widget243);
                  ClientPlayerEntity widget246 = client.player;
                  SlotActionType slotActionType4 = SlotActionType.PICKUP;
                  int widget247 = widget231;
                  int widget248 = anvilScreenHandler.syncId;
                  client.interactionManager.clickSlot(widget248, widget247, 0, slotActionType4, (PlayerEntity)widget246);
                  break;
               }
            }

            return;
         }
      }
   }

   private void computeWidget10(AnvilScreenHandler anvilScreenHandler, int widget249) {
      if (client.interactionManager != null) {
         for (int widget250 = 3; widget250 < 39; widget250++) {
            int widget251 = widget250;
            if (anvilScreenHandler.getSlot(widget251).getStack().isEmpty()) {
               ClientPlayerInteractionManager widget252 = client.interactionManager;
               int widget253 = anvilScreenHandler.syncId;
               ClientPlayerEntity widget254 = client.player;
               SlotActionType slotActionType = SlotActionType.PICKUP;
               int widget255 = anvilScreenHandler.getSlot(widget249).id;
               int widget256 = widget253;
               widget252.clickSlot(widget256, widget255, 0, slotActionType, (PlayerEntity)widget254);
               ClientPlayerEntity widget257 = client.player;
               SlotActionType slotActionType2 = SlotActionType.PICKUP;
               int widget258 = widget250;
               int widget259 = anvilScreenHandler.syncId;
               client.interactionManager.clickSlot(widget259, widget258, 0, slotActionType2, (PlayerEntity)widget257);
               return;
            }
         }

         ClientPlayerInteractionManager interaction = client.interactionManager;
         int widget260 = anvilScreenHandler.syncId;
         ClientPlayerEntity widget261 = client.player;
         SlotActionType slotActionType3 = SlotActionType.THROW;
         int widget262 = anvilScreenHandler.getSlot(widget249).id;
         int widget263 = widget260;
         interaction.clickSlot(widget263, widget262, 0, slotActionType3, (PlayerEntity)widget261);
      }
   }

   private boolean isWidget7(ItemStack stack, String str) {
      if (str.trim().isEmpty()) {
         ComponentType componentType = DataComponentTypes.CUSTOM_NAME;
         boolean newIsWidget;
         if (stack.get(componentType) == null) {
            newIsWidget = true;
         } else {
            newIsWidget = false;
         }

         return newIsWidget;
      } else {
         return stack.getName().getString().equals(str);
      }
   }

   private static StringSetting createStringSetting(String str, String setting475) {
      return new StringSetting(str, setting475, "arc.me");
   }
}
