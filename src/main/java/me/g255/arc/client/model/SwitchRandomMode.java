package me.g255.arc.client.model;

public enum SwitchRandomMode {
   Switch,
   Random,
   Multi;

   private static final SwitchRandomMode[] firstValue = createValue25();

   private static SwitchRandomMode[] createValue25() {
      return new SwitchRandomMode[]{Switch, Random, Multi};
   }
}
