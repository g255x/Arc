package me.g255.arc.client.model.combat;

public enum AutoCrystalNativeProtocolMode {
   NATIVE,
   PROTOCOL;

   private static final AutoCrystalNativeProtocolMode[] oldCrystal = createCrystal10();

   private static AutoCrystalNativeProtocolMode[] createCrystal10() {
      return new AutoCrystalNativeProtocolMode[]{NATIVE, PROTOCOL};
   }
}
