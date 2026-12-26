package me.g255.arc.client.model.world;

public enum AllBlastMode {
   otherWORLD,
   BLAST,
   nextWORLD;

   private static final AllBlastMode[] nextWorld = createWorld3();

   private static AllBlastMode[] createWorld3() {
      return new AllBlastMode[]{otherWORLD, BLAST, nextWORLD};
   }
}
