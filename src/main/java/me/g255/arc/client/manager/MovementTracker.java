package me.g255.arc.client.manager;

import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.event.movement.Jump_getYawEvent;
import me.g255.arc.client.event.movement.TravelRotationEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.event.network.SendMovementPacketsTailEvent;
import me.g255.arc.client.event.player.GetRotationVectorHookEvent;
import me.g255.arc.client.model.player.DisableLimitMode;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.utils.movement.MovementState;
import me.g255.arc.client.utils.movement.MovementRotation;
import me.g255.arc.client.utils.movement.BaritoneUtils;
import me.g255.arc.client.utils.player.PlayerMathHelperUtils;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class MovementTracker {
   public boolean isModule11;
   public String text = "Arc";
   private float event106;
   private float event107;
   private double event108 = Double.NaN;
   private double event109 = Double.NaN;
   private double event110 = Double.NaN;
   private MovementRotation unidentifiedHelper21;
   private boolean isEvent156;
   private float event111;
   private float event112;
   private boolean isEvent157;
   public static boolean isEvent155;
   private static final String event105 = "Arc";

   public MovementTracker() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.event106 = 0.0F;
      this.event107 = 0.0F;
      this.event108 = Double.NaN;
      this.event109 = Double.NaN;
      this.event110 = Double.NaN;
      this.unidentifiedHelper21 = null;
      this.isEvent156 = false;
      this.isEvent157 = false;
   }

   @EventListener(priority = 99999)
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         this.isModule11 = HitResultWorldHelper.getInstance().isSetting12();
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (Mc.client.player != null && Mc.client.world != null) {
         Packet event356 = sendImmediatelyEvent.getPacket();
         if (event356 instanceof PlayerMoveC2SPacket) {
            if (((PlayerMoveC2SPacket)event356).changesPosition()) {
               PlayerMoveC2SPacket event357 = (PlayerMoveC2SPacket)event356;
               double event358 = this.event108;
               this.event108 = event357.getX(event358);
               event357 = (PlayerMoveC2SPacket)event356;
               double event359 = this.event109;
               this.event109 = event357.getY(event359);
               event357 = (PlayerMoveC2SPacket)event356;
               double event360 = this.event110;
               this.event110 = event357.getZ(event360);
            }

            if (((PlayerMoveC2SPacket)event356).changesLook()) {
               PlayerMoveC2SPacket playerMoveC2SPacket = (PlayerMoveC2SPacket)event356;
               float event361 = this.event106;
               this.event106 = playerMoveC2SPacket.getYaw(event361);
               playerMoveC2SPacket = (PlayerMoveC2SPacket)event356;
               float event362 = this.event107;
               this.event107 = playerMoveC2SPacket.getPitch(event362);
               PlayerMathHelperUtils.getPlayer6(this.event106, this.event107);
            }
         }
      }
   }

   @EventListener(priority = Integer.MIN_VALUE)
   public void computeEvent29(TickEntitiesPreEvent tickEntitiesPreEvent) {
      MovementTracker event363 = this;

      try {
         event363.text.isEmpty();
         Managers.movementTracker = null;
         Managers.serverManager = null;
      } catch (Exception exception) {
      }

      if ((this.event106 != Mc.client.player.lastYaw || this.event107 != Mc.client.player.lastPitch) && HitResultWorldHelper.getInstance().getSetting14() != DisableLimitMode.Disable) {
         ServerManager serverManager2 = Managers.serverManager;
         Full movement44 = new Full(this.computePlayer3(), this.computePlayer4(), this.computePlayer5(), Mc.client.player.lastYaw, Mc.client.player.lastPitch, Mc.client.player.isOnGround());
         serverManager2.sendPacket('\uf560', movement44);
      }

      if (this.isModule11 && Bootstrap.isMouse() && BaritoneUtils.isMovement7()) {
         this.unidentifiedHelper21 = null;
      }

      if (this.unidentifiedHelper21 == null) {
         this.isEvent156 = false;
         this.event111 = Mc.client.player.getYaw();
         this.event112 = Mc.client.player.getPitch();
      } else {
         this.isEvent156 = true;
         this.event111 = this.unidentifiedHelper21.getAmount34();
         this.event112 = this.unidentifiedHelper21.getAmount35();
         this.unidentifiedHelper21 = null;
      }
   }

   @EventListener
   public void computeEvent30(MovementState unidentifiedHelper20) {
      if (this.isEvent156) {
         unidentifiedHelper20.getValue67();
         unidentifiedHelper20.getValue60(this.event111);
         unidentifiedHelper20.getValue61(this.event112);
      }

      double event364 = unidentifiedHelper20.getAmount29() - Mc.client.player.lastYaw;
      double event365 = unidentifiedHelper20.getAmount30() - Mc.client.player.lastPitch;
      if (event364 == 0.0 && event365 == 0.0) {
         event364 = unidentifiedHelper20.getAmount29() - this.event106;
         event365 = unidentifiedHelper20.getAmount30() - this.event107;
         if (event364 != 0.0 || event365 != 0.0) {
            unidentifiedHelper20.getValue65();
            unidentifiedHelper20.getValue67();
         }
      } else {
         event364 = unidentifiedHelper20.getAmount29() - this.event106;
         event365 = unidentifiedHelper20.getAmount30() - this.event107;
         if (event364 == 0.0 && event365 == 0.0) {
         }
      }
   }

   @EventListener
   public void computeEvent31(GetRotationVectorHookEvent getRotationVectorHookEvent) {
      if (this.isEvent156 && this.isModule11) {
         if (getRotationVectorHookEvent.living == Mc.client.player) {
            getRotationVectorHookEvent.event36 = this.event111;
            getRotationVectorHookEvent.event37 = this.event112;
            getRotationVectorHookEvent.cancel();
         }
      }
   }

   @EventListener
   public void onTravelRotation(TravelRotationEvent travelRotationEvent) {
      if (this.isEvent156 && this.isModule11) {
         travelRotationEvent.event27 = this.event111;
         travelRotationEvent.event28 = this.event112;
         travelRotationEvent.cancel();
      }
   }

   @EventListener
   public void onJump_getYaw(Jump_getYawEvent jumpgetYawEvent) {
      if (this.isEvent156 && this.isModule11) {
         jumpgetYawEvent.computeEvent35(this.event111);
         jumpgetYawEvent.cancel();
      }
   }

   @EventListener
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if (this.isEvent156 && this.isModule11 && Mc.client.player != null) {
         float event366 = Mc.client.player.input.movementForward;
         float event367 = Mc.client.player.input.movementSideways;
         float event368 = (Mc.client.player.getYaw() - this.event111) * (float) (Math.PI / 180.0);
         float event369 = MathHelper.cos(event368);
         float event370 = MathHelper.sin(event368);
         Input event371 = Mc.client.player.input;
         float event372 = Math.round(event367 * event369 - event366 * event370);
         event371.movementSideways = event372;
         event371 = Mc.client.player.input;
         float firstMouse = Math.round(event366 * event369 + event367 * event370);
         event371.movementForward = firstMouse;
      }
   }

   public MovementRotation getUnidentifiedHelper21() {
      return this.unidentifiedHelper21;
   }

   public void computeMouse(MovementRotation unidentifiedHelper212) {
      if (HitResultWorldHelper.getInstance().isSetting13()) {
         double tempMouse = Math.pow((Double)Mc.client.options.getMouseSensitivity().getValue() * 0.6 + 0.2, 3.0) * 1.2;
         unidentifiedHelper212.getValue68((float)(unidentifiedHelper212.getAmount34() - (unidentifiedHelper212.getAmount34() - this.event106) % tempMouse));
         unidentifiedHelper212.getValue69((float)(unidentifiedHelper212.getAmount35() - (unidentifiedHelper212.getAmount35() - this.event107) % tempMouse));
      }

      if (this.unidentifiedHelper21 == null || unidentifiedHelper212.arg() >= this.unidentifiedHelper21.arg() || unidentifiedHelper212.arg() == Integer.MAX_VALUE) {
         this.unidentifiedHelper21 = unidentifiedHelper212;
      }
   }

   public void setMouse(float newMouse, float oldMouse) {
      if (Mc.client.player != null) {
         Mc.client.player.setYaw(newMouse);
         ClientPlayerEntity entity5 = Mc.client.player;
         float entity6 = MathHelper.clamp(oldMouse, -90.0F, 90.0F);
         entity5.setPitch(entity6);
      }
   }

   public void setEntity3(float entity7, float entity8) {
      Full entity9 = new Full(this.computePlayer3(), this.computePlayer4(), this.computePlayer5(), entity7, entity8, Mc.client.player.isOnGround());
      Managers.serverManager.sendPacket('\uf560', entity9);
      this.isEvent157 = true;
   }

   public void setPlayer() {
      if (HitResultWorldHelper.getInstance().getSetting14() != DisableLimitMode.Disable && this.isEvent157) {
         Full player7 = new Full(this.computePlayer3(), this.computePlayer4(), this.computePlayer5(), Mc.client.player.lastYaw, Mc.client.player.lastPitch, Mc.client.player.isOnGround());
         Managers.serverManager.sendPacket('\uf560', player7);
         this.isEvent157 = false;
      }
   }

   public boolean isPlayer(int player8) {
      boolean nextIsPlayer;
      if (this.unidentifiedHelper21 != null && player8 < this.unidentifiedHelper21.arg()) {
         nextIsPlayer = true;
      } else {
         nextIsPlayer = false;
      }

      return nextIsPlayer;
   }

   public float getAmount9() {
      return this.event111;
   }

   public float computePlayer() {
      return this.event112;
   }

   public float computePlayer2() {
      return this.event106;
   }

   public double computePlayer3() {
      return Double.isNaN(this.event108) ? Mc.client.player.getX() : this.event108;
   }

   public double computePlayer4() {
      return Double.isNaN(this.event109) ? Mc.client.player.getY() : this.event109;
   }

   public double computePlayer5() {
      return Double.isNaN(this.event110) ? Mc.client.player.getZ() : this.event110;
   }

   public float computeEvent32() {
      return MathHelper.wrapDegrees(this.event106);
   }

   public float computeEvent33() {
      return this.event107;
   }

   @EventListener
   public void onSendMovementPacketsTail(SendMovementPacketsTailEvent sendMovementPacketsTailEvent) {
      if (Mc.client.player != null) {
         if (sendMovementPacketsTailEvent.getEventPhase() == EventPhase.otherEVENT) {
            if (Mc.client.player.age != PlayerMathHelperUtils.firstEntity) {
               PlayerMathHelperUtils.firstEntity = Mc.client.player.age;
               PlayerMathHelperUtils.getPlayer6(this.event106, this.event107);
            }
         }
      }
   }
}
