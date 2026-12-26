package me.g255.arc.client.model.render;

public enum ShapeMode {
   Lines,
   Sides,
   SIDE,
   otherSIDE;

   private static final ShapeMode[] otherSide = createSide();

   public boolean isSide() {
      return this == Lines || this == SIDE;
   }

   public boolean isSide2() {
      return this == Sides || this == SIDE;
   }

   private static ShapeMode[] createSide() {
      return new ShapeMode[]{Lines, Sides, SIDE, otherSIDE};
   }
}
