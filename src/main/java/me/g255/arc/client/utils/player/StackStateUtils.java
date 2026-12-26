package me.g255.arc.client.utils.player;

import java.util.Iterator;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.BreakManager;
import me.g255.arc.client.manager.Managers;

public class StackStateUtils {
   public static boolean targetIsWidget;

   public static double getWidget15(BlockPos pos, boolean isWidget16) {
      ItemStack stack = computeWidget11(pos);
      double position429;
      if (isWidget16) {
         ItemStack position430 = stack;
         position429 = 1.0;
         stack = position430;
      } else {
         ItemStack slot616 = stack;
         position429 = BreakManager.module2;
         stack = slot616;
      }

      return computePosition19(pos, stack, position429);
   }

   private static ItemStack computeWidget11(BlockPos pos) {
      PlayerInventory widget423 = Mc.client.player.getInventory();
      int mineTarget73 = Managers.inventoryTracker.getSelectedSlot();
      ItemStack stack = widget423.getStack(mineTarget73);
      float mineTarget74 = Float.MIN_VALUE;
      Iterator mineTarget75 = Mc.client.player.currentScreenHandler.slots.iterator();

      while (mineTarget75.hasNext()) {
         ItemStack mineTarget76 = ((Slot)mineTarget75.next()).getStack();
         if (!mineTarget76.isEmpty()) {
            int mineTarget77 = EnchantmentUtils.computeItemStack4(mineTarget76, Enchantments.EFFICIENCY);
            ItemStack mineTarget78 = mineTarget76;
            BlockState state = Mc.client.world.getBlockState(pos);
            float mineTarget79 = mineTarget78.getMiningSpeedMultiplier(state);
            if (mineTarget77 + mineTarget79 > mineTarget74 && mineTarget79 > 1.0F) {
               mineTarget74 = mineTarget77 + mineTarget79;
               stack = mineTarget76;
            }
         }
      }

      return stack;
   }

   private static double computePosition19(BlockPos pos, ItemStack stack, double position431) {
      return 1.0F / computePosition20(pos, stack) / 20.0F * 1000.0F * position431;
   }

   private static float computePosition20(BlockPos pos, ItemStack stack) {
      BlockState state = Mc.client.world.getBlockState(pos);
      BlockState position432 = state;
      ClientWorld world2 = Mc.client.world;
      float position433 = position432.getHardness((BlockView)world2, pos);
      if (position433 < 0.0F) {
         return 0.0F;
      }

      float position434;
      if (state.isToolRequired() && !stack.isSuitableFor(state)) {
         position434 = 100.0F;
      } else {
         position434 = 30.0F;
      }

      float itemStack86 = position434;
      return getItemStack2(state, stack) / position433 / itemStack86;
   }

   private static float getItemStack2(BlockState state, ItemStack stack) {
      float itemStack87 = computeMineTarget5(state, stack);
      if (itemStack87 > 1.0F) {
         int itemStack88 = EnchantmentUtils.computeItemStack4(stack, Enchantments.EFFICIENCY);
         if (itemStack88 > 0 && !stack.isEmpty()) {
            itemStack87 += (float)(StrictMath.pow(itemStack88, 2.0) + 1.0);
         }
      }

      float itemStack89;
      if (itemStack87 < 0.0F) {
         itemStack89 = 0.0F;
      } else {
         itemStack89 = itemStack87;
      }

      return itemStack89;
   }

   private static float computeMineTarget5(BlockState state, ItemStack stack) {
      float mineTarget80 = 1.0F;
      if (stack != null && !stack.isEmpty()) {
         mineTarget80 = 1.0F * stack.getMiningSpeedMultiplier(state);
      }

      return mineTarget80;
   }
}
