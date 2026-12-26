package me.g255.arc.client.utils.player;

import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ArmorItem.Type;
import net.minecraft.registry.RegistryKey;
import me.g255.arc.client.model.world.RegistryKeyOption;
import me.g255.arc.client.module.player.AutoArmor;

public class AutoArmorStackArmorItemHelper implements Comparable {
   private final int module155;
   private final int module156;
   private final ItemStack stack;
   final AutoArmor autoArmor;

   public AutoArmorStackArmorItemHelper(AutoArmor autoArmor2, int module364, int module365, ItemStack module366) {
      this.autoArmor = autoArmor2;
      this.module155 = module364;
      this.module156 = module365;
      this.stack = module366;
   }

   public int computeItemStack7(AutoArmorStackArmorItemHelper autoArmorStackArmorItemHelper) {
      if (this.module155 != autoArmorStackArmorItemHelper.module155) {
         return 0;
      }

      ItemStack itemStack72 = autoArmorStackArmorItemHelper.getStack();
      ArmorItem armorItem = (ArmorItem)this.stack.getItem();
      ArmorItem armorItem2 = (ArmorItem)itemStack72.getItem();
      ArmorMaterial itemStack73 = (ArmorMaterial)armorItem.getMaterial().value();
      Type type = armorItem.getType();
      int itemStack74 = itemStack73.getProtection(type);
      ArmorMaterial itemStack75 = (ArmorMaterial)armorItem2.getMaterial().value();
      Type itemStack76 = armorItem2.getType();
      int itemStack77 = itemStack74 - itemStack75.getProtection(itemStack76);
      if (itemStack77 != 0) {
         return itemStack77;
      }

      RegistryKey registryKey = ((RegistryKeyOption)this.autoArmor.priority.getValue()).createValue28();
      if ((Boolean)this.autoArmor.leggingsBlastPriority.getValue() && this.module155 == 2) {
         RegistryKey registryKey2 = Enchantments.BLAST_PROTECTION;
         ItemStack itemStack78 = this.stack;
         if (this.autoArmor.isSlot20(itemStack78, registryKey2)) {
            return -1;
         }
      }

      if (this.autoArmor.isSlot20(this.stack, registryKey)) {
         byte itemStack79;
         if (this.autoArmor.isSlot20(itemStack72, registryKey)) {
            itemStack79 = 0;
         } else {
            itemStack79 = -1;
         }

         return itemStack79;
      } else {
         byte itemStack80;
         if (this.autoArmor.isSlot20(itemStack72, registryKey)) {
            itemStack80 = 1;
         } else {
            itemStack80 = 0;
         }

         return itemStack80;
      }
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public int computeItemStack8() {
      return this.module155;
   }

   public int computeItemStack9() {
      return this.module156;
   }

   @Override
   public int compareTo(Object itemStack81) {
      return this.computeItemStack7((AutoArmorStackArmorItemHelper)itemStack81);
   }
}
