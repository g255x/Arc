package me.g255.arc.client.model.network;

public enum DisablerNewDisablerMode {
   Disabler,
   NewDisabler,
   Strict,
   DISABLERNEWDISABLERMODE,
   otherDISABLERNEWDISABLERMODE;

   private static final DisablerNewDisablerMode[] value24 = createValue8();

   public boolean isFlag17() {
      boolean isFlag92;
      if (this != Strict && this != DISABLERNEWDISABLERMODE && this != NewDisabler) {
         isFlag92 = false;
      } else {
         isFlag92 = true;
      }

      return isFlag92;
   }

   public boolean isFlag18() {
      boolean isFlag93;
      if (this != Strict && this != DISABLERNEWDISABLERMODE) {
         isFlag93 = false;
      } else {
         isFlag93 = true;
      }

      return isFlag93;
   }

   private static DisablerNewDisablerMode[] createValue8() {
      return new DisablerNewDisablerMode[]{Disabler, NewDisabler, Strict, DISABLERNEWDISABLERMODE, otherDISABLERNEWDISABLERMODE};
   }
}
