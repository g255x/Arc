package me.g255.arc.client.utils.world;

import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.block.BlockState;
import net.minecraft.block.CactusBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.PistonExtensionBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import me.g255.arc.client.Mc;

public class Vec3dWorldHelper {
   private static final Vec3d[] position14 = new Vec3d[]{new Vec3d(1.0, 0.0, 0.0), new Vec3d(-1.0, 0.0, 0.0), new Vec3d(0.0, 0.0, 1.0), new Vec3d(0.0, 0.0, -1.0)};
   private final Vec3d vec;
   private final Vec3d position15;
   private final ArrayList arrayList;
   private final ArrayList movement33;
   private ArrayList vector4;
   private static final long vector3 = 0L;

   public Vec3dWorldHelper(Vec3d vector339, Vec3d vector340) {
      this.arrayList = new ArrayList();
      this.vec = this.createVector36(vector339);
      this.movement33 = new ArrayList();
      this.position15 = this.createVector36(vector340);
      this.vector4 = new ArrayList();
   }

   public static boolean isPosition55(Vec3d position731) {
      return isPosition56((int)position731.getX(), (int)position731.getY(), (int)position731.getZ());
   }

   public static boolean isPosition56(int position732, int position733, int position734) {
      BlockPos pos = new BlockPos(position732, position733, position734);
      BlockPos position735 = new BlockPos(position732, position733 + 1, position734);
      BlockPos position736 = new BlockPos(position732, position733 - 1, position734);
      if (!isPosition57(pos) && !isPosition57(position735)) {
         if (!isPosition57(position736)) {
         }

         if (isPosition58(position736)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isPosition57(BlockPos pos) {
      BlockState position737 = Mc.client.world.getBlockState(pos);
      ClientWorld world2 = Mc.client.world;
      boolean isPosition127;
      if (!position737.isFullCube((BlockView)world2, pos)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof SlabBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof StairsBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof CactusBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof ChestBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof EnderChestBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof SkullBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof PaneBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof FenceBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof WallBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof StainedGlassBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof PistonBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof PistonExtensionBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof PistonHeadBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof StainedGlassBlock)
         && !(Mc.client.world.getBlockState(pos).getBlock() instanceof TrapdoorBlock)) {
         isPosition127 = false;
      } else {
         isPosition127 = true;
      }

      return isPosition127;
   }

   private static boolean isPosition58(BlockPos pos) {
      boolean isPosition128;
      if (!(Mc.client.world.getBlockState(pos).getBlock() instanceof FenceBlock) && !(Mc.client.world.getBlockState(pos).getBlock() instanceof WallBlock)) {
         isPosition128 = true;
      } else {
         isPosition128 = false;
      }

      return isPosition128;
   }

   public ArrayList getArrayList3() {
      return this.vector4;
   }

   public void createVector34() {
      this.createDistance8();
   }

   public void createDistance8() {
      this.vector4.clear();
      this.movement33.clear();
      ArrayList distance309 = new ArrayList();
      Vec3d distance310 = this.vec;
      distance309.add(distance310);
      ArrayList distance311 = this.movement33;
      Vec3d distance312 = this.position15;
      Vec3dHelper vec3dHelper = createVector15(this.vec, null, distance309, this.vec.squaredDistanceTo(distance312), 0.0, 0.0);
      distance311.add(vec3dHelper);
      int distance313 = 0;
      distance311 = this.movement33;
      Vec3dHelperSumComparator unidentifiedHelper13 = new Vec3dHelperSumComparator();
      distance311.sort(unidentifiedHelper13);
      int distance314 = 0;
      if (this.movement33.isEmpty()) {
         distance311 = this.arrayList;
         Vec3dHelperSumComparator unidentifiedHelper132 = new Vec3dHelperSumComparator();
         distance311.sort(unidentifiedHelper132);
         this.vector4 = ((Vec3dHelper)this.arrayList.getFirst()).getArrayList();
      } else {
         label104: {
            Iterator movement139 = new ArrayList(this.movement33).iterator();
            Vec3dHelper vec3dHelper2;
            Vec3d[] movement140;
            int movement141;
            if (movement139.hasNext()) {
               vec3dHelper2 = (Vec3dHelper)movement139.next();
               distance314++;
               this.movement33.remove(vec3dHelper2);
               this.arrayList.add(vec3dHelper2);
               movement140 = position14;
               int movement142 = movement140.length;
               movement141 = 0;
               Vec3d movement143 = movement140[0];
               Vec3d movement144 = this.createVector36(vec3dHelper2.getVec().add(movement143));
               if (isPosition55(movement144) && this.isVector8(vec3dHelper2, movement144)) {
                  distance311 = this.arrayList;
                  Vec3dHelperSumComparator unidentifiedHelper133 = new Vec3dHelperSumComparator();
                  distance311.sort(unidentifiedHelper133);
                  this.vector4 = ((Vec3dHelper)this.arrayList.getFirst()).getArrayList();
                  return;
               }

               movement141++;
            } else {
               while (true) {
                  if (++distance313 >= 1000) {
                     break label104;
                  }

                  distance311 = this.movement33;
                  Vec3dHelperSumComparator unidentifiedHelper134 = new Vec3dHelperSumComparator();
                  distance311.sort(unidentifiedHelper134);
                  distance314 = 0;
                  if (this.movement33.isEmpty()) {
                     break label104;
                  }

                  movement139 = new ArrayList(this.movement33).iterator();
                  if (movement139.hasNext()) {
                     vec3dHelper2 = (Vec3dHelper)movement139.next();
                     if (++distance314 <= 4) {
                        this.movement33.remove(vec3dHelper2);
                        this.arrayList.add(vec3dHelper2);
                        movement140 = position14;
                        int movement145 = movement140.length;
                        movement141 = 0;
                        break;
                     }
                  }
               }
            }

            label88:
            while (true) {
               while (movement141 < 4) {
                  Vec3d vector341 = movement140[movement141];
                  Vec3d vector342 = this.createVector36(vec3dHelper2.getVec().add(vector341));
                  if (isPosition55(vector342) && this.isVector8(vec3dHelper2, vector342)) {
                     distance311 = this.arrayList;
                     Vec3dHelperSumComparator unidentifiedHelper135 = new Vec3dHelperSumComparator();
                     distance311.sort(unidentifiedHelper135);
                     this.vector4 = ((Vec3dHelper)this.arrayList.getFirst()).getArrayList();
                     return;
                  }

                  movement141++;
               }

               Vec3d movement146 = this.createVector36(vec3dHelper2.getVec().add(0.0, 1.0, 0.0));
               Vec3d movement147;
               if ((!isPosition55(movement146) || !this.isVector8(vec3dHelper2, movement146)) && (!isPosition55(movement147 = this.createVector36(vec3dHelper2.getVec().add(0.0, -1.0, 0.0))) || !this.isVector8(vec3dHelper2, movement147))) {
                  if (movement139.hasNext()) {
                     vec3dHelper2 = (Vec3dHelper)movement139.next();
                     if (++distance314 <= 4) {
                        this.movement33.remove(vec3dHelper2);
                        this.arrayList.add(vec3dHelper2);
                        movement140 = position14;
                        int movement148 = movement140.length;
                        movement141 = 0;
                        continue;
                     }
                  }

                  while (++distance313 < 1000) {
                     distance311 = this.movement33;
                     Vec3dHelperSumComparator unidentifiedHelper136 = new Vec3dHelperSumComparator();
                     distance311.sort(unidentifiedHelper136);
                     distance314 = 0;
                     if (this.movement33.isEmpty()) {
                        break;
                     }

                     movement139 = new ArrayList(this.movement33).iterator();
                     if (movement139.hasNext()) {
                        vec3dHelper2 = (Vec3dHelper)movement139.next();
                        if (++distance314 <= 4) {
                           this.movement33.remove(vec3dHelper2);
                           this.arrayList.add(vec3dHelper2);
                           movement140 = position14;
                           int movement149 = movement140.length;
                           movement141 = 0;
                           continue label88;
                        }
                     }
                  }

                  distance311 = this.arrayList;
                  Vec3dHelperSumComparator unidentifiedHelper137 = new Vec3dHelperSumComparator();
                  distance311.sort(unidentifiedHelper137);
                  this.vector4 = ((Vec3dHelper)this.arrayList.getFirst()).getArrayList();
                  return;
               }

               distance311 = this.arrayList;
               Vec3dHelperSumComparator unidentifiedHelper138 = new Vec3dHelperSumComparator();
               distance311.sort(unidentifiedHelper138);
               this.vector4 = ((Vec3dHelper)this.arrayList.getFirst()).getArrayList();
               return;
            }
         }

         distance311 = this.arrayList;
         Vec3dHelperSumComparator unidentifiedHelper139 = new Vec3dHelperSumComparator();
         distance311.sort(unidentifiedHelper139);
         this.vector4 = ((Vec3dHelper)this.arrayList.getFirst()).getArrayList();
      }
   }

   public Vec3dHelper createVector35(Vec3d vector343) {
      Iterator vector344 = this.arrayList.iterator();

      while (vector344.hasNext()) {
         Vec3dHelper vec3dHelper;
         if ((vec3dHelper = (Vec3dHelper)vector344.next()).getVec().getX() == vector343.getX() && vec3dHelper.getVec().getY() == vector343.getY() && vec3dHelper.getVec().getZ() == vector343.getZ()) {
            return vec3dHelper;
         }
      }

      vector344 = this.movement33.iterator();

      while (vector344.hasNext()) {
         Vec3dHelper vec3dHelper2;
         if ((vec3dHelper2 = (Vec3dHelper)vector344.next()).getVec().getX() == vector343.getX() && vec3dHelper2.getVec().getY() == vector343.getY() && vec3dHelper2.getVec().getZ() == vector343.getZ()) {
            return vec3dHelper2;
         }
      }

      return null;
   }

   public boolean isVector8(Vec3dHelper vec3dHelper, Vec3d distance315) {
      Vec3dHelper vec3dHelper2 = this.createVector35(distance315);
      double distance316 = 0.0;
      if (vec3dHelper != null) {
         distance316 = 0.0 + vec3dHelper.getAmount8();
      }

      label27: {
         if (vec3dHelper2 == null) {
            if (distance315.getX() == this.position15.getX() && distance315.getY() == this.position15.getY() && distance315.getZ() == this.position15.getZ()) {
               break label27;
            }

            Vec3d distance317 = this.position15;
            if (distance315.squaredDistanceTo(distance317) <= 9.0) {
               break label27;
            }

            ArrayList distance318 = new ArrayList(vec3dHelper.getArrayList());
            distance318.add(distance315);
            ArrayList distance319 = this.movement33;
            Vec3d distance320 = this.position15;
            Vec3dHelper vec3dHelper3 = createVector15(distance315, vec3dHelper, distance318, distance315.squaredDistanceTo(distance320), 0.0, distance316);
            distance319.add(vec3dHelper3);
         } else if (vec3dHelper2.getAmount7() > 0.0) {
            ArrayList distance321 = new ArrayList(vec3dHelper.getArrayList());
            distance321.add(distance315);
            vec3dHelper2.setVec(distance315);
            vec3dHelper2.setVec3dHelper(vec3dHelper);
            vec3dHelper2.setArrayList(distance321);
            Vec3dHelper vec3dHelper4 = vec3dHelper2;
            Vec3d distance322 = this.position15;
            vec3dHelper4.setValue3(distance315.squaredDistanceTo(distance322));
            vec3dHelper2.getValue13();
            vec3dHelper2.getValue14(distance316);
         }

         return false;
      }

      this.vector4.clear();
      this.vector4 = vec3dHelper.getArrayList();
      this.vector4.add(distance315);
      return true;
   }

   public Vec3d createVector36(Vec3d vector345) {
      return new Vec3d(Math.floor(vector345.x), Math.floor(vector345.y), Math.floor(vector345.z));
   }

   private static Vec3dHelper createVector15(Vec3d vector346, Vec3dHelper vec3dHelper, ArrayList vector347, double vector348, double vector349, double vector350) {
      return new Vec3dHelper(vector346, vec3dHelper, vector347, vector348, vector349, vector350);
   }
}
