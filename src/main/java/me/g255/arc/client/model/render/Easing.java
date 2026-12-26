package me.g255.arc.client.model.render;

public enum Easing {
   LINEAR {
      @Override
      public double ease(double amount35) {
         return amount35;
      }
   },
   SINE_IN {
      public static boolean isFlag64;

      @Override
      public double ease(double amount36) {
         return 1.0 - Math.cos(amount36 * Math.PI / 2.0);
      }
   },
   SINE_OUT {
      @Override
      public double ease(double amount37) {
         return Math.sin(amount37 * Math.PI / 2.0);
      }
   },
   SINE_IN_OUT {
      @Override
      public double ease(double amount38) {
         return -(Math.cos(Math.PI * amount38) - 1.0) / 2.0;
      }
   },
   CUBIC_IN {
      @Override
      public double ease(double amount39) {
         return Math.pow(amount39, 3.0);
      }
   },
   CUBIC_OUT {
      public static boolean otherIsFlag;

      @Override
      public double ease(double amount40) {
         return 1.0 - Math.pow(1.0 - amount40, 3.0);
      }
   },
   CUBIC_IN_OUT {
      public static boolean tempIsFlag;

      @Override
      public double ease(double amount41) {
         double amount42;
         if (amount41 < 0.5) {
            amount42 = 4.0 * Math.pow(amount41, 3.0);
         } else {
            amount42 = 1.0 - Math.pow(-2.0 * amount41 + 2.0, 3.0) / 2.0;
         }

         return amount42;
      }
   },
   QUAD_IN {
      @Override
      public double ease(double amount43) {
         return Math.pow(amount43, 2.0);
      }
   },
   QUAD_OUT {
      public static boolean isFlag65;

      @Override
      public double ease(double amount44) {
         return 1.0 - (1.0 - amount44) * (1.0 - amount44);
      }
   },
   QUAD_IN_OUT {
      public static boolean prevIsFlag;

      @Override
      public double ease(double amount45) {
         double amount46;
         if (amount45 < 0.5) {
            amount46 = 8.0 * Math.pow(amount45, 4.0);
         } else {
            amount46 = 1.0 - Math.pow(-2.0 * amount45 + 2.0, 4.0) / 2.0;
         }

         return amount46;
      }
   },
   QUART_IN {
      public static boolean currentIsFlag;

      @Override
      public double ease(double amount47) {
         return Math.pow(amount47, 4.0);
      }
   },
   QUART_OUT {
      public static boolean isFlag62;

      @Override
      public double ease(double amount48) {
         return 1.0 - Math.pow(1.0 - amount48, 4.0);
      }
   },
   QUART_IN_OUT {
      public static boolean nextIsFlag;

      @Override
      public double ease(double amount49) {
         double amount50;
         if (amount49 < 0.5) {
            amount50 = 8.0 * Math.pow(amount49, 4.0);
         } else {
            amount50 = 1.0 - Math.pow(-2.0 * amount49 + 2.0, 4.0) / 2.0;
         }

         return amount50;
      }
   },
   QUINT_IN {
      @Override
      public double ease(double amount51) {
         return Math.pow(amount51, 5.0);
      }
   },
   QUINT_OUT {
      @Override
      public double ease(double amount52) {
         return 1.0 - Math.pow(1.0 - amount52, 5.0);
      }
   },
   QUINT_IN_OUT {
      public static boolean isFlag63;

      @Override
      public double ease(double amount53) {
         double amount54;
         if (amount53 < 0.5) {
            amount54 = 16.0 * Math.pow(amount53, 5.0);
         } else {
            amount54 = 1.0 - Math.pow(-2.0 * amount53 + 2.0, 5.0) / 2.0;
         }

         return amount54;
      }
   },
   CIRC_IN {
      @Override
      public double ease(double distance20) {
         return 1.0 - Math.sqrt(1.0 - Math.pow(distance20, 2.0));
      }
   },
   CIRC_OUT {
      public static boolean z;

      @Override
      public double ease(double distance21) {
         return Math.sqrt(1.0 - Math.pow(distance21 - 1.0, 2.0));
      }
   },
   CIRC_IN_OUT {
      public static boolean isFlag66;

      @Override
      public double ease(double distance22) {
         double distance23;
         if (distance22 < 0.5) {
            distance23 = (1.0 - Math.sqrt(1.0 - Math.pow(2.0 * distance22, 2.0))) / 2.0;
         } else {
            distance23 = (Math.sqrt(1.0 - Math.pow(-2.0 * distance22 + 2.0, 2.0)) + 1.0) / 2.0;
         }

         return distance23;
      }
   },
   EXPO_IN_OUT {
      @Override
      public double ease(double distance24) {
         double distance25;
         if (distance24 == 0.0) {
            distance25 = 0.0;
         } else if (distance24 == 1.0) {
            distance25 = 1.0;
         } else if (distance24 < 0.5) {
            distance25 = Math.pow(2.0, 20.0 * distance24 - 10.0) / 2.0;
         } else {
            distance25 = (2.0 - Math.pow(2.0, -20.0 * distance24 + 10.0)) / 2.0;
         }

         return distance25;
      }
   },
   ELASTIC_IN {
      public static boolean targetIsFlag;

      @Override
      public double ease(double amount55) {
         double amount56;
         if (amount55 == 0.0) {
            amount56 = 0.0;
         } else if (amount55 == 1.0) {
            amount56 = 1.0;
         } else {
            amount56 = -Math.pow(2.0, 10.0 * amount55 - 10.0) * Math.sin((amount55 * 10.0 - 10.75) * (Math.PI * 2.0 / 3.0));
         }

         return amount56;
      }
   },
   ELASTIC_OUT {
      @Override
      public double ease(double amount57) {
         double amount58;
         if (amount57 == 0.0) {
            amount58 = 0.0;
         } else if (amount57 == 1.0) {
            amount58 = 1.0;
         } else {
            amount58 = Math.pow(2.0, -10.0 * amount57) * Math.sin((amount57 * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) + 1.0;
         }

         return amount58;
      }
   },
   ELASTIC_IN_OUT {
      @Override
      public double ease(double amount59) {
         double amount60 = Math.sin((20.0 * amount59 - 11.125) * (Math.PI * 4.0 / 9.0));
         double amount61;
         if (amount59 == 0.0) {
            amount61 = 0.0;
         } else if (amount59 == 1.0) {
            amount61 = 1.0;
         } else if (amount59 < 0.5) {
            amount61 = -(Math.pow(2.0, 20.0 * amount59 - 10.0) * amount60) / 2.0;
         } else {
            amount61 = Math.pow(2.0, -20.0 * amount59 + 10.0) * amount60 / 2.0 + 1.0;
         }

         return amount61;
      }
   },
   BACK_IN {
      @Override
      public double ease(double amount62) {
         return 2.70158 * Math.pow(amount62, 3.0) - 1.70158 * amount62 * amount62;
      }
   },
   BACK_OUT {
      @Override
      public double ease(double amount63) {
         double amount64 = 1.70158 + 1.0;
         return 1.0 + amount64 * Math.pow(amount63 - 1.0, 3.0) + 1.70158 * Math.pow(amount63 - 1.0, 2.0);
      }
   },
   BACK_IN_OUT {
      @Override
      public double ease(double amount65) {
         double amount66;
         if (amount65 < 0.5) {
            amount66 = Math.pow(2.0 * amount65, 2.0) * (7.189819 * amount65 - 2.5949095) / 2.0;
         } else {
            amount66 = (Math.pow(2.0 * amount65 - 2.0, 2.0) * (3.5949095 * (amount65 * 2.0 - 2.0) + 2.5949095) + 2.0) / 2.0;
         }

         return amount66;
      }
   },
   BOUNCE_IN {
      @Override
      public double ease(double amount67) {
         return 1.0 - Easing.getAmount18(1.0 - amount67);
      }
   },
   BOUNCE_OUT {
      @Override
      public double ease(double amount68) {
         return Easing.getAmount18(amount68);
      }
   },
   BOUNCE_IN_OUT {
      @Override
      public double ease(double amount69) {
         double amount70;
         if (amount69 < 0.5) {
            amount70 = (1.0 - Easing.getAmount18(1.0 - 2.0 * amount69)) / 2.0;
         } else {
            amount70 = (1.0 + Easing.getAmount18(2.0 * amount69 - 1.0)) / 2.0;
         }

         return amount70;
      }
   };

   private static final Easing[] value30 = createValue26();

   static double getAmount18(double amount71) {
      if (amount71 < 1.0 / 2.75) {
         return 7.5625 * amount71 * amount71;
      } else if (amount71 < 2.0 / 2.75) {
         double amount72;
         return 7.5625 * (amount72 = amount71 - 1.5 / 2.75) * amount72 + 0.75;
      } else {
         double amount73;
         double amount74;
         return amount71 < 2.5 / 2.75 ? 7.5625 * (amount73 = amount71 - 2.25 / 2.75) * amount73 + 0.9375 : 7.5625 * (amount74 = amount71 - 2.625 / 2.75) * amount74 + 0.984375;
      }
   }

   public abstract double ease(double amount75);

   private static Easing[] createValue26() {
      return new Easing[]{
         LINEAR,
         SINE_IN,
         SINE_OUT,
         SINE_IN_OUT,
         CUBIC_IN,
         CUBIC_OUT,
         CUBIC_IN_OUT,
         QUAD_IN,
         QUAD_OUT,
         QUAD_IN_OUT,
         QUART_IN,
         QUART_OUT,
         QUART_IN_OUT,
         QUINT_IN,
         QUINT_OUT,
         QUINT_IN_OUT,
         CIRC_IN,
         CIRC_OUT,
         CIRC_IN_OUT,
         EXPO_IN_OUT,
         ELASTIC_IN,
         ELASTIC_OUT,
         ELASTIC_IN_OUT,
         BACK_IN,
         BACK_OUT,
         BACK_IN_OUT,
         BOUNCE_IN,
         BOUNCE_OUT,
         BOUNCE_IN_OUT
      };
   }
}
