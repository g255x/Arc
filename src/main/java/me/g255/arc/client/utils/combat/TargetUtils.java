package me.g255.arc.client.utils.combat;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.GameMode;
import org.jetbrains.annotations.Nullable;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.player.PlayerWorldOtherClientPlayerEntity;
import me.g255.arc.client.utils.render.WorldUtils;
import java.util.ArrayList;

public class TargetUtils {
   private static final List tempTarget = new ArrayList();
   private static final long firstTarget = 0L;

   @Nullable
   public static Entity createTarget6(long target40, Predicate predicate, TargetPriority targetPriority) {
      tempTarget.clear();
      createTarget7(tempTarget, predicate, targetPriority, 1);
      return !tempTarget.isEmpty() ? (Entity)tempTarget.getFirst() : null;
   }

   public static void createTarget7(List list, Predicate predicate, TargetPriority targetPriority, int target41) {
      list.clear();
      Iterator target42 = Mc.client.world.getEntities().iterator();

      while (target42.hasNext()) {
         Entity target43 = (Entity)target42.next();
         if (target43 != null && predicate.test(target43)) {
            list.add(target43);
         }
      }

      list.sort(targetPriority);
      if (list.size() > target41) {
         int target44 = list.size();
         list.subList(target41, target44).clear();
      }
   }

   @Nullable
   public static PlayerEntity createTarget8(long target45, double target46, TargetPriority targetPriority) {
      if (Mc.client.player != null && Mc.client.world != null) {
         final double target47 = target46;
         return (PlayerEntity)createTarget6(12931875445969L, new Predicate() {
            @Override
            public boolean test(Object target48) {
               return TargetUtils.isFriend6(target47, (Entity)target48);
            }
         }, targetPriority);
      } else {
         return null;
      }
   }

   public static GameMode computeTarget(PlayerEntity target49) {
      if (target49 == null) {
         return null;
      }

      ClientPlayNetworkHandler damage34 = Mc.client.getNetworkHandler();
      UUID damage35 = target49.getUuid();
      PlayerListEntry playerListEntry = damage34.getPlayerListEntry(damage35);
      return (PlayerListEntry)playerListEntry == null ? null : playerListEntry.getGameMode();
   }

   public static boolean isDamage5(PlayerEntity damage36, double damage37) {
      return damage36 == null || !WorldUtils.isVector4(damage36, damage37) || !damage36.isAlive() || damage36.isDead() || damage36.getHealth() <= 0.0F;
   }

   static boolean isFriend6(double friend106, Entity friend107) {
      if (friend107 instanceof PlayerEntity && friend107 != Mc.client.player) {
         if (((PlayerEntity)friend107).isDead() || ((PlayerEntity)friend107).getHealth() <= 0.0F) {
            return false;
         }

         if (!WorldUtils.isVector4(friend107, friend106)) {
            return false;
         }

         if (Managers.friendManager.isColor21((PlayerEntity)friend107)) {
            return false;
         }

         boolean isFriend23;
         if (computeTarget((PlayerEntity)friend107) != GameMode.SURVIVAL && !(friend107 instanceof PlayerWorldOtherClientPlayerEntity)) {
            isFriend23 = false;
         } else {
            isFriend23 = true;
         }

         return isFriend23;
      } else {
         return false;
      }
   }
}
