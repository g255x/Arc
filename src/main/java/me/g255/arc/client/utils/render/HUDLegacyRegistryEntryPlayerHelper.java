package me.g255.arc.client.utils.render;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import me.g255.arc.client.config.ConfigContainer;

public class HUDLegacyRegistryEntryPlayerHelper implements Comparable {
   private final RegistryEntry registryEntry;
   private final int config4;
   private int config5;
   public static boolean isConfig15;

   public HUDLegacyRegistryEntryPlayerHelper(RegistryEntry registryEntry2, int config145, int config146) {
      this.registryEntry = registryEntry2;
      this.config4 = config145;
      this.config5 = config146;
   }

   public void computeConfig19() {
      RegistryEntry registryEntry2 = this.registryEntry;
      StatusEffectInstance statusEffectInstance = ConfigContainer.client.player.getStatusEffect(registryEntry2);
      if (statusEffectInstance != null) {
         this.config5 = statusEffectInstance.getDuration();
      }
   }

   public String computeConfig20() {
      return ((StatusEffect)this.getRegistryEntry().value()).getName().getString();
   }

   public RegistryEntry getRegistryEntry() {
      return this.registryEntry;
   }

   public int computePlayer7() {
      return this.config4;
   }

   public int computePlayer8() {
      return this.config5;
   }

   public int getPlayer4(HUDLegacyRegistryEntryPlayerHelper hudLegacyRegistryEntryPlayerHelper) {
      String player45 = hudLegacyRegistryEntryPlayerHelper.computeConfig20();
      String str = this.computeConfig20();
      return player45.compareTo(str);
   }

   @Override
   public int compareTo(Object player46) {
      return this.getPlayer4((HUDLegacyRegistryEntryPlayerHelper)player46);
   }
}
