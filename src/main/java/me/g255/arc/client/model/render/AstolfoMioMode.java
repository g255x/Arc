package me.g255.arc.client.model.render;

import java.awt.Color;
import me.g255.arc.client.model.FrameStyle;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.utils.render.ColorUtils;

public enum AstolfoMioMode {
   Astolfo {
      public static boolean otherIsModule;

      @Override
      public boolean isModule3() {
         return true;
      }

      @Override
      public boolean isColor2() {
         return true;
      }

      @Override
      public boolean isColor3() {
         return true;
      }

      @Override
      public FadeButtonMode createColor3() {
         return FadeButtonMode.UNIDENTIFIEDOPTION3;
      }

      @Override
      public boolean isColor4() {
         return false;
      }

      @Override
      public Color createColor() {
         return UI.setting28;
      }

      @Override
      public Color createColor2() {
         return UI.setting29;
      }

      @Override
      public boolean isColor() {
         return false;
      }
   },
   targetCOLOR {
      @Override
      public boolean isModule3() {
         return false;
      }

      @Override
      public boolean isColor2() {
         return false;
      }

      @Override
      public boolean isColor3() {
         return false;
      }

      @Override
      public FadeButtonMode createColor3() {
         return FadeButtonMode.UNIDENTIFIEDOPTION3;
      }

      @Override
      public boolean isColor4() {
         return false;
      }

      @Override
      public Color createColor() {
         return colorFromInt(ColorUtils.createColor43(UI.INSTANCE.getColor20(0.0), 60));
      }

      @Override
      public Color createColor2() {
         return colorFromInt(ColorUtils.createColor43(UI.INSTANCE.getColor20(0.0), 180));
      }

      @Override
      public boolean isColor() {
         return false;
      }

      private static Color colorFromInt(int color93) {
         return new Color(color93, true);
      }
   },
   Custom {
      @Override
      public boolean isModule3() {
         return (Boolean)UI.INSTANCE.outline.getValue();
      }

      @Override
      public boolean isColor2() {
         return (Boolean)UI.INSTANCE.module27.getValue();
      }

      @Override
      public boolean isColor3() {
         return (Boolean)UI.INSTANCE.moduleButton.getValue();
      }

      @Override
      public FadeButtonMode createColor3() {
         return (FadeButtonMode)UI.INSTANCE.fadeButton.getValue();
      }

      @Override
      public boolean isColor4() {
         return (Boolean)UI.INSTANCE.interval.getValue();
      }

      @Override
      public Color createColor() {
         return (Color)UI.INSTANCE.backGround.getValue();
      }

      @Override
      public Color createColor2() {
         return (Color)UI.INSTANCE.frame.getValue();
      }

      @Override
      public boolean isColor() {
         boolean firstIsColor;
         if (UI.INSTANCE.frameStyle.getValue() == FrameStyle.UNIDENTIFIEDOPTION4) {
            firstIsColor = true;
         } else {
            firstIsColor = false;
         }

         return firstIsColor;
      }
   };

   private static final AstolfoMioMode[] value27 = createColor12();

   public abstract boolean isModule3();

   public abstract boolean isColor2();

   public abstract boolean isColor3();

   public abstract FadeButtonMode createColor3();

   public abstract boolean isColor4();

   public abstract Color createColor();

   public abstract Color createColor2();

   public abstract boolean isColor();

   private static AstolfoMioMode[] createColor12() {
      return new AstolfoMioMode[]{Astolfo, targetCOLOR, Custom};
   }
}
