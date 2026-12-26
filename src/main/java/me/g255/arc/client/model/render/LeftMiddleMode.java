package me.g255.arc.client.model.render;

public enum LeftMiddleMode {
   OFFSET,
   MIDDLE,
   RIGHT,
   LEFT_OFFSET,
   RIGHT_OFFSET;

   private static final LeftMiddleMode[] otherOffset = createOffset2();

   private static LeftMiddleMode[] createOffset2() {
      return new LeftMiddleMode[]{OFFSET, MIDDLE, RIGHT, LEFT_OFFSET, RIGHT_OFFSET};
   }
}
