package me.g255.arc.client.model.render;

public enum ShadersDefaultGradientMode {
   DEFAULT {
      @Override
      public int createShader() {
         return 0;
      }
   },
   GRADIENT {
      public static boolean otherIsShader;

      @Override
      public int createShader() {
         return 1;
      }
   },
   MARBLE {
      public static boolean lastIsFlag;

      @Override
      public int createShader() {
         return 2;
      }
   },
   RAINBOW {
      @Override
      public int createShader() {
         return 3;
      }
   };

   private static final ShadersDefaultGradientMode[] lastShader = createShader18();

   public abstract int createShader();

   private static ShadersDefaultGradientMode[] createShader18() {
      return new ShadersDefaultGradientMode[]{DEFAULT, GRADIENT, MARBLE, RAINBOW};
   }
}
