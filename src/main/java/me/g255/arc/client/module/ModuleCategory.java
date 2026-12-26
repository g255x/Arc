package me.g255.arc.client.module;

public enum ModuleCategory {
   COMBAT {
      public static boolean y;

      @Override
      public String getDisplayName() {
         return "b";
      }
   },
   MOVEMENT25 {
      public static boolean oldIsFlag;

      @Override
      public String getDisplayName() {
         return "[";
      }
   },
   RENDER {
      @Override
      public String getDisplayName() {
         return "a";
      }
   },
   MOVEMENT {
      @Override
      public String getDisplayName() {
         return "8";
      }
   },
   PLAYER {
      public static boolean otherIsMovement;

      @Override
      public String getDisplayName() {
         return "5";
      }
   },
   EXPLOIT {
      @Override
      public String getDisplayName() {
         return "6";
      }
   },
   CLIENT {
      public static boolean firstIsFlag;

      @Override
      public String getDisplayName() {
         return "7";
      }
   },
   otherMOVEMENT {
      @Override
      public String getDisplayName() {
         return "d";
      }
   };

   private static final ModuleCategory[] movement16 = createMovement6();

   public static ModuleCategory createMovement5(String str) {
      return Enum.valueOf(ModuleCategory.class, str);
   }

   public abstract String getDisplayName();

   private static ModuleCategory[] createMovement6() {
      return new ModuleCategory[]{COMBAT, MOVEMENT25, RENDER, MOVEMENT, PLAYER, EXPLOIT, CLIENT, otherMOVEMENT};
   }
}
