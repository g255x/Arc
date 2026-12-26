package me.g255.arc.client.utils.world;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;

public class EntityBoxUtils {
   public static Vec3d createVector8(Vec3d vec, Vec3d vector262, float vector263) {
      return new Vec3d(
         vec.x - MathHelper.lerp(vector263, vector262.x, vec.x), vec.y - MathHelper.lerp(vector263, vector262.y, vec.y), vec.z - MathHelper.lerp(vector263, vector262.z, vec.z)
      );
   }

   public static Vec3d createVector9(Entity vector264, float vector265) {
      return new Vec3d(
         vector264.getX() - MathHelper.lerp(vector265, vector264.lastRenderX, vector264.getX()),
         vector264.getY() - MathHelper.lerp(vector265, vector264.lastRenderY, vector264.getY()),
         vector264.getZ() - MathHelper.lerp(vector265, vector264.lastRenderZ, vector264.getZ())
      );
   }

   public static Vec3d createVector(Entity vector266, float vector267) {
      return new Vec3d(
         vector266.prevX + (vector266.getX() - vector266.prevX) * vector267, vector266.prevY + (vector266.getY() - vector266.prevY) * vector267, vector266.prevZ + (vector266.getZ() - vector266.prevZ) * vector267
      );
   }

   public static float createVector2(float vector268, float vector269, float vector270) {
      return vector268 + (vector269 - vector268) * vector270;
   }

   public static double createVector3(double vector271, double vector272, double vector273) {
      return vector271 + (vector272 - vector271) * vector273;
   }

   public static Box createBox(Box box, Box box82) {
      double box83;
      if (Mc.client.isPaused()) {
         box83 = 1.0;
      } else {
         box83 = Mc.client.getRenderTickCounter().getTickDelta(true);
      }

      double box84 = box83;
      return new Box(
         createVector3(box.minX, box82.minX, box84),
         createVector3(box.minY, box82.minY, box84),
         createVector3(box.minZ, box82.minZ, box84),
         createVector3(box.maxX, box82.maxX, box84),
         createVector3(box.maxY, box82.maxY, box84),
         createVector3(box.maxZ, box82.maxZ, box84)
      );
   }

   public static Box createBox2(Entity box85) {
      Box box = box85.getBoundingBox();
      Box box86 = box85.getBoundingBox();
      double box87 = box85.prevX - box85.getX();
      double box88 = box85.prevY - box85.getY();
      double box89 = box85.prevZ - box85.getZ();
      double box90 = box88;
      double box91 = box87;
      return createBox(box86.offset(box91, box90, box89), box);
   }
}
