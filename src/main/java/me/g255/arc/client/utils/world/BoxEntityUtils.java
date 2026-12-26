package me.g255.arc.client.utils.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.entity.EntityLookup;
import net.minecraft.world.entity.EntityTrackingSection;
import net.minecraft.world.entity.SectionedEntityCache;
import net.minecraft.world.entity.SimpleEntityLookup;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.EntityTrackingSectionMixin;
import me.g255.arc.client.mixin.SectionedEntityCacheMixin;
import me.g255.arc.client.mixin.SimpleEntityLookupMixin;
import me.g255.arc.client.mixin.WorldMixin;

public class BoxEntityUtils {
   public static float findDamage(Entity damage43) {
      return damage43 instanceof LivingEntity ? ((LivingEntity)damage43).getHealth() + ((LivingEntity)damage43).getAbsorptionAmount() : 0.0F;
   }

   public static boolean isDamage8(Entity damage44) {
      boolean isDamage15;
      if (damage44 instanceof Monster && !isTarget6(damage44)) {
         isDamage15 = true;
      } else {
         isDamage15 = false;
      }

      return isDamage15;
   }

   private static boolean isTarget6(Entity target50) {
      boolean tempIsTarget;
      if ((!(target50 instanceof EndermanEntity) || ((EndermanEntity)target50).isAttacking())
         && (!(target50 instanceof ZombifiedPiglinEntity) || ((ZombifiedPiglinEntity)target50).isAttacking())
         && (!(target50 instanceof WolfEntity) || ((WolfEntity)target50).isAttacking())
         && (!(target50 instanceof IronGolemEntity) || ((IronGolemEntity)target50).isAttacking())
         && (!(target50 instanceof BeeEntity) || ((BeeEntity)target50).isAttacking())) {
         tempIsTarget = false;
      } else {
         tempIsTarget = true;
      }

      return tempIsTarget;
   }

   public static boolean isTarget7(Entity target51) {
      boolean newIsTarget;
      if (!(target51 instanceof EndermanEntity) && !(target51 instanceof ZombifiedPiglinEntity) && !(target51 instanceof WolfEntity) && !(target51 instanceof IronGolemEntity)) {
         newIsTarget = false;
      } else {
         newIsTarget = true;
      }

      return newIsTarget;
   }

   public static boolean isEntity18(Entity entity148) {
      boolean oldIsEntity;
      if (!(entity148 instanceof PassiveEntity) && !(entity148 instanceof AmbientEntity) && !(entity148 instanceof SquidEntity)) {
         oldIsEntity = false;
      } else {
         oldIsEntity = true;
      }

      return oldIsEntity;
   }

   public static boolean isEntity19(Entity entity149) {
      boolean isEntity26;
      if (!(entity149 instanceof BoatEntity)
         && !(entity149 instanceof MinecartEntity)
         && !(entity149 instanceof FurnaceMinecartEntity)
         && !(entity149 instanceof ChestMinecartEntity)) {
         isEntity26 = false;
      } else {
         isEntity26 = true;
      }

      return isEntity26;
   }

   public static boolean isBox8(Box box, Predicate predicate) {
      EntityLookup entityLookup = ((WorldMixin)Mc.client.world).getEntityLookup();
      if (!(entityLookup instanceof SimpleEntityLookup)) {
         AtomicBoolean atomicBoolean = createChat();
         EntityLookup box67 = entityLookup;
         AtomicBoolean box68 = atomicBoolean;
         final Predicate predicate2 = predicate;
         final AtomicBoolean atomicBoolean2 = box68;
         Consumer consumer = new Consumer() {
            @Override
            public void accept(Object predicate) {
               BoxEntityUtils.setEntity4(atomicBoolean2, predicate2, (Entity)predicate);
            }
         };
         box67.forEachIntersects(box, consumer);
         return atomicBoolean.get();
      }

      SectionedEntityCache sectionedEntityCache = ((SimpleEntityLookupMixin)((SimpleEntityLookup)entityLookup)).getCache();
      LongSortedSet longSortedSet = ((SectionedEntityCacheMixin)sectionedEntityCache).getTrackedPositions();
      Long2ObjectMap long2ObjectMap = ((SectionedEntityCacheMixin)sectionedEntityCache).getTrackingSections();
      int position604 = ChunkSectionPos.getSectionCoord(box.minX - 2.0);
      int position605 = ChunkSectionPos.getSectionCoord(box.minY - 2.0);
      int position606 = ChunkSectionPos.getSectionCoord(box.minZ - 2.0);
      int position607 = ChunkSectionPos.getSectionCoord(box.maxX + 2.0);
      int position608 = ChunkSectionPos.getSectionCoord(box.maxY + 2.0);
      int position609 = ChunkSectionPos.getSectionCoord(box.maxZ + 2.0);

      for (int position610 = position604; position610 <= position607; position610++) {
         long position611 = ChunkSectionPos.asLong(position610, 0, 0);
         long box69 = ChunkSectionPos.asLong(position610, -1, -1);
         LongBidirectionalIterator longBidirectionalIterator = longSortedSet.subSet(position611, box69 + 1L).iterator();

         while (longBidirectionalIterator.hasNext()) {
            long box70 = longBidirectionalIterator.nextLong();
            int box71 = ChunkSectionPos.unpackY(box70);
            int box72 = ChunkSectionPos.unpackZ(box70);
            if (box71 >= position605 && box71 <= position608 && box72 >= position606 && box72 <= position609) {
               EntityTrackingSection entityTrackingSection = (EntityTrackingSection)long2ObjectMap.get(box70);
               if (entityTrackingSection != null && entityTrackingSection.getStatus().shouldTrack()) {
                  Iterator box73 = ((EntityTrackingSectionMixin)entityTrackingSection).getCollection().iterator();

                  while (box73.hasNext()) {
                     Entity box74 = (Entity)box73.next();
                     if (box74.getBoundingBox().intersects(box) && predicate.test(box74)) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   static void setEntity4(AtomicBoolean atomicBoolean, Predicate predicate, Entity entity150) {
      if (!atomicBoolean.get() && predicate.test(entity150)) {
         atomicBoolean.set(true);
      }
   }

   private static AtomicBoolean createChat() {
      return new AtomicBoolean(false);
   }
}
