package me.g255.arc.client.utils.render;

import me.g255.arc.client.render.ColorManager;

public class ColorManagerHolder {
   public static ColorManager colorManager;
   public static ColorManager colorManager2;
   public static ColorManager colorManager3;

   private ColorManagerHolder() {
   }

   public static void createColor36() {
      colorManager = new ColorManager("pos_color.vert", "pos_color.frag");
      colorManager2 = new ColorManager("pos_tex_color.vert", "pos_tex_color.frag");
      colorManager3 = new ColorManager("text.vert", "text.frag");
   }
}
