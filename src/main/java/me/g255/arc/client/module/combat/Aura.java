package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageSources;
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
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.AuraBabyAdultMode;
import me.g255.arc.client.model.combat.AuraIgnoreBreakMode;
import me.g255.arc.client.model.combat.AuraNoneNormalMode;
import me.g255.arc.client.model.combat.AuraSwitchRandomMode;
import me.g255.arc.client.model.combat.AuraSwordAxeMode;
import me.g255.arc.client.model.combat.CurrentAverageMode;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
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

public class Aura extends Multitask {
   private static Aura setting33;
   private final List list = new ArrayList();
   Setting weapon = this.registerSetting(new EnumSetting("Weapon", "Only attacks an entity when a specified weapon is in your hand", AuraSwordAxeMode.nextAURASWORDAXEMODE, AuraSwordAxeMode.values()));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the target", true));
   Setting swing = this.registerSetting(new EnumSetting("Swing", "Swing side for attack", SwingMode.Normal, SwingMode.values()));
   Setting autoSwitch = this.registerSetting(new EnumSetting("AutoSwitch", "Switches to your selected weapon when attacking the target", AuraNoneNormalMode.AURANONENORMALMODE, AuraNoneNormalMode.values()));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting shieldMode = this.registerSetting(new EnumSetting("ShieldMode", "Will try and use an axe to break target shields", AuraIgnoreBreakMode.Break, AuraIgnoreBreakMode.values()));
   Setting sortPriority = this.registerSetting(new EnumSetting("SortPriority", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting maxTargets = this.registerSetting(new NumberSetting("MaxTargets", "How many entities to target at once", 1, 1, 10));
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", AuraSwitchRandomMode.Switch, AuraSwitchRandomMode.values(), this::isModeVisible));
   Setting range = this.registerSetting(new NumberSetting("Range", "The maximum range the entity can be to attack it", 0.0, 3.0, 6.0));
   Setting wallsRange = this.registerSetting(new NumberSetting("WallsRange", "The maximum range the entity can be attacked through walls", 0.0, 3.0, 6.0));
   Setting mobAgeFilter = this.registerSetting(new EnumSetting("MobAgeFilter", "Determines the age of the mobs to target (baby, adult, or both)", AuraBabyAdultMode.Adult, AuraBabyAdultMode.values()));
   Setting ignoreNamed = this.registerSetting(new BooleanSetting("IgnoreNamed", "Whether or not to attack mobs with a name", false));
   Setting ignorePassive = this.registerSetting(new BooleanSetting("IgnorePassive", "Will only attack sometimes passive mobs if they are targeting you", true));
   Setting ignoreTamed = this.registerSetting(new BooleanSetting("IgnoreTamed", "Will avoid attacking mobs you tamed", false));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Reverse", "Reverse the entity knock back", false));
   Setting currentAverageMode = this.registerSetting(new EnumSetting("TpsSync", "", CurrentAverageMode.CURRENTAVERAGEMODE, CurrentAverageMode.values()));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("CustomDelay", "Use a custom delay instead of the vanilla cooldown", false));
   Setting hitDelay = this.registerSetting(new NumberSetting("HitDelay", "How fast you hit the entity", 0.0F, 11.0F, 60.0F, this.booleanSetting2_1::getValue));
   Setting attackCD = this.registerSetting(new NumberSetting("AttackCD", "How fast you hit the entity", 0.0F, 1.0F, 2.0F, this::isAttackCDVisible));
   Setting switchDelay = this.registerSetting(new NumberSetting("SwitchDelay", "How many ticks to wait before hitting an entity after switching hotbar slots", 0, 0, 10));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Entities to attack", true));
   Setting setting34 = this.registerSetting(new BooleanSetting("Mobs", "Entities to attack", false));
   Setting animals = this.registerSetting(new BooleanSetting("Animals", "Entities to attack", false));
   Setting villagers = this.registerSetting(new BooleanSetting("Villagers", "Entities to attack", false));
   Setting slimes = this.registerSetting(new BooleanSetting("Slimes", "Entities to attack", false));
   StopwatchImpl stopwatchImpl = new StopwatchImpl();
   int setting31;
   private int setting32;
   public static boolean firstIsSetting;

   public Aura() {
      super("Aura", "Attacks specified entities around you", ModuleCategory.COMBAT, 700);
      setting33 = this;
   }

   public static Aura createEvent46() {
      return setting33;
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   @EventListener
   public void createSetting77(TickEntitiesPreEvent tickEntitiesPreEvent) {
      this.setting32--;
      if (TargetUtils.computeTarget(client.player) != GameMode.SPECTATOR) {
         if ((Boolean)this.breakSetting.getValue() || !this.isFriend(true)) {
            if (!Blink.isSetting41()) {
               this.list.clear();
               final Aura setting291 = this;
               TargetUtils.createTarget7(this.list, new Predicate() {
                  @Override
                  public boolean test(Object tickEntitiesPreEvent) {
                     return setting291.isDistance16((Entity)tickEntitiesPreEvent);
                  }
               }, (TargetPriority)this.sortPriority.getValue(), (Integer)this.maxTargets.getValue());
               if (!this.list.isEmpty()) {
                  if (this.isMovement2()) {
                     if (this.isSetting31()) {
                        this.computeIndex5();
                     }
                  } else {
                     if (this.autoSwitch.getValue() != AuraNoneNormalMode.AURANONENORMALMODE) {
                        if (this.autoSwitch.getValue() == AuraNoneNormalMode.Silent && !this.isSetting31()) {
                           return;
                        }
                        StackSlotHelper stackSlotHelper = new StackSlotHelper(switch ((AuraSwordAxeMode)this.weapon.getValue()) {
                           case Sword -> new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return Aura.isSetting32((ItemStack)tickEntitiesPreEvent);
                              }
                           };
                           case AURASWORDAXEMODE -> new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return Aura.isSetting33((ItemStack)tickEntitiesPreEvent);
                              }
                           };
                           case otherAURASWORDAXEMODE -> new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return Aura.isItemStack9((ItemStack)tickEntitiesPreEvent);
                              }
                           };
                           case Trident -> new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return Aura.isItemStack8((ItemStack)tickEntitiesPreEvent);
                              }
                           };
                           case nextAURASWORDAXEMODE -> new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return Aura.isItemStack7((ItemStack)tickEntitiesPreEvent);
                              }
                           };
                           default -> new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return Aura.isEntity9((ItemStack)tickEntitiesPreEvent);
                              }
                           };
                        }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                        int event757 = Managers.inventoryTracker.getSelectedSlot();
                        if (this.isEvent20()) {
                           StackSlotHelper stackSlotHelper2 = new StackSlotHelper(new Predicate() {
                              @Override
                              public boolean test(Object tickEntitiesPreEvent) {
                                 return Aura.isEntity8((ItemStack)tickEntitiesPreEvent);
                              }
                           }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                           if (stackSlotHelper2.isSlotValid()) {
                              stackSlotHelper = stackSlotHelper2;
                           }
                        }

                        if (stackSlotHelper.isSlotValid()) {
                           if (this.autoSwitch.getValue() == AuraNoneNormalMode.Silent) {
                              stackSlotHelper.swapToSlot(event757);
                              this.computeIndex5();
                              stackSlotHelper.swapToSlotWithMode(event757);
                           } else {
                              stackSlotHelper.swapToSlot(event757);
                              if (this.swapAction.getValue() == SwapMode.Hotbar) {
                                 PlayerInventory slot278 = client.player.getInventory();
                                 int slot279 = stackSlotHelper.getSlot5();
                                 slot278.selectedSlot = slot279;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void computeIndex5() {
      if (this.list.size() > 1) {
         switch ((AuraSwitchRandomMode)this.mode.getValue()) {
            case Switch:
               if (this.setting31 >= this.list.size()) {
                  this.setting31 = 0;
               }

               int index83 = this.setting31;
               this.computeSetting28((Entity)this.list.get(index83));
               this.setting31++;
               break;
            case Random:
               List index84 = this.list;
               Random index85 = random2;
               int index86 = this.list.size();
               int index87 = index85.nextInt(index86);
               this.computeSetting28((Entity)index84.get(index87));
               break;
            case Multi:
               List index88 = this.list;
               final Aura index89 = this;
               Consumer consumer = new Consumer() {
                  @Override
                  public void accept(Object index90) {
                     index89.computeSetting28((Entity)index90);
                  }
               };
               index88.forEach(consumer);
         }
      } else {
         List entity29 = this.list;
         final Aura event758 = this;
         Consumer consumer2 = new Consumer() {
            @Override
            public void accept(Object event759) {
               event758.computeSetting28((Entity)event759);
            }
         };
         entity29.forEach(consumer2);
      }
   }

   @EventListener
   private void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if (sendImmediatelyEvent.getPacket() instanceof UpdateSelectedSlotC2SPacket) {
         this.setting32 = (Integer)this.switchDelay.getValue();
      }
   }

   private boolean isEvent20() {
      Iterator event760 = this.list.iterator();

      while (event760.hasNext()) {
         Entity event761 = (Entity)event760.next();
         if (event761 instanceof PlayerEntity) {
            PlayerEntity damage2 = (PlayerEntity)event761;
            DamageSources damage3 = client.world.getDamageSources();
            ClientPlayerEntity damage4 = client.player;
            DamageSource damageSource = damage3.playerAttack((PlayerEntity)damage4);
            if (damage2.blockedByShield(damageSource) && this.shieldMode.getValue() == AuraIgnoreBreakMode.Break) {
               return true;
            }
         }
      }

      return false;
   }

   boolean isDistance16(Entity distance64) {
      ClientPlayerEntity distance65 = client.player;
      if (!distance64.equals(distance65)) {
         Entity distance66 = client.cameraEntity;
         if (!distance64.equals(distance66)) {
            if ((!(distance64 instanceof LivingEntity) || !((LivingEntity)distance64).isDead()) && distance64.isAlive()) {
               Vec3d vec = BoxUtils.createVector22(client.player.getEyePos(), distance64.getBoundingBox());
               if (client.player.getEyePos().distanceTo(vec) > (Double)this.range.getValue()) {
                  return false;
               }

               if (!this.isEntity7(distance64)) {
                  return false;
               }

               if ((Boolean)this.ignoreNamed.getValue() && distance64.hasCustomName()) {
                  return false;
               }

               if (!WorldUtils.isVector3(distance64) && client.player.getEyePos().distanceTo(vec) > (Double)this.wallsRange.getValue()) {
                  return false;
               }

               if ((Boolean)this.ignoreTamed.getValue() && distance64 instanceof Tameable && ((Tameable)distance64).getOwnerUuid() != null) {
                  UUID distance67 = ((Tameable)distance64).getOwnerUuid();
                  UUID distance68 = client.player.getUuid();
                  if (distance67.equals(distance68)) {
                     return false;
                  }
               }

               if ((Boolean)this.ignorePassive.getValue()) {
                  byte entity30 = 0;

                  label111:
                  while (true) {
                     byte entity31 = entity30;
                     switch (distance64 == null
                        ? -1
                        : (
                           entity31 <= 0 && distance64 instanceof EndermanEntity
                              ? 0
                              : (entity31 <= 1 && distance64 instanceof ZombifiedPiglinEntity ? 1 : (entity31 <= 2 && distance64 instanceof WolfEntity ? 2 : 3))
                        )) {
                        case 0:
                           if (!((EndermanEntity)distance64).isAngry()) {
                              return false;
                           }

                           entity30 = 1;
                           break;
                        case 1:
                           if (!((ZombifiedPiglinEntity)distance64).isAttacking()) {
                              return false;
                           }

                           entity30 = 2;
                           break;
                        case 2:
                           if (!((WolfEntity)distance64).isAttacking()) {
                              return false;
                           }

                           entity30 = 3;
                           break;
                        default:
                           break label111;
                     }
                  }
               }

               if (distance64 instanceof PlayerEntity) {
                  if (((PlayerEntity)distance64).isCreative()) {
                     return false;
                  }

                  if (Managers.friendManager.isColor21((PlayerEntity)distance64)) {
                     return false;
                  }

                  if (this.shieldMode.getValue() == AuraIgnoreBreakMode.Ignore) {
                     PlayerEntity friend4 = (PlayerEntity)distance64;
                     DamageSources friend5 = client.world.getDamageSources();
                     ClientPlayerEntity friend6 = client.player;
                     DamageSource damageSource = friend5.playerAttack((PlayerEntity)friend6);
                     if (friend4.blockedByShield(damageSource)) {
                        return false;
                     }
                  }
               }

               if (distance64 instanceof AnimalEntity) {
                  return switch ((AuraBabyAdultMode)this.mobAgeFilter.getValue()) {
                     case AURABABYADULTMODE -> ((AnimalEntity)distance64).isBaby();
                     case Adult -> {
                        if (!((AnimalEntity)distance64).isBaby()) {
                           yield true;
                        } else {
                           yield false;
                        }
                     }
                     case otherAURABABYADULTMODE -> true;
                  };
               }

               return true;
            }

            return false;
         }
      }

      return false;
   }

   private boolean isSetting31() {
      if (this.setting32 > 0) {
         return false;
      }

      if ((Boolean)this.booleanSetting2_1.getValue()) {
         return this.stopwatchImpl.hasElapsed((Float)this.hitDelay.getValue() * 50.0F * Managers.entityManager.createIndex13((CurrentAverageMode)this.currentAverageMode.getValue()));
      }

      boolean isSetting113;
      if (client.player.getAttackCooldownProgress(0.5F) >= (Float)this.attackCD.getValue()) {
         isSetting113 = true;
      } else {
         isSetting113 = false;
      }

      return isSetting113;
   }

   void computeSetting28(Entity setting292) {
      Vec3d vec = BoxUtils.createVector23(setting292.getBoundingBox());
      if (!(client.player.getEyePos().distanceTo(vec) > (Double)this.range.getValue())) {
         if ((Boolean)this.rotate.getValue()) {
            float[] setting293 = RotationUtils.createVector24(vec);
            RotationUtils.getModule9(setting293[0], setting293[1]);
         }

         label49: {
            label55: {
               if ((Boolean)this.booleanSetting1_1.getValue() && !Criticals.getPacket8().isEnabled()) {
                  float[] setting294 = RotationUtils.createVector24(vec);
                  RotationUtils.getModule9(setting294[0] - 180.0F, setting294[1]);
                  if (!Managers.vec3dPlayerHelper.isPosition6()) {
                     Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.START_SPRINTING));
                     if (PlacementUtils.isSurroundBlock12) {
                        ClientPlayNetworkHandler network2 = client.player.networkHandler;
                        boolean isSetting114 = client.player.isSneaking();
                        PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(setting292, isSetting114);
                        network2.sendPacket((Packet)playerInteractEntityC2SPacket);
                        client.player.resetLastAttackedTicks();
                     } else {
                        ClientPlayerEntity setting295 = client.player;
                        client.interactionManager.attackEntity((PlayerEntity)setting295, setting292);
                     }

                     Sprint.isSetting75 = true;
                     ((SwingMode)this.swing.getValue()).swingHand(Hand.MAIN_HAND);
                     if (!(Boolean)this.booleanSetting1_1.getValue() || Criticals.getPacket8().isEnabled()) {
                        break label49;
                     }

                     Managers.serverManager.sendPacket('\uf560', new ClientCommandC2SPacket(client.player, Mode.STOP_SPRINTING));
                     break label55;
                  }
               }

               if (PlacementUtils.isSurroundBlock12) {
                  ClientPlayNetworkHandler setting296 = client.player.networkHandler;
                  boolean isSetting115 = client.player.isSneaking();
                  PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket2 = PlayerInteractEntityC2SPacket.attack(setting292, isSetting115);
                  setting296.sendPacket((Packet)playerInteractEntityC2SPacket2);
                  client.player.resetLastAttackedTicks();
               } else {
                  ClientPlayerEntity setting297 = client.player;
                  client.interactionManager.attackEntity((PlayerEntity)setting297, setting292);
               }

               Sprint.isSetting75 = true;
               ((SwingMode)this.swing.getValue()).swingHand(Hand.MAIN_HAND);
               if (!(Boolean)this.booleanSetting1_1.getValue() || Criticals.getPacket8().isEnabled()) {
                  break label49;
               }
            }

            if ((Boolean)this.rotate.getValue()) {
               float[] setting298 = RotationUtils.createVector24(vec);
               RotationUtils.getModule9(setting298[0], setting298[1]);
            }
         }

         if ((Boolean)this.rotate.getValue()) {
            Managers.movementTracker.setPlayer();
         }

         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
      }
   }

   private boolean isMovement2() {
      if (SpearFix.isEvent32(client.player.getMainHandStack())) {
         return false;
      }

      if (this.isEvent20()) {
         return client.player.getMainHandStack().getItem() instanceof AxeItem;
      }

      return switch ((AuraSwordAxeMode)this.weapon.getValue()) {
         case Sword -> client.player.getMainHandStack().getItem() instanceof SwordItem;
         case AURASWORDAXEMODE -> client.player.getMainHandStack().getItem() instanceof AxeItem;
         case otherAURASWORDAXEMODE -> client.player.getMainHandStack().getItem() instanceof MaceItem;
         case Trident -> client.player.getMainHandStack().getItem() instanceof TridentItem;
         case nextAURASWORDAXEMODE -> {
            if (!(client.player.getMainHandStack().getItem() instanceof AxeItem)
               && !(client.player.getMainHandStack().getItem() instanceof SwordItem)
               && !(client.player.getMainHandStack().getItem() instanceof MaceItem)
               && !(client.player.getMainHandStack().getItem() instanceof TridentItem)) {
               yield false;
            } else {
               yield true;
            }
         }
         default -> true;
      };
   }

   public Entity computeEntity6() {
      return !this.list.isEmpty() ? (Entity)this.list.getFirst() : null;
   }

   @Override
   public String getModuleInfo() {
      return !this.list.isEmpty() ? this.computeEntity6().getName().getString() : super.getModuleInfo();
   }

   private boolean isEntity7(Entity entity32) {
      if (entity32 instanceof SlimeEntity) {
         return (Boolean)this.slimes.getValue();
      } else if (entity32 instanceof PlayerEntity) {
         return (Boolean)this.players.getValue();
      } else if (entity32 instanceof VillagerEntity || entity32 instanceof WanderingTraderEntity) {
         return (Boolean)this.villagers.getValue();
      } else if (entity32 instanceof AnimalEntity) {
         return (Boolean)this.animals.getValue();
      } else {
         return entity32 instanceof MobEntity ? (Boolean)this.setting34.getValue() : false;
      }
   }

   static boolean isEntity8(ItemStack stack) {
      return stack.getItem() instanceof AxeItem;
   }

   static boolean isEntity9(ItemStack stack) {
      return true;
   }

   static boolean isItemStack7(ItemStack stack) {
      boolean firstIsItemStack;
      if (!(stack.getItem() instanceof AxeItem)
         && !(stack.getItem() instanceof SwordItem)
         && !(stack.getItem() instanceof MaceItem)
         && !(stack.getItem() instanceof TridentItem)) {
         firstIsItemStack = false;
      } else {
         firstIsItemStack = true;
      }

      return firstIsItemStack;
   }

   static boolean isItemStack8(ItemStack stack) {
      return stack.getItem() instanceof TridentItem;
   }

   static boolean isItemStack9(ItemStack stack) {
      return stack.getItem() instanceof MaceItem;
   }

   static boolean isSetting32(ItemStack stack) {
      return stack.getItem() instanceof SwordItem;
   }

   static boolean isSetting33(ItemStack stack) {
      return stack.getItem() instanceof AxeItem;
   }

   private Boolean isAttackCDVisible() {
      boolean isSetting116;
      if (!(Boolean)this.booleanSetting2_1.getValue()) {
         isSetting116 = true;
      } else {
         isSetting116 = false;
      }

      return isSetting116;
   }

   private Boolean isModeVisible() {
      boolean isSetting117;
      if ((Integer)this.maxTargets.getValue() > 1) {
         isSetting117 = true;
      } else {
         isSetting117 = false;
      }

      return isSetting117;
   }

   private static MatchException createTarget15() {
      return new MatchException(null, null);
   }
}
