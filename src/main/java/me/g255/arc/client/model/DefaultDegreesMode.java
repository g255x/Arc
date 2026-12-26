package me.g255.arc.client.model;

public enum DefaultDegreesMode {
   DEFAULT,
   DEGREES,
   PERCENT;

   private static final DefaultDegreesMode[] nextValue = createValue31();

   private static DefaultDegreesMode[] createValue31() {
      return new DefaultDegreesMode[]{DEFAULT, DEGREES, PERCENT};
   }
}
