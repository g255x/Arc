package me.g255.arc.client.model.render;

public enum SliderFadeMode {
   SLIDER,
   SLIDERFADEMODE,
   otherSLIDERFADEMODE;

   private static final SliderFadeMode[] value45 = createValue19();

   public boolean isFlag24() {
      boolean isFlag96;
      if (this != otherSLIDERFADEMODE) {
         isFlag96 = true;
      } else {
         isFlag96 = false;
      }

      return isFlag96;
   }

   public boolean isFlag25() {
      boolean isFlag97;
      if (this == SLIDER) {
         isFlag97 = true;
      } else {
         isFlag97 = false;
      }

      return isFlag97;
   }

   public boolean isFlag26() {
      boolean isFlag98;
      if (this == SLIDERFADEMODE) {
         isFlag98 = true;
      } else {
         isFlag98 = false;
      }

      return isFlag98;
   }

   private static SliderFadeMode[] createValue19() {
      return new SliderFadeMode[]{SLIDER, SLIDERFADEMODE, otherSLIDERFADEMODE};
   }
}
