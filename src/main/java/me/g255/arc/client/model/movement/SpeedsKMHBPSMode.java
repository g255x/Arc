package me.g255.arc.client.model.movement;

public enum SpeedsKMHBPSMode {
   K_M_H,
   B_P_S;

   private static final SpeedsKMHBPSMode[] nextSpeed = createSpeed2();

   private static SpeedsKMHBPSMode[] createSpeed2() {
      return new SpeedsKMHBPSMode[]{K_M_H, B_P_S};
   }
}
