package me.g255.arc.client.manager;

import io.netty.util.internal.ConcurrentSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.model.ObsidianObsidianBedrockMode;
import me.g255.arc.client.module.render.HoleESP;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.BlockPosBoxHelper;
import me.g255.arc.client.world.BlockPosManager;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class BlockPosWorldManager {
   private final ExecutorService executorService = Executors.newFixedThreadPool(1);
   private Future future;
   private Set set = new ConcurrentSet();

   public BlockPosWorldManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (HoleESP.createSurroundBlock9().isEnabled()) {
            // 同一时刻只跑一个扫描任务：单个线程池 + 每 tick 提交，
            // 一旦某次扫描超过 50ms 就会无限堆积任务，把 CPU 占满导致整局卡死。
            if (this.future == null || this.future.isDone()) {
               BlockPosManager blockPosManager = new BlockPosManager(this, this.createPosition3(Mc.client.player.getPos()));
               this.future = this.executorService.submit(blockPosManager);
            }
         }
      }
   }

   public List createPosition3(Vec3d vec) {
      ArrayList arrayList = new ArrayList();
      double position21 = Math.ceil(Math.max(5.0, HoleESP.createSurroundBlock9().createSurroundBlock12()));

      for (double position22 = -position21; position22 <= position21; position22++) {
         for (double position23 = -position21; position23 <= position21; position23++) {
            for (double position24 = -position21; position24 <= position21; position24++) {
               Vec3i vec3i = new Vec3i((int)(vec.getX() + position22), (int)(vec.getY() + position23), (int)(vec.getZ() + position24));
               BlockPos pos = new BlockPos(vec3i);
               arrayList.add(pos);
            }
         }
      }

      return arrayList;
   }

   public BlockPosBoxHelper createSurroundBlock(BlockPos pos) {
      if (pos.getY() == Mc.client.world.getBottomY() && !BlockUtils.isPosition24(pos)) {
         return new BlockPosBoxHelper(pos, ObsidianObsidianBedrockMode.SURROUNDBLOCK, new BlockPos[0]);
      }

      int surroundBlock10 = 0;
      int surroundBlock11 = 0;
      if (!CollisionUtils.isPosition43(pos)) {
         return null;
      }

      BlockPos surroundBlock12 = pos.add(-1, 0, 0);
      BlockPos surroundBlock13 = pos.add(0, 0, -1);
      if (BlockUtils.isPosition26(surroundBlock12)) {
         surroundBlock10++;
      } else if (BlockUtils.isPosition24(surroundBlock12)) {
         surroundBlock11++;
      }

      if (BlockUtils.isPosition26(surroundBlock13)) {
         surroundBlock10++;
      } else if (BlockUtils.isPosition24(surroundBlock13)) {
         surroundBlock11++;
      }

      if (surroundBlock10 + surroundBlock11 < 2) {
         return null;
      }

      BlockPos position25 = pos.add(0, 0, 1);
      BlockPos position26 = pos.add(1, 0, 0);
      boolean isPosition70 = Mc.client.world.isAir(position25);
      boolean isPosition71 = Mc.client.world.isAir(position26);
      if (isPosition70 && isPosition71) {
         BlockPos position27 = pos.add(1, 0, 1);
         if (!Mc.client.world.isAir(position27)) {
            return null;
         }

         BlockPos[] position28 = new BlockPos[]{pos.add(-1, 0, 1), pos.add(0, 0, 2), pos.add(1, 0, 2), pos.add(2, 0, 1), pos.add(2, 0, 0), pos.add(1, 0, -1)};
         for (BlockPos position29 : position28) {
            if (BlockUtils.isPosition26(position29)) {
               surroundBlock10++;
            } else if (BlockUtils.isPosition24(position29)) {
               surroundBlock11++;
            }
         }

         if (surroundBlock10 != 8 && surroundBlock11 != 8 && surroundBlock10 + surroundBlock11 != 8) {
            return null;
         }

         BlockPosBoxHelper blockPosBoxHelper = new BlockPosBoxHelper(pos, createSurroundBlock3(surroundBlock10, surroundBlock11, 8), new BlockPos[]{surroundBlock12, surroundBlock13, position25, position26, position27});
         blockPosBoxHelper.isPosition42(position28);
         return blockPosBoxHelper;
      }

      if (isPosition70 && CollisionUtils.isPosition43(position25)) {
         BlockPos[] position30 = new BlockPos[]{pos.add(-1, 0, 1), pos.add(0, 0, 2), pos.add(1, 0, 1), pos.add(1, 0, 0)};
         for (BlockPos position31 : position30) {
            if (BlockUtils.isPosition26(position31)) {
               surroundBlock10++;
            } else if (BlockUtils.isPosition24(position31)) {
               surroundBlock11++;
            }
         }

         if (surroundBlock10 != 6 && surroundBlock11 != 6 && surroundBlock10 + surroundBlock11 != 6) {
            return null;
         }

         BlockPosBoxHelper blockPosBoxHelper2 = new BlockPosBoxHelper(pos, createSurroundBlock3(surroundBlock10, surroundBlock11, 6), new BlockPos[]{surroundBlock12, surroundBlock13, position25});
         blockPosBoxHelper2.isPosition42(position30);
         return blockPosBoxHelper2;
      }

      if (isPosition71 && CollisionUtils.isPosition43(position26)) {
         BlockPos[] position32 = new BlockPos[]{pos.add(0, 0, 1), pos.add(1, 0, 1), pos.add(2, 0, 0), pos.add(1, 0, -1)};
         for (BlockPos position33 : position32) {
            if (BlockUtils.isPosition26(position33)) {
               surroundBlock10++;
            } else if (BlockUtils.isPosition24(position33)) {
               surroundBlock11++;
            }
         }

         if (surroundBlock10 != 6 && surroundBlock11 != 6 && surroundBlock10 + surroundBlock11 != 6) {
            return null;
         }

         BlockPosBoxHelper blockPosBoxHelper3 = new BlockPosBoxHelper(pos, createSurroundBlock3(surroundBlock10, surroundBlock11, 6), new BlockPos[]{surroundBlock12, surroundBlock13, position26});
         blockPosBoxHelper3.isPosition42(position32);
         return blockPosBoxHelper3;
      }

      if (BlockUtils.isPosition26(position25)) {
         surroundBlock10++;
      } else if (BlockUtils.isPosition24(position25)) {
         surroundBlock11++;
      }

      if (BlockUtils.isPosition26(position26)) {
         surroundBlock10++;
      } else if (BlockUtils.isPosition24(position26)) {
         surroundBlock11++;
      }

      if (surroundBlock10 != 4 && surroundBlock11 != 4 && surroundBlock10 + surroundBlock11 != 4) {
         return null;
      }

      return new BlockPosBoxHelper(pos, createSurroundBlock3(surroundBlock10, surroundBlock11, 4), new BlockPos[]{surroundBlock12, surroundBlock13, position25, position26});
   }

   private static ObsidianObsidianBedrockMode createSurroundBlock3(int surroundBlock14, int surroundBlock15, int surroundBlock16) {
      if (surroundBlock14 == surroundBlock16) {
         return ObsidianObsidianBedrockMode.OBSIDIAN;
      }

      return surroundBlock15 == surroundBlock16 ? ObsidianObsidianBedrockMode.BEDROCK : ObsidianObsidianBedrockMode.OBSIDIAN_BEDROCK;
   }

   public Set computeSurroundBlock() {
      // 这里在渲染线程上（HoleESP 每帧调用）。原实现直接 future.get() 无超时，
      // 后台扫描一慢就整帧阻塞，表现出来就是"游戏未响应"。
      // 改成只在任务已完成时取结果，未完成就沿用上一帧的结果。
      if (this.future != null && this.future.isDone()) {
         try {
            this.set = (Set)this.future.get();
         } catch (ExecutionException | InterruptedException interruptedException) {
         } finally {
            this.future = null;
         }
      }

      return this.set;
   }
}
