package me.g255.arc.client.utils.player;

import java.util.Iterator;
import net.minecraft.block.BlockState;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import me.g255.arc.client.module.exploit.SpearFix;

public class StackPlayerUtils {
   public static boolean isModule92;

   public static float computeModule10(PlayerEntity module370, ItemStack stack, BlockState state, boolean isModule115, boolean isModule116, boolean isModule117) {
      if (SpearFix.isEvent32(stack)) {
         return 0.0F;
      }

      Item module371 = stack.getItem();
      if (module370.isCreative()) {
         return !((Item)module371 instanceof SwordItem) && (Item)module371 != Items.TRIDENT && (Item)module371 != Items.DEBUG_STICK && (Item)module371 != Items.MACE ? 1.0F : 0.0F;
      }

      float mineTarget69 = state.getBlock().getHardness();
      if (mineTarget69 == -1.0F) {
         return 0.0F;
      }

      float mineTarget70 = computeMineTarget7(state, stack);
      if (StatusEffectUtil.hasHaste((LivingEntity)module370)) {
         mineTarget70 *= 1.0F + (StatusEffectUtil.getHasteAmplifier((LivingEntity)module370) + 1) * 0.2F;
      }

      RegistryEntry registryEntry = StatusEffects.MINING_FATIGUE;
      if (module370.hasStatusEffect(registryEntry)) {
         RegistryEntry registryEntry2 = StatusEffects.MINING_FATIGUE;
         switch (module370.getStatusEffect(registryEntry2).getAmplifier()) {
            case 0:
               mineTarget70 *= 0.3F;
               break;
            case 1:
               mineTarget70 *= 0.09F;
               break;
            case 2:
               mineTarget70 *= 0.0027F;
               break;
            default:
               mineTarget70 *= 8.1E-4F;
         }
      }

      if (isModule117) {
         Iterator player40 = module370.getArmorItems().iterator();

         label76:
         while (true) {
            if (!player40.hasNext()) {
               mineTarget70 /= 5.0F;
               break;
            }

            ComponentMap player41 = ((ItemStack)player40.next()).getComponents();
            ComponentType componentType = DataComponentTypes.ENCHANTMENTS;
            ItemEnchantmentsComponent itemEnchantmentsComponent = (ItemEnchantmentsComponent)player41.get(componentType);
            if (itemEnchantmentsComponent != null) {
               Iterator itemStack85 = itemEnchantmentsComponent.getEnchantments().iterator();

               while (itemStack85.hasNext()) {
                  RegistryEntry registryEntry3 = (RegistryEntry)itemStack85.next();
                  if (registryEntry3.getKey().isPresent() && ((RegistryKey)registryEntry3.getKey().get()).equals(Enchantments.AQUA_AFFINITY)) {
                     break label76;
                  }
               }
            }
         }
      }

      if (!isModule115 || !module370.isOnGround() && isModule116) {
         mineTarget70 /= 5.0F;
      }

      float player42 = mineTarget70 / mineTarget69;
      float player43;
      if (state.isToolRequired() && !stack.isSuitableFor(state)) {
         player43 = 100.0F;
      } else {
         player43 = 30.0F;
      }

      return player42 / player43;
   }

   public static float computeMineTarget7(BlockState state, ItemStack stack) {
      if (SpearFix.isEvent32(stack)) {
         return 0.0F;
      }

      float mineTarget71 = stack.getMiningSpeedMultiplier(state);
      if (mineTarget71 > 1.0F && stack.isSuitableFor(state)) {
         int mineTarget72 = EnchantmentUtils.computeItemStack4(stack, Enchantments.EFFICIENCY);
         if (mineTarget72 > 0) {
            mineTarget71 += mineTarget72 * mineTarget72 + 1;
         }
      }

      return mineTarget71;
   }
}
