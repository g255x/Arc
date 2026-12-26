package me.g255.arc.client.module.player;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import me.g255.arc.client.event.player.SwingHandEvent;
import me.g255.arc.client.model.player.SwingMainhandOffhandMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Swing extends ClientModule {
   private static Swing INSTANCE;
   Setting hand = this.registerSetting(new EnumSetting("Hand", "The player swinging hand", SwingMainhandOffhandMode.MAINHAND, SwingMainhandOffhandMode.values()));
   private Hand module107;
   private Hand module108;

   public Swing() {
      super("Swing", "Modifies the swinging hand", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static Swing createSetting99() {
      return INSTANCE;
   }

   @Override
   public void onDisable() {
      if (client.player != null) {
         this.module107 = client.player.preferredHand;
         if (this.hand.getValue() != SwingMainhandOffhandMode.PACKET) {
            this.getEvent51((SwingMainhandOffhandMode)this.hand.getValue());
         }
      }
   }

   @Override
   public void enable() {
      if (client.player != null) {
         Hand event1393 = this.module107;
         client.player.preferredHand = event1393;
      }
   }

   @EventListener
   public void onSwingHand(SwingHandEvent swingHandEvent) {
      this.getEvent51((SwingMainhandOffhandMode)this.hand.getValue());
   }

   private void getEvent51(SwingMainhandOffhandMode swingMainhandOffhandMode) {
      this.module108 = switch ((SwingMainhandOffhandMode)swingMainhandOffhandMode) {
         case MAINHAND -> Hand.MAIN_HAND;
         case OFFHAND -> Hand.OFF_HAND;
         case PACKET4 -> {
            if (client.player.handSwinging && client.player.handSwingTicks < this.computeMineTarget6() / 2 && client.player.handSwingTicks >= 0) {
               yield this.module108;
            } else if (this.module108 != Hand.MAIN_HAND) {
               yield Hand.MAIN_HAND;
            } else {
               yield Hand.OFF_HAND;
            }
         }
         case PACKET -> {
            client.player.handSwingTicks = 0;
            client.player.handSwinging = false;
            yield null;
         }
      };
      if (this.module108 != null) {
         Hand mineTarget64 = this.module108;
         client.player.preferredHand = mineTarget64;
      }
   }

   public int computeMineTarget6() {
      if (StatusEffectUtil.hasHaste((LivingEntity)client.player)) {
         return 6 - (1 + StatusEffectUtil.getHasteAmplifier((LivingEntity)client.player));
      }

      RegistryEntry registryEntry = StatusEffects.MINING_FATIGUE;
      int mineTarget65;
      if (client.player.hasStatusEffect(registryEntry)) {
         RegistryEntry registryEntry2 = StatusEffects.MINING_FATIGUE;
         mineTarget65 = 6 + (1 + client.player.getStatusEffect(registryEntry2).getAmplifier()) * 2;
      } else {
         mineTarget65 = 6;
      }

      return mineTarget65;
   }

   public Hand getHand3() {
      return this.module108;
   }

   public Hand getHand2() {
      return this.module107;
   }

   private static MatchException createSetting4() {
      return new MatchException(null, null);
   }
}
