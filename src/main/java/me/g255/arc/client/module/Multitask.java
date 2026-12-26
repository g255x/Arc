package me.g255.arc.client.module;

import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;

public class Multitask extends Module5 {
   public Setting breakSetting = this.registerSetting(new BooleanSetting("Multitask", "Allows actions while using items", false));

   public Multitask(String str, String setting599, ModuleCategory moduleCategory) {
      super(str, setting599, moduleCategory);
   }

   public Multitask(String str, String setting600, ModuleCategory moduleCategory, int setting601) {
      super(str, setting600, moduleCategory, setting601);
   }

   public PlayerEntity createSetting45(short setting602, long setting603, double setting604) {
      label79: {
         label70:
         if (setting602 >= 0) {
            if (setting602 < 0 || setting602 < 0) {
               break label79;
            }

            Stream entity77 = client.world.getPlayers().stream();
            Predicate predicate = new Predicate() {
               @Override
               public boolean test(Object entity78) {
                  return Multitask.isDistance8((AbstractClientPlayerEntity)entity78);
               }
            };
            entity77 = entity77.filter(predicate);
            final double entity79 = setting604;
            Predicate predicate2 = new Predicate() {
               @Override
               public boolean test(Object entity80) {
                  return Multitask.isFriend5(entity79, (AbstractClientPlayerEntity)entity80);
               }
            };
            Stream stream2 = entity77;
            if (setting603 >= 0L) {
               if (setting602 < 0) {
                  break label70;
               }

               if (setting602 < 0 || setting602 < 0) {
                  break label79;
               }

               entity77 = stream2.filter(predicate2);
               predicate2 = new Predicate() {
                  @Override
                  public boolean test(Object entity81) {
                     return Multitask.isFriend4((AbstractClientPlayerEntity)entity81);
                  }
               };
               stream2 = entity77;
               if (setting602 < 0) {
                  break label70;
               }

               if (setting602 < 0 || setting602 < 0) {
                  break label79;
               }

               entity77 = stream2.filter(predicate2);
               ToDoubleFunction toDoubleFunction = new ToDoubleFunction() {
                  @Override
                  public double applyAsDouble(Object entity82) {
                     return Multitask.computeFriend3((AbstractClientPlayerEntity)entity82);
                  }
               };
               stream2 = entity77;
               if (setting602 < 0) {
                  while (true) {
                     if (setting602 >= 0) {
                        break label79;
                     }
                  }
               }

               if (setting602 < 0) {
                  break label79;
               }

               entity77 = stream2;
               Comparator comparator = Comparator.comparingDouble(toDoubleFunction);
               PlayerEntity entity83 = (PlayerEntity)entity77.min(comparator).orElse(null);
               if (setting602 >= 0) {
                  if (setting602 >= 0) {
                     if (setting602 >= 0 && setting602 >= 0) {
                        return entity83;
                     }
                     break label79;
                  }
                  break label70;
               }
            }

            if (setting602 >= 0) {
               return null;
            }
         }

         while (setting602 < 0) {
         }

         if (setting602 >= 0) {
         }
      }

      while (setting602 < 0) {
      }

      return null;
   }

   public PlayerEntity createEntity2(Predicate predicate, double entity84) {
      Stream entity85 = client.world.getPlayers().stream();
      Predicate predicate2 = new Predicate() {
         @Override
         public boolean test(Object predicate) {
            return Multitask.isDistance7((AbstractClientPlayerEntity)predicate);
         }
      };
      entity85 = entity85.filter(predicate2).filter(predicate);
      final double entity86 = entity84;
      Predicate predicate3 = new Predicate() {
         @Override
         public boolean test(Object predicate) {
            return Multitask.isFriend3(entity86, (AbstractClientPlayerEntity)predicate);
         }
      };
      entity85 = entity85.filter(predicate3);
      predicate3 = new Predicate() {
         @Override
         public boolean test(Object predicate) {
            return Multitask.isFriend2((AbstractClientPlayerEntity)predicate);
         }
      };
      entity85 = entity85.filter(predicate3);
      ToDoubleFunction toDoubleFunction = new ToDoubleFunction() {
         @Override
         public double applyAsDouble(Object predicate) {
            return Multitask.computeFriend2((AbstractClientPlayerEntity)predicate);
         }
      };
      entity85 = entity85;
      Comparator comparator = Comparator.comparingDouble(toDoubleFunction);
      return (PlayerEntity)entity85.min(comparator).orElse(null);
   }

   public boolean isDistance6() {
      return this.isFriend(false);
   }

   public boolean isFriend(boolean isFriend18) {
      return isFriend18 && client.player.getActiveHand() != Hand.MAIN_HAND ? false : client.player.isUsingItem();
   }

   static double computeFriend2(AbstractClientPlayerEntity friend71) {
      return client.player.squaredDistanceTo((Entity)friend71);
   }

   static boolean isFriend2(AbstractClientPlayerEntity friend72) {
      boolean isFriend19;
      if (!Managers.friendManager.isColor20(friend72.getName().getString())) {
         isFriend19 = true;
      } else {
         isFriend19 = false;
      }

      return isFriend19;
   }

   static boolean isFriend3(double friend73, AbstractClientPlayerEntity friend74) {
      boolean isFriend20;
      if (client.player.squaredDistanceTo((Entity)friend74) <= friend73 * friend73) {
         isFriend20 = true;
      } else {
         isFriend20 = false;
      }

      return isFriend20;
   }

   static boolean isDistance7(AbstractClientPlayerEntity distance119) {
      boolean isDistance22;
      if (!(distance119 instanceof ClientPlayerEntity) && !distance119.isSpectator()) {
         isDistance22 = true;
      } else {
         isDistance22 = false;
      }

      return isDistance22;
   }

   static double computeFriend3(AbstractClientPlayerEntity friend75) {
      return client.player.squaredDistanceTo((Entity)friend75);
   }

   static boolean isFriend4(AbstractClientPlayerEntity friend76) {
      boolean isFriend21;
      if (!Managers.friendManager.isColor20(friend76.getName().getString())) {
         isFriend21 = true;
      } else {
         isFriend21 = false;
      }

      return isFriend21;
   }

   static boolean isFriend5(double friend77, AbstractClientPlayerEntity friend78) {
      boolean isFriend22;
      if (client.player.squaredDistanceTo((Entity)friend78) <= friend77 * friend77) {
         isFriend22 = true;
      } else {
         isFriend22 = false;
      }

      return isFriend22;
   }

   static boolean isDistance8(AbstractClientPlayerEntity distance120) {
      boolean isDistance23;
      if (!(distance120 instanceof ClientPlayerEntity) && !distance120.isSpectator()) {
         isDistance23 = true;
      } else {
         isDistance23 = false;
      }

      return isDistance23;
   }
}
