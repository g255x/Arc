package me.g255.arc.client.module.player;

import java.util.Iterator;
import java.util.PriorityQueue;
import java.util.Queue;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.InventoryTracker;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.DefaultDegreesMode;
import me.g255.arc.client.model.world.RegistryKeyOption;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.player.AutoArmorStackArmorItemHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoArmor extends ClientModule {
   private final Queue queue = new PriorityQueue();
   private final Queue queue2 = new PriorityQueue();
   private final Queue queue3 = new PriorityQueue();
   private final Queue queue4 = new PriorityQueue();
   public Setting priority = this.registerSetting(new EnumSetting("Priority", "Armor enchantment priority", RegistryKeyOption.BLAST_PROTECTION, RegistryKeyOption.values()));
   Setting minDurability = this.registerSetting(new NumberSetting("MinDurability", "Durability percent to replace armor", 0.0F, 0.0F, 20.0F, DefaultDegreesMode.PERCENT));
   Setting elytraPriority = this.registerSetting(new BooleanSetting("ElytraPriority", "Prioritizes existing elytras in the chestplate armor slot", true));
   public Setting leggingsBlastPriority = this.registerSetting(new BooleanSetting("Leggings-BlastPriority", "Prioritizes Blast Protection leggings", true));
   Setting noBinding = this.registerSetting(new BooleanSetting("NoBinding", "Avoids armor with the Curse of Binding enchantment", true));
   Setting allowInventory = this.registerSetting(new BooleanSetting("AllowInventory", "Allows armor to be swapped while in the inventory menu", false));

   public AutoArmor() {
      super("AutoArmor", "Automatically replaces armor pieces", ModuleCategory.PLAYER);
   }

   @EventListener
   public void createSetting131(TickEntitiesPreEvent tickEntitiesPreEvent) {
      int setting619;
      if (client.currentScreen != null) {
         if (!(client.currentScreen instanceof InventoryScreen) || !(Boolean)this.allowInventory.getValue()) {
            return;
         }

         this.queue.clear();
         this.queue2.clear();
         this.queue3.clear();
         this.queue4.clear();
         setting619 = 0;
         ItemStack stack = client.player.getInventory().getStack(0);
         if (!stack.isEmpty()) {
            Item slot391 = stack.getItem();
            if (slot391 instanceof ArmorItem && (!(Boolean)this.noBinding.getValue() || !this.isSlot20(stack, Enchantments.BINDING_CURSE))) {
               int slot392 = ((ArmorItem)slot391).getSlotType().getEntitySlotId();
               if (!((float)(stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage() < (Float)this.minDurability.getValue())) {
                  AutoArmorStackArmorItemHelper autoArmorStackArmorItemHelper = new AutoArmorStackArmorItemHelper(this, slot392, 0, stack);
                  switch (slot392) {
                     case 0:
                        this.queue.add(autoArmorStackArmorItemHelper);
                        break;
                     case 1:
                        this.queue2.add(autoArmorStackArmorItemHelper);
                        break;
                     case 2:
                        this.queue3.add(autoArmorStackArmorItemHelper);
                        break;
                     case 3:
                        this.queue4.add(autoArmorStackArmorItemHelper);
                  }
               }
            }
         }

         setting619++;
      } else {
         this.queue.clear();
         this.queue2.clear();
         this.queue3.clear();
         this.queue4.clear();
         setting619 = 0;
      }

      for (; setting619 < 36; setting619++) {
         PlayerInventory slot393 = client.player.getInventory();
         int slot394 = setting619;
         ItemStack slot395 = slot393.getStack(slot394);
         if (!slot395.isEmpty()) {
            Item slot396 = slot395.getItem();
            if (slot396 instanceof ArmorItem && (!(Boolean)this.noBinding.getValue() || !this.isSlot20(slot395, Enchantments.BINDING_CURSE))) {
               int slot397 = ((ArmorItem)slot396).getSlotType().getEntitySlotId();
               if (!((float)(slot395.getMaxDamage() - slot395.getDamage()) / slot395.getMaxDamage() < (Float)this.minDurability.getValue())) {
                  AutoArmorStackArmorItemHelper autoArmorStackArmorItemHelper2 = new AutoArmorStackArmorItemHelper(this, slot397, setting619, slot395);
                  switch (slot397) {
                     case 0:
                        this.queue.add(autoArmorStackArmorItemHelper2);
                        break;
                     case 1:
                        this.queue2.add(autoArmorStackArmorItemHelper2);
                        break;
                     case 2:
                        this.queue3.add(autoArmorStackArmorItemHelper2);
                        break;
                     case 3:
                        this.queue4.add(autoArmorStackArmorItemHelper2);
                  }
               }
            }
         }
      }

      for (int index194 = 0; index194 < 4; index194++) {
         PlayerInventory playerInventory = client.player.getInventory();
         int slot398 = index194;
         ItemStack slot399 = playerInventory.getArmorStack(slot398);
         if (!(Boolean)this.elytraPriority.getValue() || slot399.getItem() != Items.ELYTRA) {
            float slot400 = (float)(slot399.getMaxDamage() - slot399.getDamage()) / slot399.getMaxDamage();
            if (slot399.isEmpty() && !(slot400 >= (Float)this.minDurability.getValue())) {
               switch (index194) {
                  case 0:
                     if (!this.queue.isEmpty()) {
                        AutoArmorStackArmorItemHelper autoArmorStackArmorItemHelper3 = (AutoArmorStackArmorItemHelper)this.queue.poll();
                        this.computeSlot26(autoArmorStackArmorItemHelper3.computeItemStack8(), autoArmorStackArmorItemHelper3.computeItemStack9());
                     }
                     break;
                  case 1:
                     if (!this.queue2.isEmpty()) {
                        AutoArmorStackArmorItemHelper autoArmorStackArmorItemHelper4 = (AutoArmorStackArmorItemHelper)this.queue2.poll();
                        this.computeSlot26(autoArmorStackArmorItemHelper4.computeItemStack8(), autoArmorStackArmorItemHelper4.computeItemStack9());
                     }
                     break;
                  case 2:
                     if (!this.queue3.isEmpty()) {
                        AutoArmorStackArmorItemHelper autoArmorStackArmorItemHelper5 = (AutoArmorStackArmorItemHelper)this.queue3.poll();
                        this.computeSlot26(autoArmorStackArmorItemHelper5.computeItemStack8(), autoArmorStackArmorItemHelper5.computeItemStack9());
                     }
                     break;
                  case 3:
                     if (!this.queue4.isEmpty()) {
                        AutoArmorStackArmorItemHelper autoArmorStackArmorItemHelper6 = (AutoArmorStackArmorItemHelper)this.queue4.poll();
                        this.computeSlot26(autoArmorStackArmorItemHelper6.computeItemStack8(), autoArmorStackArmorItemHelper6.computeItemStack9());
                     }
               }
            }
         }
      }
   }

   public void computeSlot26(int slot401, int slot402) {
      ItemStack stack = client.player.getInventory().getArmorStack(slot401);
      slot401 = 8 - slot401;
      InventoryTracker inventoryTracker2 = Managers.inventoryTracker;
      int slot403;
      if (slot402 < 9) {
         InventoryTracker slot404 = inventoryTracker2;
         slot403 = slot402 + 36;
         inventoryTracker2 = slot404;
      } else {
         InventoryTracker inventoryTracker3 = inventoryTracker2;
         slot403 = slot402;
         inventoryTracker2 = inventoryTracker3;
      }

      inventoryTracker2.createPacket19(slot403);
      if (!stack.isEmpty()) {
         Managers.inventoryTracker.createPacket19(slot401);
         inventoryTracker2 = Managers.inventoryTracker;
         if (slot402 < 9) {
            InventoryTracker inventoryTracker4 = inventoryTracker2;
            slot403 = slot402 + 36;
            inventoryTracker2 = inventoryTracker4;
         } else {
            InventoryTracker inventoryTracker5 = inventoryTracker2;
            slot403 = slot402;
            inventoryTracker2 = inventoryTracker5;
         }

         inventoryTracker2.createPacket19(slot403);
      } else {
         Managers.inventoryTracker.createPacket19(slot401);
      }
   }

   public boolean isSlot20(ItemStack stack, RegistryKey registryKey) {
      ComponentMap slot405 = stack.getComponents();
      ComponentType componentType = DataComponentTypes.ENCHANTMENTS;
      if (slot405.contains(componentType)) {
         slot405 = stack.getComponents();
         ComponentType componentType2 = DataComponentTypes.ENCHANTMENTS;
         Iterator slot406 = ((ItemEnchantmentsComponent)slot405.get(componentType2)).getEnchantments().iterator();

         while (slot406.hasNext()) {
            RegistryEntry registryEntry = (RegistryEntry)slot406.next();
            if (registryEntry.getKey().isPresent() && ((RegistryKey)registryEntry.getKey().get()).equals(registryKey)) {
               return true;
            }
         }
      }

      return false;
   }
}
