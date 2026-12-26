package me.g255.arc.client.model.render;

public enum RgbRgbaMode {
   currentCOLOR,
   lastCOLOR,
   firstCOLOR;

   private static final RgbRgbaMode[] firstColor = createColor28();

   public int createColor27() {
      return switch (this) {
         case currentCOLOR -> 6403;
         case lastCOLOR -> 6407;
         case firstCOLOR -> 6408;
      };
   }

   private static RgbRgbaMode[] createColor28() {
      return new RgbRgbaMode[]{currentCOLOR, lastCOLOR, firstCOLOR};
   }

   private static MatchException createColor4() {
      return new MatchException(null, null);
   }
}
