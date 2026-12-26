package me.g255.arc.client.model.render;

public enum LinesTrianglesMode {
   Lines(2),
   Triangles(3);

   public final int value37;
   private static final LinesTrianglesMode[] value38 = createValue56();

   LinesTrianglesMode(int value89) {
      this.value37 = value89;
   }

   public int createValue55() {
      return this == Lines ? 1 : 4;
   }

   private static LinesTrianglesMode[] createValue56() {
      return new LinesTrianglesMode[]{Lines, Triangles};
   }
}
