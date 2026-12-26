package me.g255.arc.client.model.movement;

public enum SpinBotOffStaticMode {
   MOVEMENT9,
   STATIC,
   MOVEMENT10,
   MOVEMENT11,
   MOVEMENT12,
   JITTER;

   private static final SpinBotOffStaticMode[] movement7 = createValue60();

   private static SpinBotOffStaticMode[] createValue60() {
      return new SpinBotOffStaticMode[]{MOVEMENT9, STATIC, MOVEMENT10, MOVEMENT11, MOVEMENT12, JITTER};
   }
}
