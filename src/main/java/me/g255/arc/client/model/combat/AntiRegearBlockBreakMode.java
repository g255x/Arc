package me.g255.arc.client.model.combat;

public enum AntiRegearBlockBreakMode {
   Block,
   Break,
   otherBLOCK;

   private static final AntiRegearBlockBreakMode[] otherBlock = createBlock();

   private static AntiRegearBlockBreakMode[] createBlock() {
      return new AntiRegearBlockBreakMode[]{Block, Break, otherBLOCK};
   }
}
