package me.g255.arc.client.module.combat;

import java.util.Iterator;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.DefaultDegreesMode;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.utils.player.EnchantmentUtils;
import me.g255.arc.client.utils.player.StackPlayerUtils2;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoXP extends Module5 {
   private static AutoXP INSTANCE;
   private final TickStopwatch unidentifiedHelper22 = new TickStopwatch();
   Setting multiTask = this.registerSetting(new BooleanSetting("MultiTask", "Allows you to throw xp while using items", false));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Delay to throw xp in ticks", 1.0F, 1.0F, 10.0F, DefaultDegreesMode.DEFAULT));
   Setting shiftTicks = this.registerSetting(new NumberSetting("ShiftTicks", "The number of xp bottles to throw in one tick", 1, 1, 64));
   Setting durabilityCheck = this.registerSetting(new BooleanSetting("DurabilityCheck", "Check if your armor and held item durability is full then disables if it is", true));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Rotates the player while throwing xp", false));
   Setting throwAtFeet = this.registerSetting(new BooleanSetting("ThrowAtFeet", "Throw the XP bottles at your feet", true));
   Setting mendHandItem = this.registerSetting(new BooleanSetting("MendHandItem", "Mend item in your hand", true));
   Setting swing = this.registerSetting(new EnumSetting("Swing", "Swing side for throw", SwingMode.Normal, SwingMode.values()));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting autoDisable = this.registerSetting(new BooleanSetting("AutoDisable", "Auto disable the module when mending finish or no xp bottles", false));
   public static boolean isModule24;

   public AutoXP() {
      super("AutoXP", "Automatically throws xp silently.", ModuleCategory.COMBAT, 850);
      INSTANCE = this;
   }

   public static AutoXP createModule3() {
      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      return String.valueOf(StackPlayerUtils2.computeSlot20(Items.EXPERIENCE_BOTTLE));
   }

   @EventListener
   public void createEvent30(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if ((Boolean)this.durabilityCheck.getValue() && this.isSlot5()) {
         if ((Boolean)this.autoDisable.getValue()) {
            this.disable();
         }
      } else if (!Blink.isSetting41()) {
         if (client.player != null && this.unidentifiedHelper22.hasElapsed((Number)this.delay.getValue())) {
            if (!client.player.isUsingItem() || (Boolean)this.multiTask.getValue()) {
               StackSlotHelper stackSlotHelper = new StackSlotHelper(Items.EXPERIENCE_BOTTLE, (SwapMode)this.swapAction.getValue()).findTargetSlot();
               if (stackSlotHelper.isSlotValid()) {
                  if ((Boolean)this.rotate.getValue()) {
                     float slot288 = client.player.getYaw();
                     boolean isSlot21 = (Boolean)this.throwAtFeet.getValue();
                     float slot289 = slot288;
                     float slot290;
                     if (isSlot21) {
                        slot289 = 90.0F;
                        slot290 = slot289;
                     } else {
                        slot289 = client.player.getPitch();
                        slot290 = slot289;
                     }

                     this.getMovement2(slot290, slot289);
                     if (this.isMovement()) {
                        return;
                     }

                     float slot291 = Managers.movementTracker.computeEvent33();
                     if ((Boolean)this.throwAtFeet.getValue() && slot291 < 70.0F) {
                        return;
                     }
                  }

                  int slot292 = Managers.inventoryTracker.getSelectedSlot();
                  stackSlotHelper.swapToSlot(slot292);

                  for (int index108 = 0; index108 < (Integer)this.shiftTicks.getValue(); index108++) {
                     Managers.serverManager.sendSequencedPacket(this::computePacket4);
                     ((SwingMode)this.swing.getValue()).swingHand(Hand.MAIN_HAND);
                  }

                  stackSlotHelper.swapToSlotWithMode(slot292);
                  this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
               } else if ((Boolean)this.autoDisable.getValue()) {
                  this.disable();
               }
            }
         }
      }
   }

   private boolean isSlot5() {
      if ((this.isDamage4(Managers.inventoryTracker.computeSlot12()) || !(Boolean)this.mendHandItem.getValue()) && this.isDamage4(client.player.getOffHandStack())) {
         Iterator slot293 = client.player.getArmorItems().iterator();

         while (slot293.hasNext()) {
            ItemStack stack = (ItemStack)slot293.next();
            if (!this.isDamage4(stack)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean isDamage4(ItemStack stack) {
      if (stack.isEmpty()) {
         return true;
      }

      if (EnchantmentUtils.computeItemStack4(stack, Enchantments.MENDING) == 0) {
         return true;
      }

      int packet111 = stack.getMaxDamage();
      boolean isPacket38;
      if (stack.getDamage() != 0 && packet111 != 0) {
         isPacket38 = false;
      } else {
         isPacket38 = true;
      }

      return isPacket38;
   }

   private Packet computePacket4(int packet112) {
      Hand packet113 = Hand.MAIN_HAND;
      float packet114 = client.player.getYaw();
      boolean isPacket39 = (Boolean)this.throwAtFeet.getValue();
      float packet115 = packet114;
      Hand hand = packet113;
      float packet116;
      if (isPacket39) {
         packet113 = hand;
         packet115 = 90.0F;
         packet116 = packet115;
         hand = packet113;
      } else {
         packet113 = hand;
         packet115 = client.player.getPitch();
         packet116 = packet115;
         hand = packet113;
      }

      return new PlayerInteractItemC2SPacket(hand, packet112, packet116, packet115);
   }
}
