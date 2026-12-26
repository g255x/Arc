package me.g255.arc.client.model.player;

public enum FreecamPlayerCameraMode {
   PLAYER,
   CAMERA;

   private static final FreecamPlayerCameraMode[] prevPlayer = createPlayer();

   private static FreecamPlayerCameraMode[] createPlayer() {
      return new FreecamPlayerCameraMode[]{PLAYER, CAMERA};
   }
}
