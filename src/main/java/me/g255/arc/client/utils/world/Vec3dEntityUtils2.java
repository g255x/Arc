package me.g255.arc.client.utils.world;

import java.util.function.Predicate;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import me.g255.arc.client.Mc;
import me.g255.arc.client.utils.player.RotationUtils;

public final class Vec3dEntityUtils2 {
   public static HitResult createYaw5(double yaw148, Vec3d vec, float[] yaw149) {
      Camera camera = Mc.client.gameRenderer.getCamera();
      Vec3d yaw150 = RotationUtils.createVector30(yaw149[1], yaw149[0]);
      double yaw151 = yaw150.x * yaw148;
      double yaw152 = yaw150.y * yaw148;
      double yaw153 = yaw150.z * yaw148;
      double yaw154 = yaw152;
      double yaw155 = yaw151;
      Vec3d yaw156 = vec.add(yaw155, yaw154, yaw153);
      Box yaw157 = new Box(vec, vec);
      Vec3d yaw158 = yaw150.multiply(yaw148);
      Box box = yaw157.stretch(yaw158).expand(1.0, 1.0, 1.0);
      Entity yaw159 = camera.getFocusedEntity();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object vector312) {
            return Vec3dEntityUtils2.isEntity4((Entity)vector312);
         }
      };
      double yaw160 = yaw148 * yaw148;
      Predicate predicate2 = predicate;
      return ProjectileUtil.raycast(yaw159, vec, yaw156, box, predicate2, yaw160);
   }

   public static HitResult computeYaw3(double yaw161) {
      Camera camera = Mc.client.gameRenderer.getCamera();
      Vec3d vec = camera.getPos();
      Vec3d yaw162 = RotationUtils.createVector30(camera.getPitch(), camera.getYaw());
      Vec3d yaw163 = vec;
      double yaw164 = yaw162.x * yaw161;
      double yaw165 = yaw162.y * yaw161;
      double yaw166 = yaw162.z * yaw161;
      double yaw167 = yaw165;
      double yaw168 = yaw164;
      Vec3d yaw169 = yaw163.add(yaw168, yaw167, yaw166);
      Box box = camera.getFocusedEntity().getBoundingBox();
      Vec3d yaw170 = yaw162.multiply(yaw161);
      Box yaw171 = box.stretch(yaw170).expand(1.0, 1.0, 1.0);
      Entity vector313 = camera.getFocusedEntity();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object vector314) {
            return Vec3dEntityUtils2.isEntity3((Entity)vector314);
         }
      };
      double vector315 = yaw161 * yaw161;
      Predicate predicate2 = predicate;
      return ProjectileUtil.raycast(vector313, vec, yaw169, yaw171, predicate2, vector315);
   }

   public static HitResult computeVector6(int vector316, short vector317, double vector318, float[] vector319) {
      while (vector317 > 0) {
         if (vector316 >= 0) {
            if (vector317 > 0) {
               double vector320 = Mc.client.player.getStandingEyeHeight();
               if (vector316 < 0 && vector317 > 0) {
                  return null;
               }

               while (vector317 <= 0) {
                  if (vector317 > 0) {
                     return null;
                  }
               }

               if (vector317 >= 0) {
                  label100:
                  while (vector316 >= 0) {
                     if (vector317 > 0) {
                        Vec3d vec = new Vec3d(Mc.client.player.getX(), Mc.client.player.getY() + vector320, Mc.client.player.getZ());

                        while (vector317 <= 0) {
                           if (vector317 > 0) {
                              return null;
                           }
                        }

                        while (vector316 >= 0) {
                           if (vector317 > 0) {
                              return createYaw4(vector318, vec, vector319);
                           }

                           if (vector316 < 0) {
                              break label100;
                           }

                           if (vector317 > 0) {
                              return null;
                           }
                        }
                        break;
                     }

                     if (vector316 < 0) {
                        break;
                     }

                     if (vector317 > 0) {
                        return null;
                     }
                  }
               } else {
                  label131: {
                     while (vector316 >= 0) {
                        if (vector317 > 0) {
                           return null;
                        }

                        if (vector316 < 0) {
                           break label131;
                        }

                        if (vector317 > 0) {
                           return null;
                        }
                     }

                     if (vector316 >= 0) {
                     }

                     while (vector316 >= 0) {
                        if (vector317 > 0) {
                           return null;
                        }
                     }
                  }
               }
            } else if (vector316 >= 0) {
               if (vector317 > 0) {
                  return null;
               }
               continue;
            }
         }

         if (vector316 >= 0) {
         }

         while (vector317 <= 0) {
         }

         return null;
      }

      return vector317 <= 0 ? null : null;
   }

   public static HitResult createYaw4(double yaw172, Vec3d vec, float[] yaw173) {
      if (!Float.isNaN(yaw173[0]) && !Float.isNaN(yaw173[1])) {
         Vec3d yaw174 = RotationUtils.createVector30(yaw173[1], yaw173[0]);
         double yaw175 = yaw174.x * yaw172;
         double yaw176 = yaw174.y * yaw172;
         double yaw177 = yaw174.z * yaw172;
         double yaw178 = yaw176;
         double yaw179 = yaw175;
         ClientWorld world2 = Mc.client.world;
         RaycastContext raycastContext = new RaycastContext(vec, vec.add(yaw179, yaw178, yaw177), ShapeType.COLLIDER, FluidHandling.NONE, Mc.client.player);
         return world2.raycast(raycastContext);
      } else {
         return null;
      }
   }

   static boolean isEntity3(Entity entity153) {
      boolean isEntity27;
      if (!entity153.isSpectator() && entity153.canHit()) {
         isEntity27 = true;
      } else {
         isEntity27 = false;
      }

      return isEntity27;
   }

   static boolean isEntity4(Entity entity154) {
      boolean isEntity28;
      if (!entity154.isSpectator() && entity154.canHit()) {
         isEntity28 = true;
      } else {
         isEntity28 = false;
      }

      return isEntity28;
   }
}
