package me.g255.arc.client.utils.world;

import java.util.Comparator;

public class Vec3dHelperSumComparator implements Comparator {
   public int getVector5(Vec3dHelper vec3dHelper, Vec3dHelper vec3dHelper2) {
      return (int)(vec3dHelper.computeAmount() + vec3dHelper.getAmount8() - (vec3dHelper2.computeAmount() + vec3dHelper2.getAmount8()));
   }

   @Override
   public int compare(Object vector283, Object vector284) {
      return this.getVector5((Vec3dHelper)vector283, (Vec3dHelper)vector284);
   }
}
