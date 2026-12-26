package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.render.LinesTrianglesMode;
import me.g255.arc.client.model.render.ShaderUniformType;
import me.g255.arc.client.render.ColorManager;

public class ColorManagerRenderHook extends Vec3dGameRendererHelper {
   private final ColorManager colorManager;

   public ColorManagerRenderHook(ColorManager colorManager2, LinesTrianglesMode linesTrianglesMode, ShaderUniformType... value) {
      super(linesTrianglesMode, value);
      this.colorManager = colorManager2;
   }

   @Override
   protected void getColor2() {
      this.colorManager.createShader21();
   }
}
