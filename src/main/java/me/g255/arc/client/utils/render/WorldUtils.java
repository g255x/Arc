package me.g255.arc.client.utils.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.CobwebBlock;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.GameMode;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.Vec3dMixin;
import me.g255.arc.client.utils.world.BoxUtils;

public final class WorldUtils {
   public static boolean prevIsPosition;

   public static BlockPos createPosition8(PlayerEntity position445, boolean isPosition93) {
      return (BlockPos)(isPosition93 ? position445.getBlockPos() : new Mutable(Math.floor(position445.getX()), Math.round(position445.getY()), Math.floor(position445.getZ())));
   }

   public static List createPosition9() {
      return createPosition10(Mc.client.player.getPos());
   }

   public static List createPosition10(Vec3d vec) {
      return BoxUtils.createPosition46(new Box(vec.getX() - 0.3, vec.getY(), vec.getZ() - 0.3, vec.getX() + 0.3, vec.getY() + 0.4, vec.getZ() + 0.3));
   }

   public static List createVector14() {
      return BoxUtils.createPosition46(
         new Box(
            Mc.client.player.getX() - 0.3,
            Mc.client.player.getY() + 1.5,
            Mc.client.player.getZ() - 0.3,
            Mc.client.player.getX() + 0.3,
            Mc.client.player.getY() + 1.5,
            Mc.client.player.getZ() + 0.3
         )
      );
   }

   public static boolean isPosition18(PlayerEntity position446, BlockPos pos, boolean isPosition94, boolean isPosition95) {
      Box position447 = position446.getBoundingBox();
      Box box = new Box(pos);
      if (position447.intersects(box)) {
         return false;
      }

      Direction[] directions;
      if (isPosition95) {
         directions = BoxUtils.position8;
         if (directions == null) {
            return false;
         }
      } else {
         directions = BoxUtils.tempVector;
      }

      int position448 = directions.length;

      for (int index294 = 0; index294 < position448; index294++) {
         Direction direction = directions[index294];
         BlockPos position449 = pos.offset(direction);
         BlockPos position450 = createPosition8(position446, false);
         if (isPosition94 || pos.getY() != position450.up().getY()) {
            position447 = position446.getBoundingBox();
            Box damage38 = new Box(position449);
            if (position447.intersects(damage38)) {
               return true;
            }
         }
      }

      return false;
   }

   public static float createDamage() {
      return Mc.client.player.getHealth() + Mc.client.player.getAbsorptionAmount();
   }

   public static int computeDamage2(float damage39, float damage40) {
      EntityType damage41 = Mc.client.player.getType();
      TagKey tagKey = EntityTypeTags.FALL_DAMAGE_IMMUNE;
      if (damage41.isIn(tagKey)) {
         return 0;
      }

      RegistryEntry registryEntry = StatusEffects.JUMP_BOOST;
      StatusEffectInstance statusEffectInstance = Mc.client.player.getStatusEffect(registryEntry);
      float damage42;
      if (statusEffectInstance == null) {
         damage42 = 0.0F;
      } else {
         damage42 = statusEffectInstance.getAmplifier() + 1;
      }

      float jump12 = damage42;
      return MathHelper.ceil((damage39 - 3.0F - jump12) * damage40);
   }

   public static boolean isSlot3(Item slot617) {
      ItemStack stack = Mc.client.player.getMainHandStack();
      if (!stack.isEmpty() && stack.getItem() == slot617) {
         return true;
      }

      ItemStack slot618 = Mc.client.player.getOffHandStack();
      return !slot618.isEmpty() && slot618.getItem() == slot617;
   }

   public static boolean isSlot4() {
      KeyBinding[] keyBindings = Mc.client.options.hotbarKeys;
      int slot619 = keyBindings.length;

      for (int index295 = 0; index295 < slot619; index295++) {
         if (keyBindings[index295].isPressed()) {
            return true;
         }
      }

      return false;
   }

   public static boolean isKey(double tempKey) {
      Iterator newKey = BoxUtils.createPosition45(Mc.client.player.getBoundingBox().expand(tempKey)).iterator();

      while (newKey.hasNext()) {
         BlockPos pos = (BlockPos)newKey.next();
         if (Mc.client.world.getBlockState(pos).getBlock() instanceof CobwebBlock) {
            return true;
         }
      }

      return false;
   }

   public static List createPosition11(Box box) {
      ArrayList arrayList = new ArrayList();
      Iterator position451 = BoxUtils.createPosition45(box).iterator();

      while (position451.hasNext()) {
         BlockPos pos = (BlockPos)position451.next();
         if (Mc.client.world.getBlockState(pos).getBlock() instanceof CobwebBlock) {
            arrayList.add(pos);
         }
      }

      return arrayList;
   }

   public static void setPacket() {
      double packet395 = MathHelper.floor(Mc.client.player.getX()) + 0.5;
      double packet396 = MathHelper.floor(Mc.client.player.getZ()) + 0.5;
      Mc.client.player.setPosition(packet395, Mc.client.player.getY(), packet396);
      Mc.client.player.networkHandler.sendPacket(
         new PlayerMoveC2SPacket.PositionAndOnGround(Mc.client.player.getX(), Mc.client.player.getY(), Mc.client.player.getZ(), Mc.client.player.isOnGround())
      );
   }

   public static boolean isPacket9(Vec3d vec) {
      ClientWorld packet397 = Mc.client.world;
      RaycastContext raycastContext = new RaycastContext(Mc.client.player.getEyePos(), vec, ShapeType.COLLIDER, FluidHandling.NONE, Mc.client.player);
      BlockHitResult blockHitResult = packet397.raycast(raycastContext);
      boolean isPacket65;
      if (blockHitResult != null && blockHitResult.getType() != Type.MISS) {
         isPacket65 = false;
      } else {
         isPacket65 = true;
      }

      return isPacket65;
   }

   public static boolean isVector3(Entity vector238) {
      Vec3d vec = createColor4();
      Vec3d vector239 = createColor4();
      ((Vec3dMixin)vec).setX(Mc.client.player.getX());
      ((Vec3dMixin)vec).setY(Mc.client.player.getY() + Mc.client.player.getStandingEyeHeight());
      ((Vec3dMixin)vec).setZ(Mc.client.player.getZ());
      ((Vec3dMixin)vector239).setX(vector238.getX());
      ((Vec3dMixin)vector239).setY(vector238.getY());
      ((Vec3dMixin)vector239).setZ(vector238.getZ());
      ClientWorld vector240 = Mc.client.world;
      RaycastContext raycastContext = new RaycastContext(vec, vector239, ShapeType.COLLIDER, FluidHandling.NONE, Mc.client.player);
      if (vector240.raycast(raycastContext).getType() == Type.MISS) {
         ((Vec3dMixin)vector239).setX(vector238.getX());
         ((Vec3dMixin)vector239).setY(vector238.getY() + vector238.getStandingEyeHeight());
         ((Vec3dMixin)vector239).setZ(vector238.getZ());
         vector240 = Mc.client.world;
         RaycastContext raycastContext2 = new RaycastContext(vec, vector239, ShapeType.COLLIDER, FluidHandling.NONE, Mc.client.player);
         if (vector240.raycast(raycastContext2).getType() == Type.MISS) {
         }
      } else {
         ((Vec3dMixin)vector239).setX(vector238.getX());
         ((Vec3dMixin)vector239).setY(vector238.getY() + vector238.getStandingEyeHeight());
         ((Vec3dMixin)vector239).setZ(vector238.getZ());
         vector240 = Mc.client.world;
         RaycastContext raycastContext3 = new RaycastContext(vec, vector239, ShapeType.COLLIDER, FluidHandling.NONE, Mc.client.player);
         if (vector240.raycast(raycastContext3).getType() != Type.MISS) {
            return false;
         }
      }

      return true;
   }

   public static double createPosition12(double position452, double position453, double position454, double position455) {
      return Math.sqrt(computePosition15(position452, 0.0, position453, position454, 0.0, position455));
   }

   public static double computePosition8(Entity position456) {
      return computePosition11(position456.getX(), position456.getY(), position456.getZ());
   }

   public static double computePosition9(BlockPos pos) {
      return computePosition11(pos.getX(), pos.getY(), pos.getZ());
   }

   public static double computePosition10(Vec3d vec) {
      return computePosition11(vec.getX(), vec.getY(), vec.getZ());
   }

   public static double computePosition11(double position457, double position458, double position459) {
      return Math.sqrt(computePosition14(position457, position458, position459));
   }

   public static double computePosition12(Entity position460) {
      return computePosition14(position460.getX(), position460.getY(), position460.getZ());
   }

   public static double computePosition13(BlockPos pos) {
      return computePosition14(pos.getX(), pos.getY(), pos.getZ());
   }

   public static double computePosition14(double position461, double position462, double position463) {
      return computePosition15(Mc.client.player.getX(), Mc.client.player.getY(), Mc.client.player.getZ(), position461, position462, position463);
   }

   public static double computePosition15(double position464, double position465, double position466, double position467, double position468, double position469) {
      double position470 = position464 - position467;
      double position471 = position465 - position468;
      double position472 = position466 - position469;
      return org.joml.Math.fma(position470, position470, org.joml.Math.fma(position471, position471, position472 * position472));
   }

   public static boolean isVector4(Entity vector241, double vector242) {
      boolean lastIsVector;
      if (computePosition14(vector241.getX(), vector241.getY(), vector241.getZ()) <= vector242 * vector242) {
         lastIsVector = true;
      } else {
         lastIsVector = false;
      }

      return lastIsVector;
   }

   public static boolean isPosition19(Vec3d vec, double position473) {
      boolean isPosition96;
      if (computePosition14(vec.getX(), vec.getY(), vec.getZ()) <= position473 * position473) {
         isPosition96 = true;
      } else {
         isPosition96 = false;
      }

      return isPosition96;
   }

   public static boolean isPosition20(BlockPos pos, double position474) {
      boolean isPosition97;
      if (computePosition14(pos.getX(), pos.getY(), pos.getZ()) <= position474 * position474) {
         isPosition97 = true;
      } else {
         isPosition97 = false;
      }

      return isPosition97;
   }

   public static boolean isPosition21(double position475, double position476, double position477, double position478) {
      boolean isPosition98;
      if (computePosition14(position475, position476, position477) <= position478 * position478) {
         isPosition98 = true;
      } else {
         isPosition98 = false;
      }

      return isPosition98;
   }

   public static double computeVector4(double vector243, double vector244, double vector245) {
      return Math.sqrt(computeVector2(vector243, vector244, vector245));
   }

   public static double computeVector5(Entity vector246) {
      EntityPose entityPose = vector246.getPose();
      return computeVector4(vector246.getX(), vector246.getY() + vector246.getEyeHeight(entityPose), vector246.getZ());
   }

   public static double computeVector2(double vector247, double vector248, double vector249) {
      Vec3d vec = Mc.client.gameRenderer.getCamera().getPos();
      return computePosition15(vec.x, vec.y, vec.z, vector247, vector248, vector249);
   }

   public static double computeVector3(Entity vector250) {
      EntityPose entityPose = vector250.getPose();
      return computeVector2(vector250.getX(), vector250.getY() + vector250.getEyeHeight(entityPose), vector250.getZ());
   }

   public static boolean isVector2(Entity vector251, double vector252) {
      boolean firstIsVector;
      if (computeVector2(vector251.getX(), vector251.getY(), vector251.getZ()) <= vector252 * vector252) {
         firstIsVector = true;
      } else {
         firstIsVector = false;
      }

      return firstIsVector;
   }

   public static boolean isPosition14(Vec3d vec, double position479) {
      boolean isPosition99;
      if (computeVector2(vec.getX(), vec.getY(), vec.getZ()) <= position479 * position479) {
         isPosition99 = true;
      } else {
         isPosition99 = false;
      }

      return isPosition99;
   }

   public static boolean isPosition15(BlockPos pos, double position480) {
      boolean isPosition100;
      if (computeVector2(pos.getX(), pos.getY(), pos.getZ()) <= position480 * position480) {
         isPosition100 = true;
      } else {
         isPosition100 = false;
      }

      return isPosition100;
   }

   public static boolean isPosition16(double position481, double position482, double position483, double position484) {
      return computeVector2(position481, position482, position483) <= position484 * position484;
   }

   public static boolean isPosition17(Entity position485) {
      return isRange3(position485.getX(), position485.getY(), position485.getZ());
   }

   public static boolean isRange(Vec3d vec) {
      return isRange3(vec.getX(), vec.getY(), vec.getZ());
   }

   public static boolean isRange2(BlockPos pos) {
      return isRange3(pos.getX(), pos.getY(), pos.getZ());
   }

   public static boolean isRange3(double range26, double range27, double range28) {
      boolean isRange4;
      if (computePosition15(Mc.client.player.getX(), Mc.client.player.getEyeY(), Mc.client.player.getZ(), range26, range27, range28)
         <= Mc.client.player.getBlockInteractionRange() * Mc.client.player.getBlockInteractionRange()) {
         isRange4 = true;
      } else {
         isRange4 = false;
      }

      return isRange4;
   }

   public static GameMode computeRange(short range29, char range30, int range31) {
      if (range29 >= 0 && range30 > 0) {
         if (Mc.client.player == null) {
            return null;
         }

         if (range31 >= 0) {
            UUID player47 = Mc.client.player.getUuid();
            PlayerListEntry playerListEntry = Mc.client.getNetworkHandler().getPlayerListEntry(player47);
            if (range31 >= 0 && range31 >= 0) {
               if (playerListEntry == null) {
                  return null;
               }

               if (range29 >= 0) {
                  return playerListEntry.getGameMode();
               }
            }
         }
      }

      return null;
   }

   public static float computeDamage() {
      return Mc.client.player.getHealth() + Mc.client.player.getAbsorptionAmount();
   }

   public static boolean isDamage2() {
      boolean isDamage14;
      if (Mc.client.player.isAlive() && !Mc.client.player.isDead()) {
         isDamage14 = true;
      } else {
         isDamage14 = false;
      }

      return isDamage14;
   }

   public static int computeEntity2() {
      if (Mc.client.getNetworkHandler() == null) {
         return 0;
      }

      UUID entity146 = Mc.client.player.getUuid();
      PlayerListEntry playerListEntry = Mc.client.getNetworkHandler().getPlayerListEntry(entity146);
      return (PlayerListEntry)playerListEntry == null ? 0 : playerListEntry.getLatency();
   }

   public static boolean isEntity2(LivingEntity living) {
      Iterator entity147 = living.getArmorItems().iterator();

      while (entity147.hasNext()) {
         ItemStack stack = (ItemStack)entity147.next();
         if (stack != null && !stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private static Vec3d createColor4() {
      return new Vec3d(0.0, 0.0, 0.0);
   }
}
