package me.g255.arc.client.model.world;

import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.RegistryKey;

public enum RegistryKeyOption {
   BLAST_PROTECTION(Enchantments.BLAST_PROTECTION),
   PROTECTION(Enchantments.PROTECTION),
   PROJECTILE_PROTECTION(Enchantments.PROJECTILE_PROTECTION);

   private final RegistryKey prevWorld;
   private static final RegistryKeyOption[] value48 = createValue29();

   RegistryKeyOption(RegistryKey registryKey) {
      this.prevWorld = registryKey;
   }

   public RegistryKey createValue28() {
      return this.prevWorld;
   }

   private static RegistryKeyOption[] createValue29() {
      return new RegistryKeyOption[]{BLAST_PROTECTION, PROTECTION, PROJECTILE_PROTECTION};
   }
}
