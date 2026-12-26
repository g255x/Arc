package me.g255.arc.client.model.combat;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

public enum OffhandItemOption {
   TOTEM(Items.TOTEM_OF_UNDYING),
   GAPPLE(Items.ENCHANTED_GOLDEN_APPLE),
   CRYSTAL(Items.END_CRYSTAL),
   CHORUS(Items.CHORUS_FRUIT);

   private final Item crystal7;
   private static final OffhandItemOption[] crystal8 = createCrystal12();

   OffhandItemOption(Item crystal147) {
      this.crystal7 = crystal147;
   }

   public Item createCrystal11() {
      return this.crystal7;
   }

   private static OffhandItemOption[] createCrystal12() {
      return new OffhandItemOption[]{TOTEM, GAPPLE, CRYSTAL, CHORUS};
   }
}
