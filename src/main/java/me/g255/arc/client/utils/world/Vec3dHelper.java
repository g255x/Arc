package me.g255.arc.client.utils.world;

import java.util.ArrayList;
import net.minecraft.util.math.Vec3d;

public class Vec3dHelper {
   private Vec3d vec;
   private Vec3dHelper vec3dHelper;
   private ArrayList arrayList;
   private double newVector;
   private double oldVector;
   private double vector2;

   public Vec3dHelper(Vec3d vector321, Vec3dHelper vec3dHelper2, ArrayList vector322, double vector323, double vector324, double vector325) {
      this.vec = vector321;
      this.vec3dHelper = vec3dHelper2;
      this.arrayList = vector322;
      this.newVector = vector323;
      this.oldVector = vector324;
      this.vector2 = vector325;
   }

   public Vec3d getVec() {
      return this.vec;
   }

   public void setVec(Vec3d vector326) {
      this.vec = vector326;
   }

   public Vec3dHelper getVec3dHelper() {
      return this.vec3dHelper;
   }

   public void setVec3dHelper(Vec3dHelper vec3dHelper2) {
      this.vec3dHelper = vec3dHelper2;
   }

   public ArrayList getArrayList() {
      return this.arrayList;
   }

   public void setArrayList(ArrayList vector327) {
      this.arrayList = vector327;
   }

   public double computeAmount() {
      return this.newVector;
   }

   public void setValue3(double amount175) {
      this.newVector = amount175;
   }

   public double getAmount7() {
      return this.oldVector;
   }

   public void getValue13() {
      this.oldVector = 0.0;
   }

   public double getAmount8() {
      return this.vector2;
   }

   public void getValue14(double amount176) {
      this.vector2 = amount176;
   }
}
