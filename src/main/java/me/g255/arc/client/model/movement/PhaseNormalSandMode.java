package me.g255.arc.client.model.movement;

public enum PhaseNormalSandMode {
   NORMAL,
   MOVEMENT6,
   CLIMB,
   PEARL,
   MOVEMENT7;

   private static final PhaseNormalSandMode[] movement5 = createValue21();

   private static PhaseNormalSandMode[] createValue21() {
      return new PhaseNormalSandMode[]{NORMAL, MOVEMENT6, CLIMB, PEARL, MOVEMENT7};
   }
}
