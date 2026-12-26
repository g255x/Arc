package me.g255.arc.client.utils.world;

import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockCollisionSpliterator;
import net.minecraft.world.CollisionView;
import net.minecraft.world.World;
import me.g255.arc.client.Mc;
import me.g255.arc.client.world.BlockEntityManager;
import me.g255.arc.client.world.ChunkWorldManager;

public class CollisionUtils {
   public static Iterable getPosition7() {
      return CollisionUtils::createBox3;
   }

   public static Iterable getPosition8() {
      return getPosition7();
   }

   public static Iterable getPosition9() {
      return BlockEntityManager::new;
   }

   public static boolean isPosition43(BlockPos pos) {
      if (Mc.client.world.isAir(pos)) {
         ClientWorld position666 = Mc.client.world;
         BlockPos position667 = pos.add(0, -1, 0);
         if (!position666.isAir(position667)) {
            position666 = Mc.client.world;
            BlockPos position668 = pos.add(0, 1, 0);
            if (position666.isAir(position668)) {
               position666 = Mc.client.world;
               BlockPos position669 = pos.add(0, 2, 0);
               if (position666.isAir(position669)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean isWorld(double world26, double world27) {
      ClientChunkManager clientChunkManager = Mc.client.world.getChunkManager();
      if (clientChunkManager != null) {
         int box75 = ChunkSectionPos.getSectionCoord(world26);
         int box76 = ChunkSectionPos.getSectionCoord(world27);
         int box77 = box75;
         return clientChunkManager.isChunkLoaded(box77, box76);
      } else {
         return false;
      }
   }

   public static boolean isBox4(Entity box78, Box box) {
      BlockCollisionSpliterator blockCollisionSpliterator = createVelocity(Mc.client.world, box78, box, new BiFunction() {
         @Override
         public Object apply(Object box, Object var2x) {
            return CollisionUtils.createCrystal17((Mutable)box, (VoxelShape)var2x);
         }
      });

      while (blockCollisionSpliterator.hasNext()) {
         if (!((VoxelShape)blockCollisionSpliterator.next()).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static boolean isBox5(Box box) {
      boolean oldIsBox;
      if (getBox(box) == null) {
         oldIsBox = true;
      } else {
         oldIsBox = false;
      }

      return oldIsBox;
   }

   public static Entity getBox(Box box) {
      Iterator box79 = createPosition18(box).iterator();

      while (box79.hasNext()) {
         Entity box80 = (Entity)box79.next();
         if (!box80.isRemoved() && box80.intersectionChecked) {
            return box80;
         }
      }

      return null;
   }

   public static List createPosition18(Box box) {
      ClientWorld surroundBlock127 = Mc.client.world;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object surroundBlock128) {
            return CollisionUtils.isCrystal16((Entity)surroundBlock128);
         }
      };
      return surroundBlock127.getOtherEntities((Entity)null, box, predicate);
   }

   public static boolean isSurroundBlock4(BlockPos pos) {
      return isSurroundBlock6(pos, true, Blocks.OBSIDIAN);
   }

   public static boolean isSurroundBlock5(BlockPos pos) {
      return isSurroundBlock4(pos);
   }

   public static boolean isSurroundBlock6(BlockPos pos, boolean isSurroundBlock33, Block block2) {
      if (pos == null) {
         return false;
      }

      if (!World.isValid(pos)) {
         return false;
      }

      if (!Mc.client.world.getBlockState(pos).isReplaceable()) {
         return false;
      }

      if (isSurroundBlock33) {
         ClientWorld position670 = Mc.client.world;
         BlockState position671 = block2.getDefaultState();
         ShapeContext shapeContext = ShapeContext.absent();
         BlockState state = position671;
         if (!position670.canPlace(state, pos, shapeContext)) {
            return false;
         }
      }

      return true;
   }

   static boolean isCrystal16(Entity crystal447) {
      boolean isCrystal126;
      if (!crystal447.isSpectator() && !(crystal447 instanceof EndCrystalEntity)) {
         isCrystal126 = true;
      } else {
         isCrystal126 = false;
      }

      return isCrystal126;
   }

   static VoxelShape createCrystal17(Mutable mutable, VoxelShape voxelShape) {
      return voxelShape;
   }

   private static Iterator createBox3() {
      return new ChunkWorldManager();
   }

   private static BlockCollisionSpliterator createVelocity(CollisionView collisionView, Entity box81, Box box, BiFunction biFunction) {
      return new BlockCollisionSpliterator(collisionView, box81, box, false, biFunction);
   }
}
