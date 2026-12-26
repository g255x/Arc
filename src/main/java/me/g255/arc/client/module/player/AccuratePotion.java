package me.g255.arc.client.module.player;

import java.util.Iterator;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.movement.TravelHeadEvent;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AccuratePotion extends Module5 {
   public static AccuratePotion INSTANCE;
   Setting swapAlternative = this.registerSetting(new BooleanSetting("SwapAlternative", "Uses inventory swap for swapping to potions", true));
   Setting always = this.registerSetting(new BooleanSetting("Always", "Always inventory swap", false, this.swapAlternative::getValue));
   Setting swing = this.registerSetting(new EnumSetting("Swing", "Swing side for throw", SwingMode.Normal, SwingMode.values()));
   Setting multiTask = this.registerSetting(new BooleanSetting("MultiTask", "Allows throwing while using items", true));
   private static int setting91;
   private static boolean isSetting79;
   private static StopwatchImpl stopwatchImpl = new StopwatchImpl();

   public AccuratePotion() {
      super("AccuratePotion", "Freeze and throw RESISTANCE potion.", ModuleCategory.PLAYER, 900);
      INSTANCE = this;
   }

   @Override
   protected void onDisable() {
      setting91 = 2;
      isSetting79 = false;
   }

   public int computeSlot(RegistryEntry registryEntry) {
      int slot383 = 0;
      if ((Boolean)this.swapAlternative.getValue()) {
      }

      int slot384;
      do {
         PlayerInventory slot385 = client.player.getInventory();
         int slot386 = slot383;
         ItemStack stack = slot385.getStack(slot386);
         if (stack.getItem() == Items.SPLASH_POTION) {
            ItemStack slot387 = stack;
            PotionContentsComponent potionContentsComponent = PotionContentsComponent.DEFAULT;
            ComponentType componentType = DataComponentTypes.POTION_CONTENTS;
            Iterator slot388 = ((PotionContentsComponent)slot387.getOrDefault(componentType, potionContentsComponent)).getEffects().iterator();

            while (slot388.hasNext()) {
               if (((StatusEffectInstance)slot388.next()).getEffectType() == registryEntry) {
                  if (slot383 < 9) {
                     slot384 = slot383 + 36;
                  } else {
                     slot384 = slot383;
                  }

                  return slot384;
               }
            }
         }

         slot383++;
         if ((Boolean)this.swapAlternative.getValue()) {
            slot384 = 45;
         } else {
            slot384 = 9;
         }
      } while (slot383 < slot384);

      return -1;
   }

   @EventListener
   public void onTravelHead(TravelHeadEvent travelHeadEvent) {
      travelHeadEvent.cancel();
   }

   @EventListener
   public void getEvent11(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (this.computeSlot(StatusEffects.RESISTANCE) == -1) {
         this.disable();
      } else {
         setting91 = 1;
      }
   }

   private static Packet createEvent14(float event1327, int event1328) {
      return createPacket51(Hand.MAIN_HAND, event1328, event1327);
   }

   private static PlayerInteractItemC2SPacket createPacket51(Hand hand, int packet303, float packet304) {
      return new PlayerInteractItemC2SPacket(hand, packet303, packet304, -90.0F);
   }
}
