package me.g255.arc.client.model.combat;

public enum CrasherArmorSelectorMode {
   ARMOR,
   SELECTOR,
   CONSOLE,
   OUT_OF_BOUNDS,
   UNICODE;

   private static final CrasherArmorSelectorMode[] value14 = createValue77();

   private static CrasherArmorSelectorMode[] createValue77() {
      return new CrasherArmorSelectorMode[]{ARMOR, SELECTOR, CONSOLE, OUT_OF_BOUNDS, UNICODE};
   }
}
