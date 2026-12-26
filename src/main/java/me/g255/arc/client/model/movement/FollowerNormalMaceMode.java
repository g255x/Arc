package me.g255.arc.client.model.movement;

public enum FollowerNormalMaceMode {
   Normal,
   oldMOVEMENT;

   private static final FollowerNormalMaceMode[] movement2 = createMovement10();

   private static FollowerNormalMaceMode[] createMovement10() {
      return new FollowerNormalMaceMode[]{Normal, oldMOVEMENT};
   }
}
