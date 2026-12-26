package me.g255.arc.client.model.movement;

public enum LongJumpNormalGlideMode {
   NORMAL,
   GLIDE;

   private static final LongJumpNormalGlideMode[] otherJump = createJump();

   private static LongJumpNormalGlideMode[] createJump() {
      return new LongJumpNormalGlideMode[]{NORMAL, GLIDE};
   }
}
