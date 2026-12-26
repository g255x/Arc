package me.g255.arc.client.manager;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;

public class EntityEntityTrackerUpdateS2CPacketHelper {
   private final List list = new CopyOnWriteArrayList();
   public static boolean isEvent154;

   public EntityEntityTrackerUpdateS2CPacketHelper() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
       List list;
       int event338;
       if (Mc.client.player == null || Mc.client.world == null) {
           return;
       }
       Packet packet = channelRead0Event.getPacket();
       if (!(packet instanceof EntityTrackerUpdateS2CPacket)) return;
       try {
           event338 = ((EntityTrackerUpdateS2CPacket)packet).id();
       }
       catch (Throwable throwable) {
           throw new MatchException(throwable.toString(), throwable);
       }
       final List event339 = list = ((EntityTrackerUpdateS2CPacket)packet).trackedValues();
       final int event340 = event338;
       EntityEntityTrackerUpdateS2CPacketHelper entityEntityTrackerUpdateS2CPacketHelper = this;
       Runnable runnable = new Runnable(){

           @Override
           public void run() {
               EntityEntityTrackerUpdateS2CPacketHelper.this.computeMovement3(event340, event339);
           }
       };
       Mc.client.execute(runnable);
   }

   public boolean isPacket10(Entity packet15) {
      return this.list.contains(packet15);
   }

   public Box computePacket3(Entity packet16) {
      EntityPose entityPose = EntityPose.SWIMMING;
      EntityDimensions vector12 = packet16.getDimensions(entityPose);
      Vec3d vec = packet16.getPos();
      return vector12.getBoxAt(vec);
   }

   void computeMovement3(int movement35, List movement36) {
      Entity movement37 = Mc.client.world.getEntityById(movement35);
      if (movement37 instanceof PlayerEntity) {
         Iterator movement38 = movement36.iterator();

         while (movement38.hasNext()) {
            SerializedEntry serializedEntry = (SerializedEntry)movement38.next();
            TrackedData movement39 = movement37.getDataTracker().entries[serializedEntry.id()].getData();
            TrackedData trackedData = Entity.POSE;
            if (movement39.equals(trackedData)) {
               if (!serializedEntry.value().equals(EntityPose.SWIMMING)) {
                  this.list.remove(movement37);
               } else if (!this.list.contains(movement37)) {
                  this.list.add(movement37);
               }
            }
         }
      }
   }
}
