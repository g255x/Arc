package me.g255.arc.client.player;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.player.PlayerEntity;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.LimbAnimatorMixin2;

public class PlayerWorldOtherClientPlayerEntity extends OtherClientPlayerEntity {
   public static final AtomicInteger targetYaw = new AtomicInteger(1000000);
   private final PlayerEntity player;
   private static final String nextYaw = "8667ba71-b85a-4004-af54-457a9734eed7";

   public PlayerWorldOtherClientPlayerEntity(PlayerEntity yaw143, String str, boolean firstIsYaw) {
      super(MinecraftClient.getInstance().world, new GameProfile(UUID.fromString(nextYaw), str));
      this.player = yaw143;
      this.copyPositionAndRotation(yaw143);
      this.prevYaw = this.getYaw();
      this.prevPitch = this.getPitch();
      this.headYaw = yaw143.headYaw;
      this.prevHeadYaw = this.headYaw;
      this.bodyYaw = yaw143.bodyYaw;
      this.prevBodyYaw = this.bodyYaw;
      ((LimbAnimatorMixin2)this.limbAnimator).hookSetPos(yaw143.limbAnimator.getPos());
      this.limbAnimator.setSpeed(yaw143.limbAnimator.getSpeed());
      Byte slot570 = (Byte)yaw143.getDataTracker().get(PlayerEntity.PLAYER_MODEL_PARTS);
      this.getDataTracker().set(PlayerEntity.PLAYER_MODEL_PARTS, slot570);
      this.getAttributes().setFrom(yaw143.getAttributes());
      this.setSneaking(yaw143.isSneaking());
      this.setSwimming(yaw143.isSwimming());
      this.setPose(yaw143.getPose());
      this.setHealth(yaw143.getHealth());
      this.setAbsorptionAmount(yaw143.getAbsorptionAmount());
      if (firstIsYaw) {
         this.getInventory().clone(yaw143.getInventory());
      }

      this.setId(targetYaw.incrementAndGet());
      this.age = 100;
   }

   public PlayerWorldOtherClientPlayerEntity(PlayerEntity slot571) {
      this(slot571, slot571.getName().getString(), true);
   }

   public void setEntity() {
      if (Mc.client.world != null) {
         this.unsetRemoved();
         Mc.client.world.addEntity((Entity)this);
      }
   }

   public void setEntity2() {
      if (Mc.client.world != null) {
         ClientWorld entity132 = Mc.client.world;
         int entity133 = this.getId();
         RemovalReason removalReason = RemovalReason.DISCARDED;
         int entity134 = entity133;
         entity132.removeEntity(entity134, removalReason);
         RemovalReason removalReason2 = RemovalReason.DISCARDED;
         this.setRemoved(removalReason2);
      }
   }

   public boolean isDead() {
      return false;
   }

   public PlayerEntity getPlayer() {
      return this.player;
   }
}
