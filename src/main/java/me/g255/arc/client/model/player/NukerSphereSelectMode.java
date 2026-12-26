package me.g255.arc.client.model.player;

public enum NukerSphereSelectMode {
   SPHERE,
   SELECT;

   private static final NukerSphereSelectMode[] lastPlayer = createPlayer3();

   private static NukerSphereSelectMode[] createPlayer3() {
      return new NukerSphereSelectMode[]{SPHERE, SELECT};
   }
}
