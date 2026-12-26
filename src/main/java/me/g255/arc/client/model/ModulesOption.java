package me.g255.arc.client.model;

public enum ModulesOption {
   LENGTH,
   ALPHABETICAL;

   private static final ModulesOption[] otherIndex = createIndex5();

   private static ModulesOption[] createIndex5() {
      return new ModulesOption[]{LENGTH, ALPHABETICAL};
   }
}
