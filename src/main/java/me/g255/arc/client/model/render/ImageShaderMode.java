package me.g255.arc.client.model.render;

public enum ImageShaderMode {
   Image,
   Shader,
   VANILLA;

   private static final ImageShaderMode[] prevShader = createShader5();

   private static ImageShaderMode[] createShader5() {
      return new ImageShaderMode[]{Image, Shader, VANILLA};
   }
}
