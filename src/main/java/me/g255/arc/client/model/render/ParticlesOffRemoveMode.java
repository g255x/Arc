package me.g255.arc.client.model.render;

public enum ParticlesOffRemoveMode {
   prevCOLOR,
   REMOVE,
   COLOR;

   private static final ParticlesOffRemoveMode[] lastColor = createColor58();

   private static ParticlesOffRemoveMode[] createColor58() {
      return new ParticlesOffRemoveMode[]{prevCOLOR, REMOVE, COLOR};
   }
}
