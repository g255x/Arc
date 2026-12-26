package me.g255.arc.client.module.combat;

import java.util.Iterator;
import net.minecraft.client.network.SequencedPacketCreator;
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
import net.minecraft.util.math.Box;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.module.Module5;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.movement.Velocity;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoPotion extends Module5 {
   public static AutoPotion INSTANCE;
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Interval between throwing potions (seconds)", 0.0F, 2.0F, 10.0F));
   Setting swapAlternative = this.registerSetting(new BooleanSetting("SwapAlternative", "Uses inventory swap for swapping to potions", true));
   Setting always = this.registerSetting(new BooleanSetting("Always", "Always inventory swap", false, this.swapAlternative::getValue));
   Setting swingMode = this.registerSetting(new EnumSetting("Swing", "Swing side for throw", SwingMode.Normal, SwingMode.values()));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Speed", "Throw out the Speed potion", false));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("Resistance", "Throw out the Resistance potion", false));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("Strength", "Throw out the Strength potion", false));
   Setting booleanSetting4 = this.registerSetting(new BooleanSetting("MultiTask", "Allows throwing while using items", true));
   Setting booleanSetting5 = this.registerSetting(new BooleanSetting("GroundOnly", "Only throw potions while on ground", false));
   StopwatchImpl stopwatchImpl = new StopwatchImpl();

   public AutoPotion() {
      super("AutoPotion", "Automatically throws pot silently.", ModuleCategory.COMBAT, 900);
      INSTANCE = this;
      Setting setting302 = this.registerSetting(new KeybindSetting("ResistanceKey", "Press to throw out the Resistance potion", createPacket58(this.getConfigKey() + "-resistance", this::createPacket5)));
      Setting setting303 = this.registerSetting(new KeybindSetting("StrengthKey", "Press to throw out the Strength potion", createPacket58(this.getConfigKey() + "-strength", this::createPacket4)));
      Setting setting304 = this.registerSetting(new KeybindSetting("SpeedKey", "Press to throw out the Speed potion", createPacket58(this.getConfigKey() + "-speed", this::getPacket3)));
      Managers.playerScreenManager.setWidget4((KeybindAction)setting304.getValue(), (KeybindAction)setting303.getValue(), (KeybindAction)setting302.getValue());
   }

   public int createSetting9(RegistryEntry registryEntry) {
      int setting305 = 0;
      if ((Boolean)this.swapAlternative.getValue()) {
      }

      int setting306;
      do {
         PlayerInventory setting307 = client.player.getInventory();
         int slot284 = setting305;
         ItemStack stack = setting307.getStack(slot284);
         if (stack.getItem() == Items.SPLASH_POTION) {
            ItemStack slot285 = stack;
            PotionContentsComponent potionContentsComponent = PotionContentsComponent.DEFAULT;
            ComponentType componentType = DataComponentTypes.POTION_CONTENTS;
            Iterator slot286 = ((PotionContentsComponent)slot285.getOrDefault(componentType, potionContentsComponent)).getEffects().iterator();

            while (slot286.hasNext()) {
               if (((StatusEffectInstance)slot286.next()).getEffectType() == registryEntry) {
                  if (setting305 < 9) {
                     setting306 = setting305 + 36;
                  } else {
                     setting306 = setting305;
                  }

                  return setting306;
               }
            }
         }

         setting305++;
         if ((Boolean)this.swapAlternative.getValue()) {
            setting306 = 45;
         } else {
            setting306 = 9;
         }
      } while (setting305 < setting306);

      return -1;
   }

   @EventListener
   public void createSetting10(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (this.stopwatchImpl.hasElapsed((Float)this.delay.getValue() * 1000.0F)
         && ((Boolean)this.booleanSetting4.getValue() || !client.player.isUsingItem())
         && !Blink.isSetting41()
         && (
            !(Boolean)this.booleanSetting5.getValue()
               || client.player.isOnGround()
               || WorldUtils.isKey(1.0) && Velocity.isVelocity3(client.player, new Box(client.player.getBlockPos().down()))
         )) {
         label49:
         if ((Boolean)this.booleanSetting2_1.getValue()) {
            RegistryEntry registryEntry = StatusEffects.RESISTANCE;
            if (client.player.hasStatusEffect(registryEntry)) {
               RegistryEntry registryEntry2 = StatusEffects.RESISTANCE;
               if (client.player.getStatusEffect(registryEntry2).getAmplifier() >= 1) {
                  break label49;
               }
            }

            if (this.isSetting(StatusEffects.RESISTANCE)) {
               this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
               return;
            }
         }

         if ((Boolean)this.booleanSetting1_1.getValue()) {
            RegistryEntry registryEntry3 = StatusEffects.SPEED;
            if (!client.player.hasStatusEffect(registryEntry3) && this.isSetting(StatusEffects.SPEED)) {
               this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
               return;
            }
         }

         if ((Boolean)this.booleanSetting3.getValue()) {
            RegistryEntry registryEntry4 = StatusEffects.STRENGTH;
            if (!client.player.hasStatusEffect(registryEntry4) && this.isSetting(StatusEffects.STRENGTH)) {
               this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
            }
         }
      }
   }

   public boolean isSetting(RegistryEntry registryEntry) {
      if (!(Boolean)this.booleanSetting4.getValue() && client.player.isUsingItem()) {
         return false;
      }

      int setting308 = this.createSetting9(registryEntry);
      if (setting308 == -1) {
         return false;
      }

      int setting309 = Managers.inventoryTracker.getSelectedSlot();
      float setting310 = client.player.getYaw();
      if ((Boolean)this.swapAlternative.getValue() && (Boolean)this.always.getValue()) {
         Managers.inventoryTracker.computeSlot6(setting308, Managers.inventoryTracker.getSelectedSlot());
      } else if (setting308 >= 9) {
         if ((Boolean)this.swapAlternative.getValue()) {
            Managers.inventoryTracker.computeSlot6(setting308, Managers.inventoryTracker.getSelectedSlot());
         }
      } else {
         Managers.inventoryTracker.createEvent22(setting308);
      }

      RotationUtils.getModule9(setting310, 90.0F);
      final float packet101 = setting310;
      Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
         public Packet predict(int registryEntry) {
            return AutoPotion.getPacket2(packet101, registryEntry);
         }
      });
      ((SwingMode)this.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
      if ((Boolean)this.swapAlternative.getValue() && (Boolean)this.always.getValue()) {
         Managers.inventoryTracker.computeSlot6(setting308, Managers.inventoryTracker.getSelectedSlot());
      } else if (setting308 >= 9) {
         if ((Boolean)this.swapAlternative.getValue()) {
            Managers.inventoryTracker.computeSlot6(setting308, Managers.inventoryTracker.getSelectedSlot());
         }
      } else {
         Managers.inventoryTracker.createEvent22(setting309);
      }

      RotationUtils.getMovement6();
      return true;
   }

   static Packet getPacket2(float packet102, int packet103) {
      return createPacket57(Hand.MAIN_HAND, packet103, packet102);
   }

   private void getPacket3() {
      this.isSetting(StatusEffects.SPEED);
   }

   private void createPacket4() {
      this.isSetting(StatusEffects.STRENGTH);
   }

   private void createPacket5() {
      this.isSetting(StatusEffects.RESISTANCE);
   }

   private static KeybindAction createPacket58(String str, Runnable runnable) {
      return new KeybindAction(str, -1, runnable);
   }

   private static PlayerInteractItemC2SPacket createPacket57(Hand hand, int packet104, float packet105) {
      return new PlayerInteractItemC2SPacket(hand, packet104, packet105, 90.0F);
   }
}
