package me.g255.arc.client.utils.player;

import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.world.SetPositionVanillaMode;
import me.g255.arc.client.utils.world.Vec3dLivingUtils;

public class Vec3dPlayerUtils {
   public static void setPacket3(Vec3d vec, SetPositionVanillaMode setPositionVanillaMode) {
      switch ((SetPositionVanillaMode)setPositionVanillaMode) {
         case SetPosition:
            ClientPlayNetworkHandler network2 = Mc.client.player.networkHandler;
            PositionAndOnGround positionAndOnGround = createPosition(vec.getX(), vec.getY(), vec.getZ());
            network2.sendPacket((Packet)positionAndOnGround);
            Mc.client.player.setPosition(vec);
            ClientPlayerEntity packet380 = Mc.client.player;
            double packet381 = vec.getX();
            packet380.lastX = packet381;
            ClientPlayerEntity packet382 = Mc.client.player;
            double packet383 = vec.getY();
            packet382.lastBaseY = packet383;
            ClientPlayerEntity packet384 = Mc.client.player;
            double packet385 = vec.getZ();
            packet384.lastZ = packet385;
            break;
         case Vanilla:
            setPacket4(vec);
            Mc.client.player.setPosition(vec);
            ClientPlayerEntity position435 = Mc.client.player;
            double position436 = vec.getX();
            position435.lastX = position436;
            position435 = Mc.client.player;
            double position437 = vec.getY();
            position435.lastBaseY = position437;
            position435 = Mc.client.player;
            double position438 = vec.getZ();
            position435.lastZ = position438;
            break;
         case POSITION:
            ArrayList position439 = Vec3dLivingUtils.createPosition52(Mc.client.player.getPos(), vec);
            Consumer consumer = new Consumer() {
               @Override
               public void accept(Object setPositionVanillaMode) {
                  Vec3dPlayerUtils.setPacket5((Vec3d)setPositionVanillaMode);
               }
            };
            position439.forEach(consumer);
      }
   }

   public static void setPacket4(Vec3d vec) {
      int packet386 = (int)Math.ceil(Mc.client.player.getPos().distanceTo(vec) / 10.0) - 1;

      for (int index270 = 0; index270 < packet386; index270++) {
         ClientPlayNetworkHandler packet387 = Mc.client.getNetworkHandler();
         OnGroundOnly onGroundOnly = createChat();
         packet387.sendPacket((Packet)onGroundOnly);
      }

      ClientPlayNetworkHandler network2 = Mc.client.getNetworkHandler();
      PositionAndOnGround positionAndOnGround = createPosition(vec.x, vec.y, vec.z);
      network2.sendPacket((Packet)positionAndOnGround);
   }

   static void setPacket5(Vec3d vec) {
      ClientPlayNetworkHandler packet388 = Mc.client.player.networkHandler;
      PositionAndOnGround positionAndOnGround = createPosition(vec.getX(), vec.getY(), vec.getZ());
      packet388.sendPacket((Packet)positionAndOnGround);
      Mc.client.player.setPosition(vec);
      ClientPlayerEntity packet389 = Mc.client.player;
      double packet390 = vec.getX();
      packet389.lastX = packet390;
      ClientPlayerEntity packet391 = Mc.client.player;
      double packet392 = vec.getY();
      packet391.lastBaseY = packet392;
      ClientPlayerEntity packet393 = Mc.client.player;
      double packet394 = vec.getZ();
      packet393.lastZ = packet394;
   }

   private static OnGroundOnly createChat() {
      return new OnGroundOnly(true);
   }

   private static PositionAndOnGround createPosition(double position440, double position441, double position442) {
      return new PositionAndOnGround(position440, position441, position442, true);
   }
}
