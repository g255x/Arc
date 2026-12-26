package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantments;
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
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.MaceItem;
import net.minecraft.item.ToolItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.ArmorBreakerBabyAdultMode;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.movement.Sprint;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ArmorBreaker extends ClientModule {
   private static ArmorBreaker armorBreaker;
   private final List list;
   Setting numberSetting1;
   Setting booleanSetting1_1;
   Setting targetPriorityMode;
   Setting numberSetting2;
   Setting numberSetting3;
   Setting babyAdultMode;
   Setting booleanSetting2_1;
   Setting booleanSetting3;
   Setting booleanSetting4;
   Setting booleanSetting5;
   Setting booleanSetting6;
   Setting booleanSetting7;
   Setting booleanSetting8;
   Setting booleanSetting9;
   boolean lastIsSetting;
   int setting30;
   public static boolean y;

   public ArmorBreaker() {
      super("ArmorBreaker", "Attacks specified entities around you", ModuleCategory.COMBAT, 700);
      this.list = new ArrayList();
      this.numberSetting1 = this.registerSetting(new NumberSetting("Shifts", "Magic", 0, 10, 100));
      this.booleanSetting1_1 = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the target", true));
      this.targetPriorityMode = this.registerSetting(
         new EnumSetting("SortPriority", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values())
      );
      this.numberSetting2 = this.registerSetting(new NumberSetting("Range", "The maximum range the entity can be to attack it", 0.0, 3.0, 6.0));
      this.numberSetting3 = this.registerSetting(new NumberSetting("WallsRange", "The maximum range the entity can be attacked through walls", 0.0, 3.0, 6.0));
      this.babyAdultMode = this.registerSetting(
         new EnumSetting("MobAgeFilter", "Determines the age of the mobs to target (baby, adult, or both)", ArmorBreakerBabyAdultMode.Adult, ArmorBreakerBabyAdultMode.values())
      );
      this.booleanSetting2_1 = this.registerSetting(new BooleanSetting("IgnoreNamed", "Whether or not to attack mobs with a name", false));
      this.booleanSetting3 = this.registerSetting(new BooleanSetting("IgnorePassive", "Will only attack sometimes passive mobs if they are targeting you", true));
      this.booleanSetting4 = this.registerSetting(new BooleanSetting("IgnoreTamed", "Will avoid attacking mobs you tamed", false));
      this.booleanSetting5 = this.registerSetting(new BooleanSetting("Players", "Entities to attack", true));
      this.booleanSetting6 = this.registerSetting(new BooleanSetting("Mobs", "Entities to attack", false));
      this.booleanSetting7 = this.registerSetting(new BooleanSetting("Animals", "Entities to attack", false));
      this.booleanSetting8 = this.registerSetting(new BooleanSetting("Villagers", "Entities to attack", false));
      this.booleanSetting9 = this.registerSetting(new BooleanSetting("Slimes", "Entities to attack", false));
      this.lastIsSetting = false;
      this.setting30 = -1;
      armorBreaker = this;
   }

   public static ArmorBreaker createSetting49() {
      return armorBreaker;
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   @Override
   protected void onDisable() {
      this.setting30 = -1;
      this.lastIsSetting = false;
   }

   @EventListener
   public void createEvent31(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (TargetUtils.computeTarget(client.player) != GameMode.SPECTATOR && !Blink.isSetting41()) {
         this.list.clear();
         final ArmorBreaker armorBreaker2 = this;
         TargetUtils.createTarget7(this.list, new Predicate() {
            @Override
            public boolean test(Object tickEntitiesPreEvent) {
               return armorBreaker2.isSetting16((Entity)tickEntitiesPreEvent);
            }
         }, (TargetPriority)this.targetPriorityMode.getValue(), 1);
         if (!this.list.isEmpty()) {
            Object setting274 = this.list.getFirst();
            Vec3d vec = BoxUtils.createVector23(((Entity)setting274).getBoundingBox());
            if (!(client.player.getEyePos().distanceTo(vec) > (Double)this.numberSetting2.getValue())) {
               int setting275 = -1;
               int setting276 = 0;

               do {
                  PlayerInventory setting277 = client.player.getInventory();
                  int setting278 = setting276;
                  ComponentMap componentMap = setting277.getStack(setting278).getComponents();
                  ComponentType componentType = DataComponentTypes.ENCHANTMENTS;
                  Object setting279 = componentMap.get(componentType);
                  if (setting279 != null) {
                     Iterator slot275 = ((ItemEnchantmentsComponent)setting279).getEnchantments().iterator();

                     while (slot275.hasNext()) {
                        Object chat41 = slot275.next();
                        if (((RegistryEntry)chat41).getKey().isPresent() && ((RegistryEntry)chat41).getKey().get().equals(Enchantments.BREACH)) {
                           setting275 = setting276;
                           break;
                        }
                     }
                  }
               } while (++setting276 < 9);

               if (setting274 instanceof LivingEntity && ((LivingEntity)setting274).hurtTime <= 2) {
                  ChatUtils.createChat6("Reset");
                  this.lastIsSetting = false;
                  this.setting30 = -1;
               }

               if ((Boolean)this.booleanSetting1_1.getValue()) {
                  float[] setting280 = RotationUtils.createVector24(vec);
                  RotationUtils.getModule9(setting280[0], setting280[1]);
               }

               for (int index82 = 0; index82 < (Integer)this.numberSetting1.getValue(); index82++) {
                  Item setting281;
                  if (this.setting30 != -1) {
                     PlayerInventory playerInventory = client.player.getInventory();
                     int setting282 = this.setting30;
                     setting281 = playerInventory.getStack(setting282).getItem();
                     if (!(setting281 instanceof MaceItem) && !(setting281 instanceof ToolItem)) {
                        ChatUtils.createChat6("Empty stack");
                        this.setting30 = -1;
                     }

                     this.setting30++;
                     if (this.setting30 == setting275) {
                        this.setting30++;
                     }

                     if (this.setting30 > 8) {
                        if (this.lastIsSetting) {
                           Managers.inventoryTracker.computeSlot10(setting275 - 1);
                           break;
                        }

                        this.setting30 = 0;
                        this.lastIsSetting = true;
                     }

                     do {
                        playerInventory = client.player.getInventory();
                        int slot276 = this.setting30;
                        Item slot277 = playerInventory.getStack(slot276).getItem();
                        if (slot277 instanceof MaceItem || slot277 instanceof ToolItem) {
                           break;
                        }

                        this.setting30++;
                     } while (this.setting30 < 9);
                  } else {
                     do {
                        this.setting30++;
                        PlayerInventory playerInventory2 = client.player.getInventory();
                        int chat42 = this.setting30;
                        setting281 = playerInventory2.getStack(chat42).getItem();
                     } while ((setting281 instanceof MaceItem || setting281 instanceof ToolItem) && this.setting30 < 9);
                  }

                  if (this.setting30 >= 9) {
                     break;
                  }

                  ChatUtils.createChat6("Current:" + this.setting30 + " Sharp:" + this.lastIsSetting);
                  if (this.lastIsSetting) {
                     Managers.inventoryTracker.createEvent22(setting275);
                  }

                  ClientPlayNetworkHandler network2 = client.player.networkHandler;
                  boolean isPacket36 = client.player.isSneaking();
                  PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack((Entity)setting274, isPacket36);
                  network2.sendPacket((Packet)playerInteractEntityC2SPacket);
                  Hand hand = Hand.MAIN_HAND;
                  client.player.swingHand(hand);
                  Managers.inventoryTracker.computeSlot10(this.setting30);
                  if (this.lastIsSetting) {
                     break;
                  }
               }

               client.player.resetLastAttackedTicks();
               Sprint.isSetting75 = true;
               if ((Boolean)this.booleanSetting1_1.getValue()) {
                  Managers.movementTracker.setPlayer();
               }
            }
         }
      }
   }

   boolean isSetting16(Entity setting283) {
      ClientPlayerEntity setting284 = client.player;
      if (!setting283.equals(setting284)) {
         Entity setting285 = client.cameraEntity;
         if (!setting283.equals(setting285)) {
            if ((!(setting283 instanceof LivingEntity) || !((LivingEntity)setting283).isDead()) && setting283.isAlive()) {
               Vec3d vec = BoxUtils.createVector22(client.player.getEyePos(), setting283.getBoundingBox());
               if (client.player.getEyePos().distanceTo(vec) > (Double)this.numberSetting2.getValue()) {
                  return false;
               }

               if (!this.isSetting17(setting283)) {
                  return false;
               }

               if ((Boolean)this.booleanSetting2_1.getValue() && setting283.hasCustomName()) {
                  return false;
               }

               if (!WorldUtils.isVector3(setting283) && client.player.getEyePos().distanceTo(vec) > (Double)this.numberSetting3.getValue()) {
                  return false;
               }

               if ((Boolean)this.booleanSetting4.getValue() && setting283 instanceof Tameable && ((Tameable)setting283).getOwnerUuid() != null) {
                  UUID setting286 = ((Tameable)setting283).getOwnerUuid();
                  UUID setting287 = client.player.getUuid();
                  if (setting286.equals(setting287)) {
                     return false;
                  }
               }

               if ((Boolean)this.booleanSetting3.getValue()) {
                  byte setting288 = 0;

                  label105:
                  while (true) {
                     byte setting289 = setting288;
                     switch (setting283 == null
                        ? -1
                        : (
                           setting289 <= 0 && setting283 instanceof EndermanEntity
                              ? 0
                              : (setting289 <= 1 && setting283 instanceof ZombifiedPiglinEntity ? 1 : (setting289 <= 2 && setting283 instanceof WolfEntity ? 2 : 3))
                        )) {
                        case 0:
                           if (!((EndermanEntity)setting283).isAngry()) {
                              return false;
                           }

                           setting288 = 1;
                           break;
                        case 1:
                           if (!((ZombifiedPiglinEntity)setting283).isAttacking()) {
                              return false;
                           }

                           setting288 = 2;
                           break;
                        case 2:
                           if (!((WolfEntity)setting283).isAttacking()) {
                              return false;
                           }

                           setting288 = 3;
                           break;
                        default:
                           break label105;
                     }
                  }
               }

               if (setting283 instanceof PlayerEntity) {
                  if (((PlayerEntity)setting283).isCreative()) {
                     return false;
                  }

                  if (Managers.friendManager.isColor21((PlayerEntity)setting283)) {
                     return false;
                  }
               }

               if (setting283 instanceof AnimalEntity) {
                  return switch ((ArmorBreakerBabyAdultMode)this.babyAdultMode.getValue()) {
                     case ARMORBREAKERBABYADULTMODE -> ((AnimalEntity)setting283).isBaby();
                     case Adult -> {
                        if (!((AnimalEntity)setting283).isBaby()) {
                           yield true;
                        } else {
                           yield false;
                        }
                     }
                     case otherARMORBREAKERBABYADULTMODE -> true;
                  };
               }

               return true;
            }

            return false;
         }
      }

      return false;
   }

   public Entity computeSetting17() {
      return !this.list.isEmpty() ? (Entity)this.list.getFirst() : null;
   }

   @Override
   public String getModuleInfo() {
      return !this.list.isEmpty() ? this.computeSetting17().getName().getString() : super.getModuleInfo();
   }

   private boolean isSetting17(Entity setting290) {
      if (setting290 instanceof SlimeEntity) {
         return (Boolean)this.booleanSetting9.getValue();
      } else if (setting290 instanceof PlayerEntity) {
         return (Boolean)this.booleanSetting5.getValue();
      } else if (setting290 instanceof VillagerEntity || setting290 instanceof WanderingTraderEntity) {
         return (Boolean)this.booleanSetting8.getValue();
      } else if (setting290 instanceof AnimalEntity) {
         return (Boolean)this.booleanSetting7.getValue();
      } else {
         return setting290 instanceof MobEntity ? (Boolean)this.booleanSetting6.getValue() : false;
      }
   }

   private static MatchException getColor() {
      return new MatchException(null, null);
   }
}
