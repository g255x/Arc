package me.g255.arc.client.module.combat;

import java.util.function.Predicate;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.registry.entry.RegistryEntry;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.handler.EntityHandler;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.world.EntityInteractType;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.player.EnchantmentUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AntiWeakness extends ClientModule {
   public static AntiWeakness INSTANCE;
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "anti weak switch delay", 0.0F, 5.0F, 100.0F));
   StopwatchImpl stopwatchImpl = new StopwatchImpl();
   boolean isModule20;

   public AntiWeakness() {
      super("AntiWeakness", "Prevent weakness inability to attack", ModuleCategory.COMBAT);
      INSTANCE = this;
   }

   @EventListener(priority = 99)
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (client.player != null && client.world != null && !this.isModule20) {
         if (this.stopwatchImpl.hasElapsed((Float)this.delay.getValue() * 1000.0F)) {
            Packet event752 = sendImmediatelyEvent.getPacket();
            if (event752 instanceof EntityHandler && ((EntityHandler)event752).createPacket() == EntityInteractType.ATTACK) {
               ItemStack stack = Managers.inventoryTracker.computeSlot12();
               if (stack.getItem() instanceof PickaxeItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem) {
                  return;
               }

               RegistryEntry registryEntry = StatusEffects.WEAKNESS;
               StatusEffectInstance statusEffectInstance = client.player.getStatusEffect(registryEntry);
               RegistryEntry registryEntry2 = StatusEffects.STRENGTH;
               StatusEffectInstance statusEffectInstance2 = client.player.getStatusEffect(registryEntry2);
               if (statusEffectInstance == null || statusEffectInstance2 != null && statusEffectInstance.getAmplifier() < statusEffectInstance2.getAmplifier()) {
                  return;
               }

               Predicate setting271 = new Predicate() {
                  @Override
                  public boolean test(Object sendImmediatelyEvent) {
                     return AntiWeakness.isItemStack10((ItemStack)sendImmediatelyEvent);
                  }
               };
               Setting setting272 = this.swapAction;
               StackSlotHelper stackSlotHelper = new StackSlotHelper(setting271, (SwapMode)setting272.getValue()).findTargetSlot();
               if (stackSlotHelper.isSlotValid()) {
                  int setting273 = Managers.inventoryTracker.getSelectedSlot();
                  this.isModule20 = true;
                  stackSlotHelper.swapToSlot(setting273);
                  Managers.serverManager.computePacket7(sendImmediatelyEvent.getPacket());
                  stackSlotHelper.swapToSlotWithMode(setting273);
                  this.isModule20 = false;
                  this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                  sendImmediatelyEvent.cancel();
               }
            }
         }
      }
   }

   public boolean isEvent26() {
      Item event753 = Managers.inventoryTracker.computeSlot12().getItem();
      if (!(event753 instanceof SwordItem) && !(event753 instanceof PickaxeItem)) {
         RegistryEntry registryEntry = StatusEffects.WEAKNESS;
         StatusEffectInstance statusEffectInstance = client.player.getStatusEffect(registryEntry);
         RegistryEntry registryEntry2 = StatusEffects.STRENGTH;
         StatusEffectInstance statusEffectInstance2 = client.player.getStatusEffect(registryEntry2);
         if (statusEffectInstance != null && (statusEffectInstance2 == null || statusEffectInstance.getAmplifier() >= statusEffectInstance2.getAmplifier())) {
            return !INSTANCE.isEnabled() ? false : new StackSlotHelper(new Predicate() {
               @Override
               public boolean test(Object slot274) {
                  return AntiWeakness.isSlot19((ItemStack)slot274);
               }
            }, (SwapMode)this.swapAction.getValue()).findTargetSlot().isSlotValid();
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   static boolean isSlot19(ItemStack stack) {
      return stack.getItem() instanceof SwordItem;
   }

   static boolean isItemStack10(ItemStack stack) {
      boolean lastIsItemStack;
      if (EnchantmentUtils.computeItemStack4(stack, Enchantments.SHARPNESS) > 0) {
         lastIsItemStack = true;
      } else {
         lastIsItemStack = false;
      }

      return lastIsItemStack;
   }
}
