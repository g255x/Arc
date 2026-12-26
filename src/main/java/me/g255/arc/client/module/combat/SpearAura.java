package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.model.combat.SpearAuraBabyAdultMode;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.exploit.SpearFix;
import me.g255.arc.client.module.movement.Sprint;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class SpearAura extends ClientModule {
   private static SpearAura spearAura;
   private final List list = new ArrayList();
   Setting missMode = this.registerSetting(new BooleanSetting("MissMode", "Magic.", true));
   Setting widthLimit = this.registerSetting(new NumberSetting("WidthLimit", "Magic.", 0.0, 2.0, 4.0));
   Setting heightLimit = this.registerSetting(new NumberSetting("HeightLimit", "Magic.", 0.0, 3.5, 6.0));
   Setting fallDistance = this.registerSetting(new NumberSetting("FallDistance", "Min fall distance to active", 0.0, 2.0, 10.0));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the target", true));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting sortPriority = this.registerSetting(new EnumSetting("SortPriority", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting range = this.registerSetting(new NumberSetting("Range", "The maximum range the entity can be to attack it", 0.0, 3.0, 6.0));
   Setting wallsRange = this.registerSetting(new NumberSetting("WallsRange", "The maximum range the entity can be attacked through walls", 0.0, 3.0, 6.0));
   Setting mobAgeFilter = this.registerSetting(new EnumSetting("MobAgeFilter", "Determines the age of the mobs to target (baby, adult, or both)", SpearAuraBabyAdultMode.Adult, SpearAuraBabyAdultMode.values()));
   Setting ignoreNamed = this.registerSetting(new BooleanSetting("IgnoreNamed", "Whether or not to attack mobs with a name", false));
   Setting ignorePassive = this.registerSetting(new BooleanSetting("IgnorePassive", "Will only attack sometimes passive mobs if they are targeting you", true));
   Setting ignoreTamed = this.registerSetting(new BooleanSetting("IgnoreTamed", "Will avoid attacking mobs you tamed", false));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Entities to attack", true));
   Setting setting49 = this.registerSetting(new BooleanSetting("Mobs", "Entities to attack", false));
   Setting animals = this.registerSetting(new BooleanSetting("Animals", "Entities to attack", false));
   Setting villagers = this.registerSetting(new BooleanSetting("Villagers", "Entities to attack", false));
   Setting slimes = this.registerSetting(new BooleanSetting("Slimes", "Entities to attack", false));
   StopwatchImpl stopwatchImpl = new StopwatchImpl();

   public SpearAura() {
      super("SpearAura", "Attacks specified entities around you", ModuleCategory.COMBAT, 700);
      spearAura = this;
   }

   public static SpearAura createSetting93() {
      return spearAura;
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   @EventListener
   public void createEvent53(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (TargetUtils.computeTarget(client.player) != GameMode.SPECTATOR && !Blink.isSetting41()) {
         this.list.clear();
         final SpearAura spearAura2 = this;
         TargetUtils.createTarget7(this.list, new Predicate() {
            @Override
            public boolean test(Object tickEntitiesPreEvent) {
               return spearAura2.isPacket18((Entity)tickEntitiesPreEvent);
            }
         }, (TargetPriority)this.sortPriority.getValue(), 1);
         if (!this.list.isEmpty()
            && SpearFix.isEvent32(client.player.getMainHandStack())
            && client.player.fallDistance >= (Double)this.fallDistance.getValue()
            && this.stopwatchImpl.hasElapsed(500)) {
            int event821 = Managers.inventoryTracker.getSelectedSlot();
            StackSlotHelper stackSlotHelper = new StackSlotHelper(Items.MACE, (SwapMode)this.swapAction.getValue()).findTargetSlot();
            if (stackSlotHelper.isSlotValid()) {
               if ((Boolean)this.missMode.getValue()) {
                  Object slot325 = this.list.getFirst();
                  if (slot325 instanceof LivingEntity
                     && (
                        WorldUtils.createPosition12(client.player.getX(), client.player.getZ(), ((LivingEntity)slot325).getX(), ((LivingEntity)slot325).getZ())
                              > (Double)this.widthLimit.getValue()
                           || client.player.getEyeY() - ((LivingEntity)slot325).getEyeY() > (Double)this.heightLimit.getValue()
                     )) {
                     return;
                  }
               }

               boolean isPacket44 = client.player.isUsingItem();
               if (isPacket44) {
                  ServerManager packet136 = Managers.serverManager;
                  PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN);
                  packet136.sendPacket('\uf560', playerActionC2SPacket);
               }

               stackSlotHelper.swapToSlot(event821);
               this.computePacket6((Entity)this.list.getFirst());
               stackSlotHelper.swapToSlotWithMode(event821);
               if (isPacket44) {
                  PlayerInteractItemC2SPacket playerInteractItemC2SPacket = new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, client.player.getYaw(), client.player.getPitch());
                  client.getNetworkHandler().sendPacket((Packet)playerInteractItemC2SPacket);
               }

               this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
            }
         }
      }
   }

   boolean isPacket18(Entity packet137) {
      ClientPlayerEntity packet138 = client.player;
      if (!packet137.equals(packet138)) {
         Entity distance98 = client.cameraEntity;
         if (!packet137.equals(distance98)) {
            if ((!(packet137 instanceof LivingEntity) || !((LivingEntity)packet137).isDead()) && packet137.isAlive()) {
               Vec3d vec = BoxUtils.createVector22(client.player.getEyePos(), packet137.getBoundingBox());
               if (client.player.getEyePos().distanceTo(vec) > (Double)this.range.getValue()) {
                  return false;
               }

               if (!this.isEntity10(packet137)) {
                  return false;
               }

               if ((Boolean)this.ignoreNamed.getValue() && packet137.hasCustomName()) {
                  return false;
               }

               if (!WorldUtils.isVector3(packet137) && client.player.getEyePos().distanceTo(vec) > (Double)this.wallsRange.getValue()) {
                  return false;
               }

               if ((Boolean)this.ignoreTamed.getValue() && packet137 instanceof Tameable && ((Tameable)packet137).getOwnerUuid() != null) {
                  UUID distance99 = ((Tameable)packet137).getOwnerUuid();
                  UUID distance100 = client.player.getUuid();
                  if (distance99.equals(distance100)) {
                     return false;
                  }
               }

               if ((Boolean)this.ignorePassive.getValue()) {
                  byte entity42 = 0;

                  label105:
                  while (true) {
                     byte entity43 = entity42;
                     switch (packet137 == null
                        ? -1
                        : (
                           entity43 <= 0 && packet137 instanceof EndermanEntity
                              ? 0
                              : (entity43 <= 1 && packet137 instanceof ZombifiedPiglinEntity ? 1 : (entity43 <= 2 && packet137 instanceof WolfEntity ? 2 : 3))
                        )) {
                        case 0:
                           if (!((EndermanEntity)packet137).isAngry()) {
                              return false;
                           }

                           entity42 = 1;
                           break;
                        case 1:
                           if (!((ZombifiedPiglinEntity)packet137).isAttacking()) {
                              return false;
                           }

                           entity42 = 2;
                           break;
                        case 2:
                           if (!((WolfEntity)packet137).isAttacking()) {
                              return false;
                           }

                           entity42 = 3;
                           break;
                        default:
                           break label105;
                     }
                  }
               }

               if (packet137 instanceof PlayerEntity) {
                  if (((PlayerEntity)packet137).isCreative()) {
                     return false;
                  }

                  if (Managers.friendManager.isColor21((PlayerEntity)packet137)) {
                     return false;
                  }
               }

               if (packet137 instanceof AnimalEntity) {
                  return switch ((SpearAuraBabyAdultMode)this.mobAgeFilter.getValue()) {
                     case SPEARAURABABYADULTMODE -> ((AnimalEntity)packet137).isBaby();
                     case Adult -> {
                        if (!((AnimalEntity)packet137).isBaby()) {
                           yield true;
                        } else {
                           yield false;
                        }
                     }
                     case otherSPEARAURABABYADULTMODE -> true;
                  };
               }

               return true;
            }

            return false;
         }
      }

      return false;
   }

   private void computePacket6(Entity packet139) {
      Vec3d vec = BoxUtils.createVector23(packet139.getBoundingBox());
      if (!(client.player.getEyePos().distanceTo(vec) > (Double)this.range.getValue())) {
         if ((Boolean)this.rotate.getValue()) {
            float[] packet140 = RotationUtils.createVector24(vec);
            RotationUtils.getModule9(packet140[0], packet140[1]);
         }

         if (PlacementUtils.isSurroundBlock12) {
            ClientPlayNetworkHandler packet141 = client.player.networkHandler;
            boolean isPacket45 = client.player.isSneaking();
            PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(packet139, isPacket45);
            packet141.sendPacket((Packet)playerInteractEntityC2SPacket);
            client.player.resetLastAttackedTicks();
         } else {
            ClientPlayerEntity packet142 = client.player;
            client.interactionManager.attackEntity((PlayerEntity)packet142, packet139);
         }

         Hand hand = Hand.MAIN_HAND;
         client.player.swingHand(hand);
         Sprint.isSetting75 = true;
         if ((Boolean)this.rotate.getValue()) {
            Managers.movementTracker.setPlayer();
         }
      }
   }

   public Entity computeSprint() {
      return !this.list.isEmpty() ? (Entity)this.list.getFirst() : null;
   }

   @Override
   public String getModuleInfo() {
      return !this.list.isEmpty() ? this.computeSprint().getName().getString() : super.getModuleInfo();
   }

   private boolean isEntity10(Entity entity44) {
      if (entity44 instanceof SlimeEntity) {
         return (Boolean)this.slimes.getValue();
      } else if (entity44 instanceof PlayerEntity) {
         return (Boolean)this.players.getValue();
      } else if (entity44 instanceof VillagerEntity || entity44 instanceof WanderingTraderEntity) {
         return (Boolean)this.villagers.getValue();
      } else if (entity44 instanceof AnimalEntity) {
         return (Boolean)this.animals.getValue();
      } else {
         return entity44 instanceof MobEntity ? (Boolean)this.setting49.getValue() : false;
      }
   }

   private static MatchException createChat() {
      return new MatchException(null, null);
   }
}
