package me.g255.arc.client.model.render;

public enum TargetESPGhostTapeMode {
   Ghost,
   otherTARGET,
   Jello,
   nextTARGET;

   private static final TargetESPGhostTapeMode[] currentTarget = createTarget14();

   private static TargetESPGhostTapeMode[] createTarget14() {
      return new TargetESPGhostTapeMode[]{Ghost, otherTARGET, Jello, nextTARGET};
   }
}
