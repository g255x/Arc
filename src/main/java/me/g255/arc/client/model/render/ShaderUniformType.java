package me.g255.arc.client.model.render;

public enum ShaderUniformType {
   Float(1, 4, false),
   tempCOLOR(2, 4, false),
   newCOLOR(3, 4, false),
   Color(4, 1, true);

   public final int tempColor;
   public final int newColor;
   public final boolean otherIsColor;
   private static final ShaderUniformType[] oldColor = createColor10();

   ShaderUniformType(int color94, int color95, boolean tempIsColor) {
      this.tempColor = color94;
      this.newColor = color94 * color95;
      this.otherIsColor = tempIsColor;
   }

   public int getColor3() {
      short color96;
      if (this == Color) {
         color96 = 5121;
      } else {
         color96 = 5126;
      }

      return color96;
   }

   private static ShaderUniformType[] createColor10() {
      return new ShaderUniformType[]{Float, tempCOLOR, newCOLOR, Color};
   }
}
