package me.g255.arc.client.utils.world;

import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.model.world.EntityTicks;
import me.g255.arc.client.world.Vec3dLivingLivingEntity;
import java.util.concurrent.CopyOnWriteArrayList;

public class EntityVec3dUtils {
   public static List list = new CopyOnWriteArrayList();
   private static final long otherRange = 0L;

   public static Vec3d createRange4(Entity range32, int range33) {
      return createRange5(range32, range33, null);
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static Vec3d createRange5(Entity range34, int range35, List range36) {
      if (range35 > 0) {
         Entity range37 = range34;

         try {
            if (!(range37 instanceof LivingEntity)) {
               return Vec3d.ZERO;
            }

            Iterator vector274 = list.iterator();

            while (vector274.hasNext()) {
               EntityTicks entityTicks = (EntityTicks)vector274.next();
               if (entityTicks.entity().equals(range34) && entityTicks.ticks() == range35) {
                  Vec3d vec = entityTicks.playerPos();
                  Vec3d vector275 = range34.getPos();
                  if (vec.equals(vector275)) {
                     return entityTicks.offset();
                  }
               }
            }
         } catch (Exception exception2) {
            exception2.printStackTrace();
            return Vec3d.ZERO;
         }

         range37 = range34;

         double velocity111;
         double velocity112;
         double velocity113;
         try {
            velocity111 = range37.getX() - range34.prevX;
            velocity112 = range34.getY() - range34.prevY;
            velocity113 = range34.getZ() - range34.prevZ;
            if (velocity111 == 0.0 && velocity112 == 0.0 && velocity113 == 0.0) {
               return Vec3d.ZERO;
            }
         } catch (Exception exception3) {
            exception3.printStackTrace();
            return Vec3d.ZERO;
         }

         double vector276 = velocity111 * velocity111 + velocity113 * velocity113;

         double vector277;
         Vec3dLivingLivingEntity vec3dLivingLivingEntity;
         label114: {
            try {
               vector277 = Math.sqrt(vector276);
               vec3dLivingLivingEntity = new Vec3dLivingLivingEntity((LivingEntity)range34);
               if (range34.isOnGround() || velocity112 >= 1.0) {
                  Vec3dLivingLivingEntity vec3dLivingLivingEntity2 = vec3dLivingLivingEntity;
                  double velocity114 = range34.getX();
                  double velocity115 = range34.getZ();
                  double velocity116 = range34.getY();
                  double velocity117 = velocity114;
                  vec3dLivingLivingEntity2.setPosition(velocity117, velocity116, velocity115);
                  vec3dLivingLivingEntity.setVelocity(velocity111, 0.0, velocity113);
                  break label114;
               }
            } catch (Exception exception4) {
               exception4.printStackTrace();
               return Vec3d.ZERO;
            }

            Vec3dLivingLivingEntity vec3dLivingLivingEntity3 = vec3dLivingLivingEntity;

            try {
               Vec3dLivingLivingEntity vec3dLivingLivingEntity4 = vec3dLivingLivingEntity3;
               double velocity118 = range34.prevZ;
               double velocity119 = range34.prevY;
               double velocity120 = range34.prevX;
               vec3dLivingLivingEntity4.setPosition(velocity120, velocity119, velocity118);
               vec3dLivingLivingEntity.setVelocity(velocity111, velocity112, velocity113);
            } catch (Exception exception5) {
               exception5.printStackTrace();
               return Vec3d.ZERO;
            }
         }

         double velocity121;
         double velocity122;
         double velocity123;
         label67: {
            double vector278;
            try {
               vec3dLivingLivingEntity.nextIsYaw = true;

               for (int index316 = 0; index316 < range35 + 1; index316++) {
                  vec3dLivingLivingEntity.setSpeed2();
                  if (range36 != null) {
                     Vec3d vector279 = vec3dLivingLivingEntity.getPos();
                     range36.add(vector279);
                  }
               }

               velocity122 = vec3dLivingLivingEntity.getX() - range34.getX();
               vector278 = vec3dLivingLivingEntity.getY() - range34.getY();
               velocity121 = vec3dLivingLivingEntity.getZ() - range34.getZ();
               if (velocity112 == 0.0 && !range34.isOnGround()) {
                  velocity123 = 0.0;
                  break label67;
               }
            } catch (Exception exception6) {
               exception6.printStackTrace();
               return Vec3d.ZERO;
            }

            velocity123 = vector278;
         }

         Vec3d vector280;
         try {
            vector280 = new Vec3d(velocity122, velocity123, velocity121);
            List vector281 = list;
            EntityTicks entityTicks2 = new EntityTicks(range34, range35, range34.getPos(), vector280, vector277);
            vector281.add(entityTicks2);
         } catch (Exception exception7) {
            exception7.printStackTrace();
            return Vec3d.ZERO;
         }

         return vector280;
      } else {
         return Vec3d.ZERO;
      }
   }
}
