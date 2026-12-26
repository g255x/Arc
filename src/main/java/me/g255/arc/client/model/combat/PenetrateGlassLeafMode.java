package me.g255.arc.client.model.combat;

public enum PenetrateGlassLeafMode {
   Glass,
   ANCHOR,
   otherANCHOR,
   Anchor;

   private static final PenetrateGlassLeafMode[] otherAnchor = createAnchor2();

   private static PenetrateGlassLeafMode[] createAnchor2() {
      return new PenetrateGlassLeafMode[]{Glass, ANCHOR, otherANCHOR, Anchor};
   }
}
