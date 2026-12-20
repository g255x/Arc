package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.render.LinesTrianglesMode;
import me.g255.arc.client.model.render.UnidentifiedOption;
import me.g255.arc.client.render.ColorManager;

public class UnidentifiedHelper16 extends Vec3dGameRendererHelper {
   private final ColorManager colorManager;

   public UnidentifiedHelper16(ColorManager colorManager2, LinesTrianglesMode linesTrianglesMode, UnidentifiedOption... value) {
      super(linesTrianglesMode, value);
      this.colorManager = colorManager2;
   }

   @Override
   protected void pL() {
      this.colorManager.ajB();
   }
}
