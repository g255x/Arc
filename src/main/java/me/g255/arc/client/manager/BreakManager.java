package me.g255.arc.client.manager;

import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.utils.player.StackStateUtils;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.PlayerBlockPosHelper;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class BreakManager {
   public static double module2 = 1.0;
   public final ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
   public final ConcurrentHashMap concurrentHashMap2 = new ConcurrentHashMap();
   public static boolean isEvent152;
   private static final long event101 = 0L;

   public BreakManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.concurrentHashMap.clear();
      this.concurrentHashMap2.clear();
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() != EventPhase.EVENT) {
         module2 = HitResultWorldHelper.getInstance().getSetting13();
         if (Mc.client.player != null && Mc.client.world != null) {
            Iterator event316 = this.concurrentHashMap2.keySet().iterator();

            while (event316.hasNext()) {
               int event317 = (Integer)event316.next();
               ConcurrentHashMap event318 = this.concurrentHashMap2;
               Integer integer = event317;
               PlayerBlockPosHelper playerBlockPosHelper = (PlayerBlockPosHelper)event318.get(integer);
               if (playerBlockPosHelper != null && playerBlockPosHelper.createPosition7() != null) {
                  BlockPos movement34 = playerBlockPosHelper.pos;
                  if (!Mc.client.world.isAir(movement34) && !playerBlockPosHelper.stopwatchImpl.hasElapsed(playerBlockPosHelper.position13 + 400.0)) {
                     continue;
                  }
               }

               event318 = this.concurrentHashMap2;
               Integer integer2 = event317;
               event318.remove(integer2);
            }

            event316 = this.concurrentHashMap.values().iterator();

            while (event316.hasNext()) {
               PlayerBlockPosHelper playerBlockPosHelper2 = (PlayerBlockPosHelper)event316.next();
               playerBlockPosHelper2.position13 = Math.max(StackStateUtils.getWidget15(playerBlockPosHelper2.pos, false), 50.0);
               if (BlockUtils.isPosition24(playerBlockPosHelper2.pos)) {
                  playerBlockPosHelper2.isPosition66 = false;
                  playerBlockPosHelper2.isPosition65 = true;
               } else {
                  BlockPos position34 = playerBlockPosHelper2.pos;
                  if (Mc.client.world.isAir(position34)) {
                     playerBlockPosHelper2.isPosition66 = true;
                     playerBlockPosHelper2.isPosition65 = false;
                  } else if (!playerBlockPosHelper2.isPosition66 && playerBlockPosHelper2.stopwatchImpl.hasElapsed(playerBlockPosHelper2.position13 + 400.0)) {
                     playerBlockPosHelper2.isPosition65 = true;
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (Mc.client.player != null && Mc.client.world != null) {
         Packet event319 = channelRead0Event.getPacket();
         if (event319 instanceof BlockBreakingProgressS2CPacket) {
            BlockBreakingProgressS2CPacket blockBreakingProgressS2CPacket = (BlockBreakingProgressS2CPacket)event319;
            if (((BlockBreakingProgressS2CPacket)event319).getPos() == null) {
               return;
            }

            PlayerBlockPosHelper playerBlockPosHelper = new PlayerBlockPosHelper(
               ((BlockBreakingProgressS2CPacket)event319).getPos(), ((BlockBreakingProgressS2CPacket)event319).getEntityId(), false
            );
            if (playerBlockPosHelper.createPosition7() == null) {
               return;
            }

            Vec3d packet6 = playerBlockPosHelper.createPosition7().getEyePos();
            Vec3d vec = blockBreakingProgressS2CPacket.getPos().toCenterPos();
            if (packet6.squaredDistanceTo(vec) > 49.0) {
               return;
            }

            if (blockBreakingProgressS2CPacket.getProgress() != 255) {
               if (blockBreakingProgressS2CPacket.getProgress() != 0) {
                  ConcurrentHashMap concurrentHashMap3 = this.concurrentHashMap2;
                  Integer integer = blockBreakingProgressS2CPacket.getEntityId();
                  PlayerBlockPosHelper playerBlockPosHelper2 = (PlayerBlockPosHelper)concurrentHashMap3.get(integer);
                  if (playerBlockPosHelper2 != null) {
                     playerBlockPosHelper2.pos = blockBreakingProgressS2CPacket.getPos();
                  } else if (!BlockUtils.isPosition24(blockBreakingProgressS2CPacket.getPos())) {
                     ConcurrentHashMap concurrentHashMap4 = this.concurrentHashMap2;
                     Integer integer2 = blockBreakingProgressS2CPacket.getEntityId();
                     PlayerBlockPosHelper playerBlockPosHelper3 = new PlayerBlockPosHelper(blockBreakingProgressS2CPacket.getPos(), blockBreakingProgressS2CPacket.getEntityId(), true);
                     Integer integer3 = integer2;
                     concurrentHashMap4.put(integer3, playerBlockPosHelper3);
                  }

                  return;
               }

               ConcurrentHashMap concurrentHashMap5 = this.concurrentHashMap2;
               Integer integer4 = blockBreakingProgressS2CPacket.getEntityId();
               PlayerBlockPosHelper playerBlockPosHelper4 = (PlayerBlockPosHelper)concurrentHashMap5.get(integer4);
               if (playerBlockPosHelper4 != null) {
                  BlockPos packet7 = playerBlockPosHelper4.pos;
                  BlockPos packet8 = blockBreakingProgressS2CPacket.getPos();
                  if (packet7.equals(packet8)) {
                     return;
                  }
               }
            }

            ConcurrentHashMap concurrentHashMap6 = this.concurrentHashMap;
            Integer integer5 = blockBreakingProgressS2CPacket.getEntityId();
            PlayerBlockPosHelper playerBlockPosHelper5 = (PlayerBlockPosHelper)concurrentHashMap6.get(integer5);
            if (playerBlockPosHelper5 != null && !playerBlockPosHelper5.isPosition65) {
               BlockPos packet9 = playerBlockPosHelper5.pos;
               BlockPos packet10 = blockBreakingProgressS2CPacket.getPos();
               if (packet9.equals(packet10)) {
                  return;
               }
            }

            ConcurrentHashMap concurrentHashMap7 = this.concurrentHashMap;
            Integer integer6 = blockBreakingProgressS2CPacket.getEntityId();
            concurrentHashMap7.put(integer6, playerBlockPosHelper);
            ConcurrentHashMap concurrentHashMap8 = this.concurrentHashMap2;
            Integer integer7 = blockBreakingProgressS2CPacket.getEntityId();
            if (!concurrentHashMap8.containsKey(integer7) && !BlockUtils.isPosition24(blockBreakingProgressS2CPacket.getPos())) {
               ConcurrentHashMap concurrentHashMap9 = this.concurrentHashMap2;
               Integer packet11 = blockBreakingProgressS2CPacket.getEntityId();
               PlayerBlockPosHelper playerBlockPosHelper6 = new PlayerBlockPosHelper(blockBreakingProgressS2CPacket.getPos(), blockBreakingProgressS2CPacket.getEntityId(), true);
               Integer integer8 = packet11;
               concurrentHashMap9.put(integer8, playerBlockPosHelper6);
            }
         }
      }
   }

   public boolean isPacket11(BlockPos packet12) {
      Iterator packet13 = this.concurrentHashMap.values().iterator();

      while (packet13.hasNext()) {
         PlayerBlockPosHelper playerBlockPosHelper = (PlayerBlockPosHelper)packet13.next();
         if (playerBlockPosHelper.createPosition7() != null) {
            Vec3d firstDistance = playerBlockPosHelper.createPosition7().getEyePos();
            Vec3d vec = packet12.toCenterPos();
            if (!(firstDistance.distanceTo(vec) > 7.0) && !playerBlockPosHelper.isPosition65 && playerBlockPosHelper.pos.equals(packet12) && playerBlockPosHelper.stopwatchImpl.getElapsedTime() / playerBlockPosHelper.position13 > 0.6F) {
               return true;
            }
         }
      }

      return false;
   }

   public PlayerBlockPosHelper computeDistance6(BlockPos tempDistance) {
      Iterator newDistance = this.concurrentHashMap.values().iterator();

      while (newDistance.hasNext()) {
         PlayerBlockPosHelper playerBlockPosHelper = (PlayerBlockPosHelper)newDistance.next();
         if (playerBlockPosHelper.createPosition7() != null) {
            Vec3d oldDistance = playerBlockPosHelper.createPosition7().getEyePos();
            Vec3d vec = tempDistance.toCenterPos();
            if (!(oldDistance.distanceTo(vec) > 7.0) && !playerBlockPosHelper.isPosition65 && playerBlockPosHelper.pos.equals(tempDistance)) {
               return playerBlockPosHelper;
            }
         }
      }

      return null;
   }

   public boolean isDistance9(BlockPos distance2) {
      boolean prevIsDistance;
      if (!this.isDistance10(distance2) && !this.isPosition22(distance2)) {
         prevIsDistance = false;
      } else {
         prevIsDistance = true;
      }

      return prevIsDistance;
   }

   public boolean isDistance10(BlockPos distance3) {
      Iterator distance4 = this.concurrentHashMap.values().iterator();

      while (distance4.hasNext()) {
         PlayerBlockPosHelper playerBlockPosHelper = (PlayerBlockPosHelper)distance4.next();
         if (playerBlockPosHelper.createPosition7() != null) {
            Vec3d distance5 = playerBlockPosHelper.createPosition7().getEyePos();
            Vec3d vec = distance3.toCenterPos();
            if (!(distance5.distanceTo(vec) > 7.0) && !playerBlockPosHelper.isPosition65 && playerBlockPosHelper.pos.equals(distance3)) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean isDistance11(BlockPos distance6, double distance7) {
      boolean currentIsDistance;
      if (this.isPosition22(distance6) && BlockPosBoxMultitask.createSetting74().blockPosPlayerHelper2.module177 > distance7) {
         currentIsDistance = true;
      } else {
         currentIsDistance = false;
      }

      return currentIsDistance;
   }

   public boolean isPosition22(BlockPos position35) {
      BlockPosBoxMultitask blockPosBoxMultitask = BlockPosBoxMultitask.createSetting74();
      BlockPos position36;
      boolean isPosition72;
      if (blockPosBoxMultitask.isEnabled() && (position36 = blockPosBoxMultitask.computeSetting25()) != null && position36.equals(position35)) {
         isPosition72 = true;
      } else {
         isPosition72 = false;
      }

      return isPosition72;
   }
}
