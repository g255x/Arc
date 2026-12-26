package me.g255.arc.client.model.movement;

public enum FastSwimVanillaNormalMode {
   VANILLA,
   NORMAL;

   private static final FastSwimVanillaNormalMode[] tempMovement = createMovement28();

   private static FastSwimVanillaNormalMode[] createMovement28() {
      return new FastSwimVanillaNormalMode[]{VANILLA, NORMAL};
   }
}
