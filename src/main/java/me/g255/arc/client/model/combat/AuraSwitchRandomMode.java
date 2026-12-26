package me.g255.arc.client.model.combat;

public enum AuraSwitchRandomMode {
   Switch,
   Random,
   Multi;

   private static final AuraSwitchRandomMode[] value9 = createValue5();

   private static AuraSwitchRandomMode[] createValue5() {
      return new AuraSwitchRandomMode[]{Switch, Random, Multi};
   }
}
