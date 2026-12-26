package me.g255.arc.client.model.render;

import me.g255.arc.client.module.render.Shaders;

public enum ShadersCustomBloomMode {
   Custom {
      @Override
      public boolean isModule() {
         return true;
      }

      @Override
      public boolean isModule2() {
         return (Boolean)Shaders.createShader19().fastOutline.getValue();
      }

      @Override
      public int getShader2() {
         return (Integer)Shaders.createShader19().quality.getValue();
      }

      @Override
      public int createShader2() {
         return (Integer)Shaders.createShader19().steps.getValue();
      }

      @Override
      public boolean isShader() {
         return (Boolean)Shaders.createShader19().module127.getValue();
      }

      @Override
      public boolean isShader2() {
         return (Boolean)Shaders.createShader19().inner.getValue();
      }

      @Override
      public float createShader3() {
         return (Float)Shaders.createShader19().glowFactor.getValue();
      }

      @Override
      public float createShader4() {
         return (Float)Shaders.createShader19().width.getValue();
      }
   },
   Bloom {
      @Override
      public boolean isModule() {
         return true;
      }

      @Override
      public boolean isModule2() {
         return true;
      }

      @Override
      public int getShader2() {
         return 8;
      }

      @Override
      public int createShader2() {
         return 4;
      }

      @Override
      public boolean isShader() {
         return true;
      }

      @Override
      public boolean isShader2() {
         return true;
      }

      @Override
      public float createShader3() {
         return 0.35F;
      }

      @Override
      public float createShader4() {
         return 4.0F;
      }
   },
   Default {
      @Override
      public boolean isModule() {
         return true;
      }

      @Override
      public boolean isModule2() {
         return true;
      }

      @Override
      public int getShader2() {
         return 10;
      }

      @Override
      public int createShader2() {
         return 2;
      }

      @Override
      public boolean isShader() {
         return false;
      }

      @Override
      public boolean isShader2() {
         return false;
      }

      @Override
      public float createShader3() {
         return 0.0F;
      }

      @Override
      public float createShader4() {
         return 0.8F;
      }
   },
   SHADER {
      public static boolean newIsFlag;

      @Override
      public boolean isModule() {
         return false;
      }

      @Override
      public boolean isModule2() {
         return false;
      }

      @Override
      public int getShader2() {
         return 0;
      }

      @Override
      public int createShader2() {
         return 0;
      }

      @Override
      public boolean isShader() {
         return false;
      }

      @Override
      public boolean isShader2() {
         return false;
      }

      @Override
      public float createShader3() {
         return 0.0F;
      }

      @Override
      public float createShader4() {
         return 0.0F;
      }
   };

   private static final ShadersCustomBloomMode[] currentShader = createShader24();

   public abstract boolean isModule();

   public abstract boolean isModule2();

   public abstract int getShader2();

   public abstract int createShader2();

   public abstract boolean isShader();

   public abstract boolean isShader2();

   public abstract float createShader3();

   public abstract float createShader4();

   private static ShadersCustomBloomMode[] createShader24() {
      return new ShadersCustomBloomMode[]{Custom, Bloom, Default, SHADER};
   }
}
