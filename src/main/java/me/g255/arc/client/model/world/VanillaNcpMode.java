package me.g255.arc.client.model.world;

public enum VanillaNcpMode {
   Vanilla,
   prevWORLD,
   currentWORLD;

   private static final VanillaNcpMode[] currentWorld = createWorld();

   private static VanillaNcpMode[] createWorld() {
      return new VanillaNcpMode[]{Vanilla, prevWORLD, currentWORLD};
   }
}
