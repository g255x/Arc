package me.g255.arc.client.module.movement;

import java.util.Iterator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.event.player.GetRotationVectorHookEvent;
import me.g255.arc.client.mixin.FireworkRocketEntityMixin;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.utils.MutableVec3d;
import me.g255.arc.client.utils.movement.MovementState;
import me.g255.arc.client.utils.movement.FastMathUtils;
import me.g255.arc.client.utils.world.BlockPosHelper;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class PlayerVec3dModule extends ClientModule {
   private static PlayerVec3dModule INSTANCE;
   MutableVec3d unidentifiedHelper12 = createPosition50(0.0, 0.0, 0.0);
   MutableVec3d unidentifiedHelper122 = createPosition50(0.0, 0.0, 0.0);
   public static boolean isModule58;

   public PlayerVec3dModule() {
      super("GrimTest", "Allows you to change the acceleration of your firework", ModuleCategory.MOVEMENT);
      INSTANCE = this;
   }

   public static PlayerVec3dModule computeEvent17() {
      return INSTANCE;
   }

   @EventListener(priority = -99999)
   public void createEvent15(MovementState unidentifiedHelper20) {
      double event1202 = unidentifiedHelper20.getAmount26() - client.player.lastX;
      double event1203 = unidentifiedHelper20.getAmount27() - client.player.lastBaseY;
      double event1204 = event1202;
      this.unidentifiedHelper12 = createPosition50(event1204, event1203, unidentifiedHelper20.getAmount28() - client.player.lastZ);
      this.unidentifiedHelper122 = createPosition50(client.player.getVelocity().x, client.player.getVelocity().y, client.player.getVelocity().z);
   }

   private float createEvent16() {
      GetRotationVectorHookEvent getRotationVectorHookEvent = new GetRotationVectorHookEvent(client.player, client.player.getYaw(), client.player.getPitch());
      EventBusImpl.INSTANCE.computeEvent2(getRotationVectorHookEvent);
      return getRotationVectorHookEvent.isCancelled() ? getRotationVectorHookEvent.event37 : client.player.getPitch();
   }

   private Vec3d createEvent17() {
      GetRotationVectorHookEvent getRotationVectorHookEvent = new GetRotationVectorHookEvent(client.player, client.player.getYaw(), client.player.getPitch());
      EventBusImpl.INSTANCE.computeEvent2(getRotationVectorHookEvent);
      return getRotationVectorHookEvent.isCancelled() ? getRotationVectorHookEvent.createEvent73() : client.player.getRotationVector();
   }

   public MutableVec3d createEvent18(float event1205, float event1206) {
      float event1207 = event1206 * (float) (Math.PI / 180.0);
      float event1208 = -event1205 * (float) (Math.PI / 180.0);
      float event1209 = MathHelper.cos(event1208);
      float event1210 = MathHelper.sin(event1208);
      float event1211 = MathHelper.cos(event1207);
      float event1212 = MathHelper.sin(event1207);
      return createPosition50(event1210 * event1211, -event1212, event1209 * event1211);
   }

   @EventListener
   public void onMove(MoveEvent moveEvent) {
      if (this.isEvent7()) {
         moveEvent.cancel();
         Vec3d vec = this.createEvent17();
         MutableVec3d unidentifiedHelper123 = this.computeVector(this.computeVelocity2(this.unidentifiedHelper122, createPosition50(vec.x, vec.y, vec.z)));
         moveEvent.createVector42(unidentifiedHelper123.movement18);
         moveEvent.getValue98(unidentifiedHelper123.movement20);
         moveEvent.getValue99(unidentifiedHelper123.movement21);
         moveEvent.cancel();
      }
   }

   private boolean isEvent7() {
      Iterator event1213 = client.world.getEntities().iterator();

      while (event1213.hasNext()) {
         Entity event1214 = (Entity)event1213.next();
         if (event1214 instanceof FireworkRocketEntity
            && ((FireworkRocketEntityMixin)event1214).hookWasShotByEntity()
            && ((FireworkRocketEntityMixin)event1214).hookGetShooter() == client.player) {
            return true;
         }
      }

      return false;
   }

   public MutableVec3d computeVector(MutableVec3d unidentifiedHelper123) {
      Vec3d vec = this.createEvent17();
      MutableVec3d unidentifiedHelper124 = this.createEvent18(client.player.lastYaw, client.player.lastPitch);
      double position285 = Math.min(-0.05, vec.getX()) + Math.min(-0.05, unidentifiedHelper124.getAmount10());
      double position286 = Math.min(-0.05, vec.getY()) + Math.min(-0.05, unidentifiedHelper124.getAmount11());
      double position287 = Math.min(-0.05, vec.getZ()) + Math.min(-0.05, unidentifiedHelper124.getAmount12());
      double position288 = Math.max(0.05, vec.getX()) + Math.max(0.05, unidentifiedHelper124.getAmount10());
      double position289 = Math.max(0.05, vec.getY()) + Math.max(0.05, unidentifiedHelper124.getAmount11());
      double position290 = Math.max(0.05, vec.getZ()) + Math.max(0.05, unidentifiedHelper124.getAmount12());
      position285 *= 1.7;
      position286 *= 1.7;
      position287 *= 1.7;
      position288 *= 1.7;
      position289 *= 1.7;
      position290 *= 1.7;
      position285 = Math.max(-1.7, position285);
      position286 = Math.max(-1.7, position286);
      position287 = Math.max(-1.7, position287);
      position288 = Math.min(1.7, position288);
      position289 = Math.min(1.7, position289);
      position290 = Math.min(1.7, position290);
      BlockPosHelper blockPosHelper = createPosition48(position285, position286, position287, position288, position289, position290);
      MutableVec3d unidentifiedHelper125 = unidentifiedHelper123.getValue39(49902194132505L);
      MutableVec3d unidentifiedHelper126 = unidentifiedHelper123.getValue39(49902194132505L);
      BlockPosHelper blockPosHelper2 = new BlockPosHelper(unidentifiedHelper125, unidentifiedHelper126);
      blockPosHelper2.computePosition27();
      double position291 = Math.min(0.0, blockPosHelper.currentPosition - unidentifiedHelper123.getAmount10());
      double position292 = Math.min(0.0, blockPosHelper.lastPosition - unidentifiedHelper123.getAmount11());
      double position293 = Math.min(0.0, blockPosHelper.firstPosition - unidentifiedHelper123.getAmount12());
      double position294 = Math.max(0.0, blockPosHelper.tempPosition - unidentifiedHelper123.getAmount10());
      double position295 = Math.max(0.0, blockPosHelper.newPosition - unidentifiedHelper123.getAmount11());
      double position296 = Math.max(0.0, blockPosHelper.oldPosition - unidentifiedHelper123.getAmount12());
      blockPosHelper2.getPosition14(position291, position292, position293);
      blockPosHelper2.getPosition15(position294, position295, position296);
      Vec3d position297 = this.createEvent17().multiply(10.0);
      return FastMathUtils.createPosition19(2363386304566L, createPosition50(position297.x, position297.y, position297.z), blockPosHelper2.createValue65(), blockPosHelper2.createPosition51());
   }

   public MutableVec3d computeVelocity2(MutableVec3d unidentifiedHelper123, MutableVec3d unidentifiedHelper124) {
      float velocity37 = FastMathUtils.getPosition11(this.createEvent16());
      double velocity38 = Math.sqrt(unidentifiedHelper124.getAmount10() * unidentifiedHelper124.getAmount10() + unidentifiedHelper124.getAmount12() * unidentifiedHelper124.getAmount12());
      double velocity39 = unidentifiedHelper123.getValue39(49902194132505L).getValue33().getDistance2();
      double velocity40 = unidentifiedHelper124.getDistance2();
      double velocity41 = Math.cos(velocity37);
      velocity41 = (float)(velocity41 * velocity41 * Math.min(1.0, velocity40 / 0.4));
      double velocity42 = 0.08;
      if (client.player.getVelocity().getY() <= 0.0) {
         RegistryEntry registryEntry = StatusEffects.SLOW_FALLING;
         if (client.player.hasStatusEffect(registryEntry)) {
            velocity42 = Math.min(0.08, 0.01);
         }
      }

      unidentifiedHelper123.getValue36(0.0, velocity42 * (-1.0 + velocity41 * 0.75), '\u0000', 72181216, 0.0, (short)20956);
      if (unidentifiedHelper123.getAmount11() < 0.0 && velocity38 > 0.0) {
         double velocity43 = unidentifiedHelper123.getAmount11() * -0.1 * velocity41;
         unidentifiedHelper123.getValue36(unidentifiedHelper124.getAmount10() * velocity43 / velocity38, velocity43, '\u0000', 72181216, unidentifiedHelper124.getAmount12() * velocity43 / velocity38, (short)20956);
      }

      if (velocity37 < 0.0F && velocity38 > 0.0) {
         double position298 = velocity39 * -FastMathUtils.getAmount23(velocity37) * 0.04;
         unidentifiedHelper123.getValue36(-unidentifiedHelper124.getAmount10() * position298 / velocity38, position298 * 3.2, '\u0000', 72181216, -unidentifiedHelper124.getAmount12() * position298 / velocity38, (short)20956);
      }

      if (velocity38 > 0.0) {
         unidentifiedHelper123.getValue36((unidentifiedHelper124.getAmount10() / velocity38 * velocity39 - unidentifiedHelper123.getAmount10()) * 0.1, 0.0, '\u0000', 72181216, (unidentifiedHelper124.getAmount12() / velocity38 * velocity39 - unidentifiedHelper123.getAmount12()) * 0.1, (short)20956);
      }

      return unidentifiedHelper123;
   }

   private static BlockPosHelper createPosition48(double position299, double position300, double position301, double position302, double position303, double position304) {
      return new BlockPosHelper(position299, position300, position301, position302, position303, 585733871, position304);
   }

   private static MutableVec3d createPosition50(double position305, double position306, double position307) {
      return new MutableVec3d(position305, position306, position307);
   }
}
