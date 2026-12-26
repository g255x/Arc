package me.g255.arc.client.model.render;

public enum FullbrightLightGammaMode {
   LIGHT,
   GAMMA,
   POTION;

   private static final FullbrightLightGammaMode[] value32 = createValue6();

   private static FullbrightLightGammaMode[] createValue6() {
      return new FullbrightLightGammaMode[]{LIGHT, GAMMA, POTION};
   }
}
