package me.g255.arc.client.module.player;

import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import me.g255.arc.client.event.InputEvents_isPreesedEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.movement.KeyBindingResetAccess;
import me.g255.arc.client.model.player.ClientActionRequest;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoEat extends ClientModule {
   Setting hunger = this.registerSetting(new NumberSetting("Hunger", "The minimum hunger level before eating", 1.0F, 19.0F, 20.0F));
   boolean isModule63;

   public AutoEat() {
      super("AutoEat", "Automatically eats when losing hunger", ModuleCategory.PLAYER);
   }

   @Override
   public void enable() {
      if (client.options != null) {
         ((KeyBindingResetAccess)client.options.useKey).setKey();
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (client.player.getHungerManager().getFoodLevel() <= (Float)this.hunger.getValue()) {
         int event1332 = this.computeEvent41();
         if (event1332 != -1) {
            if (event1332 == 45) {
               Hand hand = Hand.OFF_HAND;
               client.player.setCurrentHand(hand);
            } else {
               Managers.inventoryTracker.computeSlot10(event1332);
            }

            if (!client.player.isUsingItem()) {
               ((ClientActionRequest)client).setTarget3();
            }

            this.isModule63 = true;
            return;
         }
      }

      if (this.isModule63) {
         ((KeyBindingResetAccess)client.options.useKey).setKey();
         this.isModule63 = false;
      }
   }

   @EventListener
   public void onInputEvents_isPreesed(InputEvents_isPreesedEvent inputEventsisPreesedEvent) {
      if (this.isModule63) {
         inputEventsisPreesedEvent.cancel();
      }
   }

   public int computeEvent41() {
      int event1333 = -1;
      int event1334 = -1;
      int event1335 = 0;

      do {
         PlayerInventory event1336 = client.player.getInventory();
         int slot407 = event1335;
         ItemStack stack = event1336.getStack(slot407);
         ComponentMap componentMap = stack.getItem().getComponents();
         ComponentType componentType = DataComponentTypes.FOOD;
         if (componentMap.contains(componentType) && stack.getItem() != Items.PUFFERFISH && stack.getItem() != Items.CHORUS_FRUIT) {
            ComponentMap componentMap2 = stack.getItem().getComponents();
            ComponentType componentType2 = DataComponentTypes.FOOD;
            int slot408 = ((FoodComponent)componentMap2.get(componentType2)).nutrition();
            if (slot408 > event1333) {
               event1334 = event1335;
               event1333 = slot408;
            }
         }
      } while (++event1335 < 9);

      ItemStack player23 = client.player.getOffHandStack();
      ComponentMap componentMap3 = player23.getItem().getComponents();
      ComponentType componentType3 = DataComponentTypes.FOOD;
      if (componentMap3.contains(componentType3)) {
         if (player23.getItem() == Items.PUFFERFISH || player23.getItem() == Items.CHORUS_FRUIT) {
            return event1334;
         }

         componentMap3 = player23.getItem().getComponents();
         ComponentType componentType4 = DataComponentTypes.FOOD;
         if (((FoodComponent)componentMap3.get(componentType4)).nutrition() > event1333) {
            event1334 = 45;
         }
      }

      return event1334;
   }
}
