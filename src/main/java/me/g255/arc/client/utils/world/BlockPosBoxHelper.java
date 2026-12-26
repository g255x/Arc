package me.g255.arc.client.utils.world;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.model.ObsidianObsidianBedrockMode;

public class BlockPosBoxHelper implements Position {
   private final List list;
   private final BlockPos pos;
   private final ObsidianObsidianBedrockMode obsidianObsidianBedrockMode;

   public BlockPosBoxHelper(BlockPos surroundBlock123, ObsidianObsidianBedrockMode obsidianObsidianBedrockMode2, BlockPos... value) {
      this.pos = surroundBlock123;
      this.obsidianObsidianBedrockMode = obsidianObsidianBedrockMode2;
      this.list = Lists.newArrayList(value);
      this.list.add(surroundBlock123);
   }

   public double computeSurroundBlock3(Entity surroundBlock124) {
      Vec3d surroundBlock125 = surroundBlock124.getEyePos();
      Vec3d vec = this.computePosition18();
      return surroundBlock125.squaredDistanceTo(vec);
   }

   public boolean isDistance13() {
      boolean isDistance28;
      if (this.list.size() == 5) {
         isDistance28 = true;
      } else {
         isDistance28 = false;
      }

      return isDistance28;
   }

   public boolean isIndex2() {
      boolean oldIsIndex;
      if (this.list.size() == 8) {
         oldIsIndex = true;
      } else {
         oldIsIndex = false;
      }

      return oldIsIndex;
   }

   public boolean isPosition40() {
      if (this.isIndex2()) {
         List position501 = this.list;
         BlockPos position502 = this.pos.add(2, 0, 0);
         if (position501.contains(position502)) {
            return true;
         }
      }

      return false;
   }

   public boolean isPosition41() {
      if (this.isIndex2()) {
         List position503 = this.list;
         BlockPos position504 = this.pos.add(0, 0, 2);
         if (position503.contains(position504)) {
            return true;
         }
      }

      return false;
   }

   public boolean isSurroundBlock3() {
      boolean isSurroundBlock31;
      if (this.list.size() == 12) {
         isSurroundBlock31 = true;
      } else {
         isSurroundBlock31 = false;
      }

      return isSurroundBlock31;
   }

   public ObsidianObsidianBedrockMode getObsidianObsidianBedrockMode() {
      return this.obsidianObsidianBedrockMode;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public List getList() {
      return this.list;
   }

   public boolean isPosition42(BlockPos... value) {
      List position505 = this.list;
      List position506 = Arrays.asList(value);
      return position505.addAll(position506);
   }

   public Vec3d computePosition18() {
      BlockPos position507;
      if (this.isPosition40()) {
         position507 = this.pos.add(1, 0, 0);
      } else if (this.isPosition41()) {
         position507 = this.pos.add(0, 0, -1);
      } else {
         if (!this.isSurroundBlock3()) {
            return this.pos.toCenterPos();
         }

         position507 = this.pos.add(1, 0, -1);
      }

      return Vec3d.of(position507);
   }

   public Box createSurroundBlock6(double surroundBlock126) {
      Box box = null;
      if (this.getObsidianObsidianBedrockMode() == ObsidianObsidianBedrockMode.SURROUNDBLOCK) {
         box = new Box(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0, this.getY() + 1.0, this.getZ() + 1.0);
      } else if (this.isPosition40()) {
         box = new Box(this.getX(), this.getY(), this.getZ(), this.getX() + 2.0, this.getY() + surroundBlock126, this.getZ() + 1.0);
      } else if (this.isPosition41()) {
         box = new Box(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0, this.getY() + surroundBlock126, this.getZ() + 2.0);
      } else if (this.isSurroundBlock3()) {
         box = new Box(this.getX(), this.getY(), this.getZ(), this.getX() + 2.0, this.getY() + surroundBlock126, this.getZ() + 2.0);
      } else if (this.isDistance13()) {
         box = new Box(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0, this.getY() + surroundBlock126, this.getZ() + 1.0);
      }

      return box;
   }

   @Override
   public boolean equals(Object position508) {
      if (position508 instanceof BlockPosBoxHelper) {
         HashSet position509 = new HashSet(((BlockPosBoxHelper)position508).getList());
         List position510 = this.list;
         return position509.containsAll(position510);
      } else {
         return false;
      }
   }

   public double getX() {
      return this.pos.getX();
   }

   public double getY() {
      return this.pos.getY();
   }

   public double getZ() {
      return this.pos.getZ();
   }
}
