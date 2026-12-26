package me.g255.arc.client.module.player;

import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.event.combat.AttackBlockEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.utils.player.EnchantmentUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class AutoTool extends ClientModule {
   private static AutoTool INSTANCE;

   public AutoTool() {
      super("AutoTool", "Automatically switches to a tool before mining", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static AutoTool computeMineTarget2() {
      return INSTANCE;
   }

   public static int computeMineTarget3(BlockState state) {
      int mineTarget50 = computeMineTarget4(state);
      return mineTarget50 != -1 ? mineTarget50 : client.player.getInventory().selectedSlot;
   }

   public static int computeMineTarget4(BlockState state) {
      float mineTarget51 = Float.MIN_VALUE;
      int mineTarget52 = -1;
      int mineTarget53 = 0;

      do {
         PlayerInventory mineTarget54 = client.player.getInventory();
         int mineTarget55 = mineTarget53;
         ItemStack stack = mineTarget54.getStack(mineTarget55);
         if (!stack.isEmpty()) {
            int mineTarget56 = EnchantmentUtils.computeItemStack4(stack, Enchantments.EFFICIENCY);
            float mineTarget57 = stack.getMiningSpeedMultiplier(state);
            if (mineTarget56 + mineTarget57 > mineTarget51 && mineTarget57 > 1.0F) {
               mineTarget51 = mineTarget56 + mineTarget57;
               mineTarget52 = mineTarget53;
            }
         }
      } while (++mineTarget53 < 9);

      return mineTarget52;
   }

   @EventListener
   public void onAttackBlock(AttackBlockEvent attackBlockEvent) {
      ClientWorld event1347 = client.world;
      BlockPos pos = attackBlockEvent.getPos();
      int event1348 = computeMineTarget3(event1347.getBlockState(pos));
      if (event1348 != -1) {
         client.player.getInventory().selectedSlot = event1348;
      }
   }
}
