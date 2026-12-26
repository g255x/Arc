package me.g255.arc.client.model.render;

public enum TracersOnScreenOffScreenMode {
   ON_SCREEN,
   OFF_SCREEN,
   NORMAL;

   private static final TracersOnScreenOffScreenMode[] oldWidget = createWidget8();

   private static TracersOnScreenOffScreenMode[] createWidget8() {
      return new TracersOnScreenOffScreenMode[]{ON_SCREEN, OFF_SCREEN, NORMAL};
   }
}
