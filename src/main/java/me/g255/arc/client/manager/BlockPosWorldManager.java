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
      EventBusImpl.INSTANCE.rD(this);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.PRE) {
         if (HoleESP.ec().awg()) {
            // 同一时刻只跑一个扫描任务：单个线程池 + 每 tick 提交，
            // 一旦某次扫描超过 50ms 就会无限堆积任务，把 CPU 占满导致整局卡死。
            if (this.future == null || this.future.isDone()) {
               BlockPosManager blockPosManager = new BlockPosManager(this, this.Ax(Mc.client.player.getPos()));
               this.future = this.executorService.submit(blockPosManager);
            }
         }
      }
   }

   public List Ax(Vec3d vec) {
      ArrayList arrayList = new ArrayList();
      double d = Math.ceil(Math.max(5.0, HoleESP.ec().ei()));

      for (double d2 = -d; d2 <= d; d2++) {
         for (double d3 = -d; d3 <= d; d3++) {
            for (double d4 = -d; d4 <= d; d4++) {
               Vec3i vec3i = new Vec3i((int)(vec.getX() + d2), (int)(vec.getY() + d3), (int)(vec.getZ() + d4));
               BlockPos pos = new BlockPos(vec3i);
               arrayList.add(pos);
            }
         }
      }

      return arrayList;
   }

   public BlockPosBoxHelper Ay(BlockPos pos) {
      if (pos.getY() == Mc.client.world.getBottomY() && !BlockUtils.TP(pos)) {
         return new BlockPosBoxHelper(pos, ObsidianObsidianBedrockMode.VOID, new BlockPos[0]);
      }

      int n = 0;
      int n2 = 0;
      if (!CollisionUtils.aiw(pos)) {
         return null;
      }

      BlockPos pos2 = pos.add(-1, 0, 0);
      BlockPos pos3 = pos.add(0, 0, -1);
      if (BlockUtils.TR(pos2)) {
         n++;
      } else if (BlockUtils.TP(pos2)) {
         n2++;
      }

      if (BlockUtils.TR(pos3)) {
         n++;
      } else if (BlockUtils.TP(pos3)) {
         n2++;
      }

      if (n + n2 < 2) {
         return null;
      }

      BlockPos pos4 = pos.add(0, 0, 1);
      BlockPos pos5 = pos.add(1, 0, 0);
      boolean flag = Mc.client.world.isAir(pos4);
      boolean flag2 = Mc.client.world.isAir(pos5);
      if (flag && flag2) {
         BlockPos pos6 = pos.add(1, 0, 1);
         if (!Mc.client.world.isAir(pos6)) {
            return null;
         }

         BlockPos[] poss = new BlockPos[]{pos.add(-1, 0, 1), pos.add(0, 0, 2), pos.add(1, 0, 2), pos.add(2, 0, 1), pos.add(2, 0, 0), pos.add(1, 0, -1)};
         for (BlockPos pos7 : poss) {
            if (BlockUtils.TR(pos7)) {
               n++;
            } else if (BlockUtils.TP(pos7)) {
               n2++;
            }
         }

         if (n != 8 && n2 != 8 && n + n2 != 8) {
            return null;
         }

         BlockPosBoxHelper blockPosBoxHelper = new BlockPosBoxHelper(pos, a(n, n2, 8), new BlockPos[]{pos2, pos3, pos4, pos5, pos6});
         blockPosBoxHelper.aei(poss);
         return blockPosBoxHelper;
      }

      if (flag && CollisionUtils.aiw(pos4)) {
         BlockPos[] poss2 = new BlockPos[]{pos.add(-1, 0, 1), pos.add(0, 0, 2), pos.add(1, 0, 1), pos.add(1, 0, 0)};
         for (BlockPos pos8 : poss2) {
            if (BlockUtils.TR(pos8)) {
               n++;
            } else if (BlockUtils.TP(pos8)) {
               n2++;
            }
         }

         if (n != 6 && n2 != 6 && n + n2 != 6) {
            return null;
         }

         BlockPosBoxHelper blockPosBoxHelper2 = new BlockPosBoxHelper(pos, a(n, n2, 6), new BlockPos[]{pos2, pos3, pos4});
         blockPosBoxHelper2.aei(poss2);
         return blockPosBoxHelper2;
      }

      if (flag2 && CollisionUtils.aiw(pos5)) {
         BlockPos[] poss3 = new BlockPos[]{pos.add(0, 0, 1), pos.add(1, 0, 1), pos.add(2, 0, 0), pos.add(1, 0, -1)};
         for (BlockPos pos9 : poss3) {
            if (BlockUtils.TR(pos9)) {
               n++;
            } else if (BlockUtils.TP(pos9)) {
               n2++;
            }
         }

         if (n != 6 && n2 != 6 && n + n2 != 6) {
            return null;
         }

         BlockPosBoxHelper blockPosBoxHelper3 = new BlockPosBoxHelper(pos, a(n, n2, 6), new BlockPos[]{pos2, pos3, pos5});
         blockPosBoxHelper3.aei(poss3);
         return blockPosBoxHelper3;
      }

      if (BlockUtils.TR(pos4)) {
         n++;
      } else if (BlockUtils.TP(pos4)) {
         n2++;
      }

      if (BlockUtils.TR(pos5)) {
         n++;
      } else if (BlockUtils.TP(pos5)) {
         n2++;
      }

      if (n != 4 && n2 != 4 && n + n2 != 4) {
         return null;
      }

      return new BlockPosBoxHelper(pos, a(n, n2, 4), new BlockPos[]{pos2, pos3, pos4, pos5});
   }

   private static ObsidianObsidianBedrockMode a(int n, int n2, int n3) {
      if (n == n3) {
         return ObsidianObsidianBedrockMode.OBSIDIAN;
      }

      return n2 == n3 ? ObsidianObsidianBedrockMode.BEDROCK : ObsidianObsidianBedrockMode.OBSIDIAN_BEDROCK;
   }

   public Set Az() {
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
