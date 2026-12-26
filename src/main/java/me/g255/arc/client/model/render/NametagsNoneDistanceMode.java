package me.g255.arc.client.model.render;

public enum NametagsNoneDistanceMode {
   DISTANCE(false, false),
   Distance(false, true),
   Count(true, false),
   otherDISTANCE(true, true);

   private final boolean otherIsDistance;
   private final boolean nextIsDistance;
   private static final NametagsNoneDistanceMode[] otherDistance = createDistance5();

   NametagsNoneDistanceMode(boolean lastIsDistance, boolean firstIsDistance) {
      this.otherIsDistance = lastIsDistance;
      this.nextIsDistance = firstIsDistance;
   }

   public boolean isDistance14() {
      return this.otherIsDistance;
   }

   public boolean isDistance15() {
      return this.nextIsDistance;
   }

   private static NametagsNoneDistanceMode[] createDistance5() {
      return new NametagsNoneDistanceMode[]{DISTANCE, Distance, Count, otherDISTANCE};
   }
}
