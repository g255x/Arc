package me.g255.arc.client.manager;

import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.utils.SprintPacketModeSwitchMap;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Vec3dPlayerHelper {
   private double event130;
   private double event131;
   private double event132;
   private BlockPos pos;
   private boolean isEvent161;
   private boolean isEvent162;
   private boolean isEvent163;
   public static boolean isEvent160;

   public Vec3dPlayerHelper() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   public void createEvent6(Vec3d vec) {
      this.setPosition2(vec.getX(), vec.getY(), vec.getZ());
   }

   public void createEvent7(double event390, double event391, double event392, float event393, float event394) {
      this.setPosition3(event390, event391, event392);
      Managers.serverManager.sendPacket('\uf560', new Full(event390, event391, event392, event393, event394, this.isFlag8()));
   }

   public void setPosition2(double position37, double position38, double position39) {
      this.setPosition3(position37, position38, position39);
      Managers.serverManager.sendPacket('\uf560', new PositionAndOnGround(position37, position38, position39, this.isFlag8()));
   }

   public void setPosition3(double position40, double position41, double position42) {
      if (Mc.client.player.isRiding()) {
         Mc.client.player.getVehicle().setPosition(position40, position41, position42);
      } else {
         Mc.client.player.setPosition(position40, position41, position42);
      }
   }

   public void setPosition4(double position43, double position44) {
      this.setPosition2(position43, this.event131, position44);
   }

   public void setPosition5(double position45) {
      this.setPosition2(this.event130, position45, this.event132);
   }

   public Vec3d createVector4() {
      return new Vec3d(this.getAmount(), this.computePosition(), this.computePosition2());
   }

   public Vec3d createVector5() {
      Vec3d vector13 = this.createVector4();
      double vector14 = Mc.client.player.getStandingEyeHeight();
      return vector13.add(0.0, vector14, 0.0);
   }

   public final Vec3d createVector6() {
      double vector15 = MathHelper.lerp(1.0, Mc.client.player.prevX, this.getAmount());
      double vector16 = MathHelper.lerp(1.0, Mc.client.player.prevY, this.computePosition()) + Mc.client.player.getStandingEyeHeight();
      double vector17 = MathHelper.lerp(1.0, Mc.client.player.prevZ, this.computePosition2());
      return new Vec3d(vector15, vector16, vector17);
   }

   public double createVector7(Entity vector18) {
      float vector19 = (float)(this.getAmount() - vector18.getX());
      float vector20 = (float)(this.computePosition() - vector18.getY());
      float vector21 = (float)(this.computePosition2() - vector18.getZ());
      return MathHelper.squaredMagnitude(vector19, vector20, vector21);
   }

   public double createEvent8(Entity event395) {
      Vec3d vec = this.createVector6();
      float event396 = (float)(vec.getX() - event395.getX());
      float event397 = (float)(vec.getY() - event395.getY());
      float event398 = (float)(vec.getZ() - event395.getZ());
      return MathHelper.squaredMagnitude(event396, event397, event398);
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (Mc.client.player != null && Mc.client.world != null) {
         Packet event399 = sendImmediatelyEvent.getPacket();
         if (event399 instanceof PlayerMoveC2SPacket) {
            this.isEvent163 = ((PlayerMoveC2SPacket)event399).isOnGround();
            if (((PlayerMoveC2SPacket)event399).changesPosition()) {
               PlayerMoveC2SPacket event400 = (PlayerMoveC2SPacket)event399;
               double event401 = this.event130;
               this.event130 = event400.getX(event401);
               event400 = (PlayerMoveC2SPacket)event399;
               double event402 = this.event131;
               this.event131 = event400.getY(event402);
               event400 = (PlayerMoveC2SPacket)event399;
               double event403 = this.event132;
               this.event132 = event400.getZ(event403);
               this.pos = BlockPos.ofFloored(this.event130, this.event131, this.event132);
            }
         } else {
            event399 = sendImmediatelyEvent.getPacket();
            if (event399 instanceof ClientCommandC2SPacket) {
               switch (SprintPacketModeSwitchMap.packet4[((ClientCommandC2SPacket)event399).getMode().ordinal()]) {
                  case 1:
                     this.isEvent162 = true;
                     break;
                  case 2:
                     this.isEvent162 = false;
                     break;
                  case 3:
                     this.isEvent161 = true;
                     break;
                  case 4:
                     this.isEvent161 = false;
               }
            }
         }
      }
   }

   public double getAmount() {
      return this.event130;
   }

   public double computePosition() {
      return this.event131;
   }

   public double computePosition2() {
      return this.event132;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public boolean isPosition5() {
      return this.isEvent161;
   }

   public boolean isPosition6() {
      return this.isEvent162;
   }

   public boolean isFlag8() {
      return this.isEvent163;
   }
}
