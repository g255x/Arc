package me.g255.arc.client.utils.world;

import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;

public class Vec3dLivingUtils {
   public static boolean isPosition67;

   private static boolean isPosition54(BlockPos pos) {
      ClientWorld position722 = Mc.client.world;
      BlockPos position723 = new BlockPos(pos.getX(), pos.getY(), pos.getZ());
      Block block2 = position722.getBlockState(position723).getBlock();
      boolean isPosition126;
      if (block2 != Blocks.AIR
         && !(block2 instanceof PlantBlock)
         && block2 != Blocks.VINE
         && block2 != Blocks.LADDER
         && block2 != Blocks.WATER
         && block2 != Blocks.WATER_CAULDRON
         && !(block2 instanceof WallSignBlock)) {
         isPosition126 = false;
      } else {
         isPosition126 = true;
      }

      return isPosition126;
   }

   public static ArrayList createVector33(LivingEntity living, LivingEntity living2) {
      return createPosition52(new Vec3d(living.getX(), living.getY(), living.getZ()), new Vec3d(living2.getX(), living2.getY(), living2.getZ()));
   }

   public static ArrayList createPosition52(Vec3d vec, Vec3d position724) {
      int position725;
      Vec3d position726;
      Vec3d position727;
      ArrayList arrayList;
      ArrayList position728;
      Iterator position729;
      Vec3d position730;
      label99: {
         if (!isPosition54(BlockPos.ofFloored((Position)vec))) {
            vec = vec.add(0.0, 1.0, 0.0);
            Vec3dWorldHelper vec3dWorldHelper = new Vec3dWorldHelper(vec, position724);
            vec3dWorldHelper.createVector34();
            position725 = 0;
            arrayList = new ArrayList();
            position728 = vec3dWorldHelper.getArrayList3();
            position729 = position728.iterator();
            if (!position729.hasNext()) {
               return arrayList;
            }

            position730 = (Vec3d)position729.next();
         } else {
            Vec3dWorldHelper vec3dWorldHelper2 = new Vec3dWorldHelper(vec, position724);
            vec3dWorldHelper2.createVector34();
            position725 = 0;
            position726 = null;
            position727 = null;
            arrayList = new ArrayList();
            position728 = vec3dWorldHelper2.getArrayList3();
            position729 = position728.iterator();
            if (!position729.hasNext()) {
               return arrayList;
            }

            position730 = (Vec3d)position729.next();
            if (false && 0 != position728.size() - 1) {
               break label99;
            }
         }

         ArrayList vector328 = arrayList;
         Vec3d vector329 = position730.add(0.5, 0.0, 0.5);
         vector328.add(vector329);
         position727 = position730;

         while (true) {
            position726 = position730;
            position725++;
            if (!position729.hasNext()) {
               return arrayList;
            }

            position730 = (Vec3d)position729.next();
            if (position725 != 0 && position725 != position728.size() - 1) {
               break;
            }

            if (position726 != null) {
               vector328 = arrayList;
               Vec3d vector330 = position726.add(0.5, 0.0, 0.5);
               vector328.add(vector330);
            }

            vector328 = arrayList;
            vector329 = position730.add(0.5, 0.0, 0.5);
            vector328.add(vector329);
            position727 = position730;
         }
      }

      while (true) {
         label71: {
            Vec3d distance300 = position730;
            Vec3d distance301 = position727;
            if (!(distance300.squaredDistanceTo(distance301) > 25.0)) {
               double distance302 = Math.min(position727.getX(), position730.getX());
               double distance303 = Math.min(position727.getY(), position730.getY());
               double distance304 = Math.min(position727.getZ(), position730.getZ());
               double distance305 = Math.max(position727.getX(), position730.getX());
               double distance306 = Math.max(position727.getY(), position730.getY());
               double distance307 = Math.max(position727.getZ(), position730.getZ());
               int distance308 = (int)distance302;

               label68:
               while (true) {
                  if (!(distance308 <= distance305)) {
                     break label71;
                  }

                  for (int vector331 = (int)distance303; vector331 <= distance306; vector331++) {
                     for (int vector332 = (int)distance304; vector332 <= distance307; vector332++) {
                        if (!Vec3dWorldHelper.isPosition56(distance308, vector331, vector332)) {
                           break label68;
                        }
                     }
                  }

                  distance308++;
               }
            }

            ArrayList vector333 = arrayList;
            Vec3d vector334 = position726.add(0.5, 0.0, 0.5);
            vector333.add(vector334);
            position727 = position726;
         }

         while (true) {
            position726 = position730;
            position725++;
            if (!position729.hasNext()) {
               return arrayList;
            }

            position730 = (Vec3d)position729.next();
            if (position725 != 0 && position725 != position728.size() - 1) {
               break;
            }

            if (position726 != null) {
               ArrayList vector335 = arrayList;
               Vec3d vector336 = position726.add(0.5, 0.0, 0.5);
               vector335.add(vector336);
            }

            ArrayList vector337 = arrayList;
            Vec3d vector338 = position730.add(0.5, 0.0, 0.5);
            vector337.add(vector338);
            position727 = position730;
         }
      }
   }
}
