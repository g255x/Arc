package me.g255.arc.client.model;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import me.g255.arc.client.module.misc.Tooltips;
import me.g255.arc.client.utils.render.ColorUtils;

public record ShulkerCompact(ItemStack shulker, boolean compact, int color, int module6, List stacks) {
   public static boolean isModule12;

   public static ShulkerCompact computeModule2(ItemStack stack, int module279) {
      ShulkerBoxBlock shulkerBoxBlock = createItemStack(stack);
      if (shulkerBoxBlock == null) {
         return null;
      }

      DefaultedList defaultedList = DefaultedList.ofSize(27, ItemStack.EMPTY);
      ComponentMap color97 = stack.getComponents();
      ComponentType componentType = DataComponentTypes.CONTAINER;
      ContainerComponent containerComponent = (ContainerComponent)color97.get(componentType);
      boolean currentIsIndex = (Boolean)Tooltips.INSTANCE.compact.getValue();
      if (containerComponent != null) {
         List list = containerComponent.stream().toList();

         label56:
         for (int index70 = 0; index70 < list.size(); index70++) {
            List index71 = list;
            int index72 = index70;
            ItemStack index73 = (ItemStack)index71.get(index72);
            DefaultedList defaultedList2 = defaultedList;
            int index74 = index70;
            ((List)defaultedList2).set(index74, index73);
            if (index73.getMaxCount() == 1) {
               Item index75;
               do {
                  index75 = index73.getItem();

                  do {
                     if (++index70 >= list.size()) {
                        break label56;
                     }

                     index73 = (ItemStack)list.get(index70);
                     ((DefaultedList)defaultedList).set(index70, index73);
                  } while (index73.getMaxCount() != 1);
               } while ((Item)index75 == null || index73.getItem().equals(index75));

               while (true) {
                  currentIsIndex = false;

                  do {
                     index75 = index73.getItem();

                     do {
                        if (++index70 >= list.size()) {
                           return new ShulkerCompact(stack, currentIsIndex, createColor7(shulkerBoxBlock), module279, defaultedList);
                        }

                        index73 = (ItemStack)list.get(index70);
                        ((DefaultedList)defaultedList).set(index70, index73);
                     } while (index73.getMaxCount() != 1);
                  } while ((Item)index75 == null || index73.getItem().equals(index75));
               }
            }
         }
      }

      if (currentIsIndex) {
         createColor8(defaultedList);
      }

      return new ShulkerCompact(stack, currentIsIndex, createColor7(shulkerBoxBlock), module279, defaultedList);
   }

   public static int createColor7(ShulkerBoxBlock shulkerBoxBlock) {
      return shulkerBoxBlock.getColor() != null ? ColorUtils.createColor43(shulkerBoxBlock.getColor().getMapColor().color, 255) : -6728784;
   }

   private static void createColor8(List list) {
      HashMap hashMap = new HashMap();
      Iterator color98 = list.iterator();

      while (color98.hasNext()) {
         ItemStack stack = (ItemStack)color98.next();
         if (!stack.isEmpty()) {
            HashMap color99 = hashMap;
            Item firstItemStack = stack.getItem();
            Integer tempItemStack = stack.getCount();
            BiFunction biFunction = new BiFunction() {
               @Override
               public Object apply(Object newItemStack, Object oldItemStack) {
                  return new Integer(Integer.sum(((Integer)newItemStack).intValue(), ((Integer)oldItemStack).intValue()));
               }
            };
            Integer integer = tempItemStack;
            Item itemStack2 = firstItemStack;
            color99.merge(itemStack2, integer, biFunction);
         }
      }

      list.clear();
      int itemStack3 = 0;
      Iterator itemStack4 = hashMap.entrySet().iterator();

      while (itemStack4.hasNext()) {
         Entry entry = (Entry)itemStack4.next();
         int itemStack5 = itemStack3++;
         ItemStack itemStack6 = new ItemStack((ItemConvertible)entry.getKey(), (Integer)entry.getValue());
         int itemStack7 = itemStack5;
         list.set(itemStack7, itemStack6);
      }
   }

   private static ShulkerBoxBlock createItemStack(ItemStack stack) {
      Item slot34 = stack.getItem();
      if (slot34 instanceof BlockItem) {
         Block block2 = ((BlockItem)slot34).getBlock();
         if (block2 instanceof ShulkerBoxBlock) {
            return (ShulkerBoxBlock)block2;
         }
      }

      return null;
   }

   public int getSlot() {
      return this.module6;
   }
}
