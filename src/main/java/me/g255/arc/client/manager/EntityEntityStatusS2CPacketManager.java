package me.g255.arc.client.manager;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.world.World;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.model.combat.LastPopTimePops;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class EntityEntityStatusS2CPacketManager {
   private final ConcurrentMap concurrentMap = new ConcurrentHashMap();
   public static boolean isEvent153;

   public EntityEntityStatusS2CPacketManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (Mc.client.world != null) {
         Packet event327 = channelRead0Event.getPacket();
         if (event327 instanceof EntityStatusS2CPacket && ((EntityStatusS2CPacket)event327).getStatus() == 35) {
            EntityStatusS2CPacket event328 = (EntityStatusS2CPacket)event327;
            ClientWorld world2 = Mc.client.world;
            Entity event329 = event328.getEntity((World)world2);
            if (event329 != null && event329.isAlive()) {
               ConcurrentMap concurrentMap2 = this.concurrentMap;
               UUID event330 = event329.getUuid();
               if (concurrentMap2.containsKey(event330)) {
                  ConcurrentMap concurrentMap3 = this.concurrentMap;
                  UUID event331 = event329.getUuid();
                  long packet14 = System.currentTimeMillis();
                  ConcurrentMap concurrentMap4 = this.concurrentMap;
                  long timestamp13 = packet14;
                  UUID timestamp14 = event331;
                  ConcurrentMap concurrentMap5 = concurrentMap3;
                  ConcurrentMap timestamp15 = concurrentMap4;
                  UUID timestamp16 = event329.getUuid();
                  LastPopTimePops lastPopTimePops = new LastPopTimePops(timestamp13, ((LastPopTimePops)timestamp15.get(timestamp16)).getPops() + 1);
                  concurrentMap5.replace(timestamp14, lastPopTimePops);
               } else {
                  ConcurrentMap concurrentMap6 = this.concurrentMap;
                  UUID event332 = event329.getUuid();
                  LastPopTimePops lastPopTimePops2 = new LastPopTimePops(System.currentTimeMillis(), 1);
                  UUID event333 = event332;
                  concurrentMap6.put(event333, lastPopTimePops2);
               }
            }
         }
      }
   }

   @EventListener(priority = Integer.MIN_VALUE)
   public void createEvent36(UpdateDeathEvent updateDeathEvent) {
      ConcurrentMap event334 = this.concurrentMap;
      UUID event335 = updateDeathEvent.getLiving().getUuid();
      event334.remove(event335);
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.concurrentMap.clear();
   }

   public int createEvent37(Entity event336) {
      return ((LastPopTimePops)this.concurrentMap.getOrDefault(event336.getUuid(), new LastPopTimePops(0L, 0))).getPops();
   }

   public long createEvent38(Entity event337) {
      return ((LastPopTimePops)this.concurrentMap.getOrDefault(event337.getUuid(), new LastPopTimePops(-1L, 0))).lastPopTime();
   }
}
