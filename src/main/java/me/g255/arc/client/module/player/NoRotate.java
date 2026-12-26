package me.g255.arc.client.module.player;

import java.util.Set;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.player.PlayerPositionLookEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementRotation;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoRotate extends ClientModule {
   Setting applyRotate = this.registerSetting(new BooleanSetting("ApplyRotate", "Apply server rotate silent", false));
   float[] module106;
   public static boolean isModule73;

   public NoRotate() {
      super("NoRotate", "Prevents server from forcing rotations", ModuleCategory.PLAYER);
   }

   @EventListener
   public void onPlayerPositionLook(PlayerPositionLookEvent playerPositionLookEvent) {
      playerPositionLookEvent.cancel();
      float event1372 = Managers.movementTracker.computePlayer2();
      float event1373 = Managers.movementTracker.computeEvent33();
      PlayerPositionLookS2CPacket playerPositionLookS2CPacket = playerPositionLookEvent.getPlayerPositionLookS2CPacket();
      Vec3d vec = client.player.getVelocity();
      Set event1374 = playerPositionLookS2CPacket.getFlags();
      PositionFlag positionFlag = PositionFlag.X;
      boolean isEvent238 = event1374.contains(positionFlag);
      event1374 = playerPositionLookS2CPacket.getFlags();
      PositionFlag positionFlag2 = PositionFlag.Y;
      boolean isEvent239 = event1374.contains(positionFlag2);
      event1374 = playerPositionLookS2CPacket.getFlags();
      PositionFlag positionFlag3 = PositionFlag.Z;
      boolean isEvent240 = event1374.contains(positionFlag3);
      double packet318;
      double packet319;
      if (isEvent238) {
         packet319 = vec.getX();
         packet318 = client.player.getX() + playerPositionLookS2CPacket.getX();
         ClientPlayerEntity packet320 = client.player;
         double packet321 = client.player.lastRenderX + playerPositionLookS2CPacket.getX();
         packet320.lastRenderX = packet321;
         ClientPlayerEntity packet322 = client.player;
         double packet323 = client.player.prevX + playerPositionLookS2CPacket.getX();
         packet322.prevX = packet323;
      } else {
         packet319 = 0.0;
         ClientPlayerEntity packet324 = client.player;
         double packet325 = packet318 = playerPositionLookS2CPacket.getX();
         packet324.lastRenderX = packet325;
         client.player.prevX = packet318;
      }

      double packet326;
      double packet327;
      if (isEvent239) {
         packet327 = vec.getY();
         packet326 = client.player.getY() + playerPositionLookS2CPacket.getY();
         ClientPlayerEntity packet328 = client.player;
         double packet329 = client.player.lastRenderY + playerPositionLookS2CPacket.getY();
         packet328.lastRenderY = packet329;
         ClientPlayerEntity packet330 = client.player;
         double packet331 = client.player.prevY + playerPositionLookS2CPacket.getY();
         packet330.prevY = packet331;
      } else {
         packet327 = 0.0;
         ClientPlayerEntity packet332 = client.player;
         double packet333 = packet326 = playerPositionLookS2CPacket.getY();
         packet332.lastRenderY = packet333;
         client.player.prevY = packet326;
      }

      double packet334;
      double packet335;
      if (isEvent240) {
         packet335 = vec.getZ();
         packet334 = client.player.getZ() + playerPositionLookS2CPacket.getZ();
         ClientPlayerEntity packet336 = client.player;
         double packet337 = client.player.lastRenderZ + playerPositionLookS2CPacket.getZ();
         packet336.lastRenderZ = packet337;
         ClientPlayerEntity packet338 = client.player;
         double packet339 = client.player.prevZ + playerPositionLookS2CPacket.getZ();
         packet338.prevZ = packet339;
      } else {
         packet335 = 0.0;
         ClientPlayerEntity packet340 = client.player;
         double packet341 = packet334 = playerPositionLookS2CPacket.getZ();
         packet340.lastRenderZ = packet341;
         client.player.prevZ = packet334;
      }

      float packet342 = playerPositionLookS2CPacket.getYaw();
      float packet343 = playerPositionLookS2CPacket.getPitch();
      event1374 = playerPositionLookS2CPacket.getFlags();
      PositionFlag positionFlag4 = PositionFlag.X_ROT;
      if (event1374.contains(positionFlag4)) {
         event1373 += packet343;
      } else {
         event1373 = packet343;
      }

      event1374 = playerPositionLookS2CPacket.getFlags();
      PositionFlag positionFlag5 = PositionFlag.Y_ROT;
      if (event1374.contains(positionFlag5)) {
         event1372 += packet342;
      } else {
         event1372 = packet342;
      }

      this.module106 = new float[]{event1372, event1373};
      client.player.setPosition(packet318, packet326, packet334);
      double packet344 = packet335;
      double packet345 = packet327;
      double packet346 = packet319;
      client.player.setVelocity(packet346, packet345, packet344);
      ClientPlayNetworkHandler network2 = client.player.networkHandler;
      TeleportConfirmC2SPacket teleportConfirmC2SPacket = new TeleportConfirmC2SPacket(playerPositionLookS2CPacket.getTeleportId());
      network2.sendPacket((Packet)teleportConfirmC2SPacket);
      ClientPlayNetworkHandler network3 = client.player.networkHandler;
      double packet347 = client.player.getX();
      double packet348 = client.player.getY();
      ClientPlayerEntity packet349 = client.player;
      double packet350 = packet348;
      double packet351 = packet347;
      ClientPlayNetworkHandler network4 = network3;
      packet348 = packet349.getZ();
      boolean isPacket61 = Float.isNaN(event1372);
      double packet352 = packet348;
      double entity87 = packet350;
      double entity88 = packet351;
      float entity89;
      if (isPacket61) {
         entity89 = client.player.getYaw();
         packet350 = packet352;
         packet351 = entity87;
         entity88 = entity88;
      } else {
         entity89 = event1372;
         packet350 = packet352;
         packet351 = entity87;
         entity88 = entity88;
      }

      isPacket61 = Float.isNaN(event1373);
      entity89 = entity89;
      packet350 = packet350;
      packet351 = packet351;
      entity88 = entity88;
      float player24;
      if (isPacket61) {
         entity89 = client.player.getPitch();
         player24 = entity89;
         packet350 = packet350;
         packet351 = packet351;
         entity88 = entity88;
      } else {
         entity89 = event1373;
         player24 = entity89;
         packet350 = packet350;
         packet351 = packet351;
         entity88 = entity88;
      }

      ClientPlayNetworkHandler network5 = network4;
      Full event1375 = createEvent54(entity88, packet351, packet350, player24, entity89);
      network5.sendPacket((Packet)event1375);
   }

   @EventListener(priority = -99999)
   public void createEvent13(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if ((Boolean)this.applyRotate.getValue() && this.module106 != null) {
         Managers.movementTracker.computeMouse(new MovementRotation(114514, this.module106[0], this.module106[1]));
         this.module106 = null;
      }
   }

   private static Full createEvent54(double event1376, double event1377, double event1378, float event1379, float event1380) {
      return new Full(event1376, event1377, event1378, event1379, event1380, false);
   }
}
