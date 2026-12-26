package me.g255.arc.client.model.render;

public enum TopMiddleMode {
   otherOFFSET,
   MIDDLE,
   BOTTOM,
   TOP_OFFSET,
   BOTTOM_OFFSET;

   private static final TopMiddleMode[] nextOffset = createOffset();

   private static TopMiddleMode[] createOffset() {
      return new TopMiddleMode[]{otherOFFSET, MIDDLE, BOTTOM, TOP_OFFSET, BOTTOM_OFFSET};
   }
}
