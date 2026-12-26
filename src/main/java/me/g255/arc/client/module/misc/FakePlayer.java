package me.g255.arc.client.module.misc;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.movement.PushAwayFromEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.model.movement.YawPitch;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.player.PlayerWorldOtherClientPlayerEntity;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.setting.StringSetting;
import me.g255.arc.client.utils.world.Vec3dEntityUtils;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class FakePlayer extends ClientModule {
   Setting name = this.registerSetting(createStringSetting("Name", "Fake player's name"));
   Setting damage = this.registerSetting(new BooleanSetting("Damage", "Allow you damage fakeplayer", true));
   Setting assumeBestArmor = this.registerSetting(new BooleanSetting("AssumeBestArmor", "Assumes Prot 0 armor is max armor", false));
   Setting recordSetting = this.registerSetting(new BooleanSetting("Record", "Record your movement", false));
   Setting module54 = this.registerSetting(new BooleanSetting("Play", "Play the saved movement", false));
   final List list = new ArrayList();
   int module53;
   boolean isModule42 = false;
   private PlayerWorldOtherClientPlayerEntity playerWorldOtherClientPlayerEntity;
   public static boolean isModule41;

   public FakePlayer() {
      super("FakePlayer", "Spawns an indestructible client-side player", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if ((Boolean)this.recordSetting.getValue() != this.isModule42 && (Boolean)this.recordSetting.getValue()) {
            this.list.clear();
         }

         this.isModule42 = (Boolean)this.recordSetting.getValue();
         if ((Boolean)this.recordSetting.getValue()) {
            List setting479 = this.list;
            YawPitch yawPitch = new YawPitch(client.player.getX(), client.player.getY(), client.player.getZ(), client.player.getYaw(), client.player.getPitch());
            setting479.add(yawPitch);
         }

         if ((Boolean)this.module54.getValue() && !this.list.isEmpty()) {
            this.module53++;
            if (this.module53 >= this.list.size()) {
               this.module53 = 0;
            }

            int otherPitch = this.module53;
            YawPitch yawPitch2 = (YawPitch)this.list.get(otherPitch);
            PlayerWorldOtherClientPlayerEntity playerWorldOtherClientPlayerEntity2 = this.playerWorldOtherClientPlayerEntity;
            float nextPitch = yawPitch2.getYaw();
            playerWorldOtherClientPlayerEntity2.setYaw(nextPitch);
            playerWorldOtherClientPlayerEntity2 = this.playerWorldOtherClientPlayerEntity;
            float targetPitch = yawPitch2.pitch();
            playerWorldOtherClientPlayerEntity2.setPitch(targetPitch);
            playerWorldOtherClientPlayerEntity2 = this.playerWorldOtherClientPlayerEntity;
            float currentPitch = yawPitch2.getYaw();
            playerWorldOtherClientPlayerEntity2.setHeadYaw(currentPitch);
            playerWorldOtherClientPlayerEntity2 = this.playerWorldOtherClientPlayerEntity;
            double firstPitch = yawPitch2.x();
            double tempPitch = yawPitch2.z();
            double newPitch = yawPitch2.y();
            double oldPitch = firstPitch;
            playerWorldOtherClientPlayerEntity2.updateTrackedPosition(oldPitch, newPitch, tempPitch);
            playerWorldOtherClientPlayerEntity2 = this.playerWorldOtherClientPlayerEntity;
            firstPitch = yawPitch2.x();
            double pitch2 = yawPitch2.y();
            double pitch3 = yawPitch2.z();
            float pitch4 = yawPitch2.pitch();
            float pitch5 = yawPitch2.getYaw();
            double pitch6 = pitch3;
            double pitch7 = pitch2;
            double pitch8 = firstPitch;
            playerWorldOtherClientPlayerEntity2.updateTrackedPositionAndAngles(pitch8, pitch7, pitch6, pitch5, pitch4, 3);
         }
      }
   }

   @Override
   public void onDisable() {
      if (client.player != null && client.world != null) {
         this.playerWorldOtherClientPlayerEntity = createSetting54(client.player, (String)this.name.getValue());
         this.playerWorldOtherClientPlayerEntity.setEntity();
      }
   }

   @Override
   public void enable() {
      if (this.playerWorldOtherClientPlayerEntity != null) {
         this.playerWorldOtherClientPlayerEntity.setEntity2();
         this.playerWorldOtherClientPlayerEntity = null;
      }
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.playerWorldOtherClientPlayerEntity = null;
      this.disable();
   }

   @EventListener
   public void onPushAwayFrom(PushAwayFromEvent pushAwayFromEvent) {
      Entity event978 = pushAwayFromEvent.getEntity();
      ClientPlayerEntity event979 = client.player;
      if (event978.equals(event979)) {
         event978 = pushAwayFromEvent.getEntity2();
         PlayerWorldOtherClientPlayerEntity playerWorldOtherClientPlayerEntity2 = this.playerWorldOtherClientPlayerEntity;
         if (event978.equals(playerWorldOtherClientPlayerEntity2)) {
            pushAwayFromEvent.setCancelled(true);
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if ((Boolean)this.damage.getValue() && this.playerWorldOtherClientPlayerEntity != null && this.playerWorldOtherClientPlayerEntity.hurtTime <= 0) {
         Packet anchor51 = channelRead0Event.getPacket();
         if (anchor51 instanceof ExplosionS2CPacket) {
            Vec3d anchor52 = new Vec3d(((ExplosionS2CPacket)anchor51).getX(), ((ExplosionS2CPacket)anchor51).getY(), ((ExplosionS2CPacket)anchor51).getZ());
            Vec3d vec = this.playerWorldOtherClientPlayerEntity.getPos();
            if (Math.sqrt(anchor52.squaredDistanceTo(vec)) > 10.0) {
               return;
            }

            ClientWorld world2 = client.world;
            Mutable mutable = new Mutable(((ExplosionS2CPacket)anchor51).getX(), ((ExplosionS2CPacket)anchor51).getY(), ((ExplosionS2CPacket)anchor51).getZ());
            double anchor53;
            if (world2.getBlockState((BlockPos)mutable).getBlock() == Blocks.RESPAWN_ANCHOR) {
               anchor53 = Vec3dEntityUtils.createDistance18(
                  this.playerWorldOtherClientPlayerEntity,
                  new Vec3d(((ExplosionS2CPacket)anchor51).getX(), ((ExplosionS2CPacket)anchor51).getY(), ((ExplosionS2CPacket)anchor51).getZ()),
                  false,
                  10.0F,
                  0,
                  (Boolean)this.assumeBestArmor.getValue()
               );
            } else {
               anchor53 = Vec3dEntityUtils.getConfig6(
                  this.playerWorldOtherClientPlayerEntity,
                  new Vec3d(((ExplosionS2CPacket)anchor51).getX(), ((ExplosionS2CPacket)anchor51).getY(), ((ExplosionS2CPacket)anchor51).getZ()),
                  (Boolean)this.assumeBestArmor.getValue()
               );
            }

            MinecraftClient client2 = client;
            final double packet200 = anchor53;
            final FakePlayer fakePlayer = this;
            Runnable runnable = new Runnable() {
               @Override
               public void run() {
                  fakePlayer.setEvent3(packet200);
               }
            };
            client2.execute(runnable);
         }
      }
   }

   void setEvent3(double event980) {
      PlayerWorldOtherClientPlayerEntity event981 = this.playerWorldOtherClientPlayerEntity;
      DamageSource damageSource = client.world.getDamageSources().generic();
      event981.onDamaged(damageSource);
      if (this.playerWorldOtherClientPlayerEntity.getHealth() > event980) {
         event981 = this.playerWorldOtherClientPlayerEntity;
         float event982 = (float)(this.playerWorldOtherClientPlayerEntity.getHealth() - event980);
         event981.setHealth(event982);
      } else {
         EntityStatusS2CPacket entityStatusS2CPacket = createSetting52(this.playerWorldOtherClientPlayerEntity);
         ChannelRead0Event channelRead0Event = new ChannelRead0Event(client.getNetworkHandler(), entityStatusS2CPacket);
         EventBusImpl.INSTANCE.computeEvent2(channelRead0Event);
         if (!channelRead0Event.isCancelled()) {
            EntityStatusS2CPacket entityStatusS2CPacket2 = entityStatusS2CPacket;
            ClientPlayNetworkHandler network2 = client.getNetworkHandler();
            entityStatusS2CPacket2.apply((ClientPlayPacketListener)network2);
         }
      }
   }

   private static PlayerWorldOtherClientPlayerEntity createSetting54(PlayerEntity setting480, String str) {
      return new PlayerWorldOtherClientPlayerEntity(setting480, str, true);
   }

   private static StringSetting createStringSetting(String str, String setting481) {
      return new StringSetting(str, setting481, "FakePlayer");
   }

   private static EntityStatusS2CPacket createSetting52(Entity setting482) {
      return new EntityStatusS2CPacket(setting482, (byte)35);
   }
}
