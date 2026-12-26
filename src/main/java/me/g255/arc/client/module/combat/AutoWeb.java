package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.AutoWebAllOnGroundMode;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.EntityVec3dUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoWeb extends Multitask {
   private static final Set setting42 = new HashSet();
   private static final Set setting43 = new HashSet();
   private static final Set setting44 = new HashSet();
   private final List list = new ArrayList();
   private final Vec3d[] setting45 = new Vec3d[]{createVector18(0.3, 0.3), createVector18(0.3, -0.3), createVector18(-0.3, 0.3), createVector18(-0.3, -0.3)};
   Setting target = this.registerSetting(new EnumSetting("Target", "Target selector", AutoWebAllOnGroundMode.AUTOWEBALLONGROUNDMODE, AutoWebAllOnGroundMode.values()));
   Setting targetRange = this.registerSetting(new NumberSetting("TargetRange", "The maximum range the entity can be to attack it", 0.0, 5.0, 8.0));
   Setting sort = this.registerSetting(new EnumSetting("Sort", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting newSurroundBlock = this.registerSetting(new BooleanSetting("Feet", "Trap the enemy's feet", true));
   Setting tempSurroundBlock = this.registerSetting(new BooleanSetting("Face", "Trap the enemy's face", true));
   Setting head = this.registerSetting(new BooleanSetting("Head", "Trap the enemy's head", true));
   Setting headGroundOnly = this.registerSetting(new BooleanSetting("HeadGroundOnly", "Only players on the ground", true));
   Setting down = this.registerSetting(new BooleanSetting("Down", "Place webs beneath the enemy", false));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Delay, in ticks, between placements", 0, 2, 20));
   Setting firstSurroundBlock = this.registerSetting(new NumberSetting("BPT", "in places, number of blocks", 1, 1, 8));
   Setting maxPlacements = this.registerSetting(new NumberSetting("MaxPlacements", "Maximum placement of webs", 1, 1, 8));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the obsidian being placed", true));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "The distance of your block reach", 0.0, 4.5, 6.0));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting extrapolationTicks = this.registerSetting(new NumberSetting("ExtrapolationTicks", "Accounts for motion when calculating enemy positions, not fully accurate.", 0, 0, 10));
   Setting groundOnly = this.registerSetting(new BooleanSetting("GroundOnly", "Works only when you are standing on blocks", false));
   Setting pauseOnFlying = this.registerSetting(new BooleanSetting("PauseOnFlying", "Pauses the current process while you are flying", false));
   Setting pauseInFluid = this.registerSetting(new BooleanSetting("PauseInFluid", "Pauses the current process while you are swimming", false));
   Setting disableOnDeath = this.registerSetting(new BooleanSetting("DisableOnDeath", "Toggles off when you die", true));
   private int z;

   public AutoWeb() {
      super("AutoWeb", "Automatically traps nearby entities in webs", ModuleCategory.COMBAT);
   }

   @Override
   public void onDisable() {
      this.z = 0;
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   @EventListener
   private void computeEvent23(TickEntitiesPreEvent tickEntitiesPreEvent) {
      setting42.clear();
      setting43.clear();
      setting44.clear();
      this.list.clear();
      if (this.z > 0) {
         this.z--;
      } else {
         this.z = (Integer)this.delay.getValue();
         if ((Boolean)this.groundOnly.getValue() && !client.player.isOnGround()) {
            ClientWorld setting313 = client.world;
            BlockPos pos = client.player.getBlockPos();
            if (!(setting313.getBlockState(pos).getBlock() instanceof LadderBlock)) {
               return;
            }
         }

         if (!(Boolean)this.pauseOnFlying.getValue() || !client.player.isFallFlying()) {
            if (!(Boolean)this.pauseInFluid.getValue() || !client.player.isInFluid()) {
               if ((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem()) {
                  if (!Blink.isSetting41()) {
                     final AutoWeb autoWeb = this;
                     TargetUtils.createTarget7(this.list, new Predicate() {
                        @Override
                        public boolean test(Object tickEntitiesPreEvent) {
                           return autoWeb.isPacket8((Entity)tickEntitiesPreEvent);
                        }
                     }, (TargetPriority)this.sort.getValue(), 1);
                     if (!this.list.isEmpty()) {
                        Entity setting314 = (Entity)this.list.getFirst();
                        int event775 = 0;
                        Vec3d[] event776 = this.setting45;
                        int event777 = event776.length;

                        for (int index107 = 0; index107 < event777; index107++) {
                           Vec3d vec = event776[index107];
                           Vec3d target15 = setting314.getPos().add(vec);
                           Vec3d target16 = EntityVec3dUtils.createRange4(setting314, (Integer)this.extrapolationTicks.getValue());
                           Vec3d position139 = target15.add(target16);
                           Mutable mutable = new Mutable(position139.x, position139.y, position139.z);
                           if ((Boolean)this.down.getValue()
                              && !CollisionUtils.isBox4(setting314, new Box(setting314.getPos().add(-0.3, 0.0, -0.3), setting314.getPos().add(0.3, -0.5, 0.3)))) {
                              Set set = setting43;
                              BlockPos position140 = mutable.down();
                              set.add(position140);
                           }

                           if ((Boolean)this.newSurroundBlock.getValue()) {
                              setting42.add(mutable);
                           }

                           if ((Boolean)this.tempSurroundBlock.getValue()) {
                              Set position141 = setting42;
                              BlockPos position142 = mutable.up();
                              position141.add(position142);
                           }

                           if ((Boolean)this.head.getValue() && (!(Boolean)this.headGroundOnly.getValue() || setting314.isOnGround())) {
                              Set position143 = setting44;
                              BlockPos position144 = mutable.up(2);
                              position143.add(position144);
                           }
                        }

                        if (!setting44.isEmpty()) {
                           boolean isPosition78 = true;
                           Iterator slot287 = setting44.iterator();

                           while (slot287.hasNext()) {
                              BlockPos position145 = (BlockPos)slot287.next();
                              BlockState state = client.world.getBlockState(position145);
                              Block block2 = Blocks.COBWEB;
                              if (state.isOf(block2)) {
                                 isPosition78 = false;
                                 break;
                              }
                           }

                           if (isPosition78) {
                              slot287 = setting44.iterator();

                              while (slot287.hasNext()) {
                                 BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(
                                    (BlockPos)slot287.next(), Items.COBWEB, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                 );
                                 Setting setting315 = this.placeRange;
                                 if (blockPosBlockItemHelper.isSlot15((Double)setting315.getValue(), (Boolean)this.rotate.getValue(), false, 3.0)) {
                                    event775++;
                                    break;
                                 }
                              }
                           }
                        }

                        if (!setting43.isEmpty()) {
                           boolean isSetting119 = true;
                           Iterator setting316 = setting43.iterator();

                           while (setting316.hasNext()) {
                              BlockPos position146 = (BlockPos)setting316.next();
                              BlockState state2 = client.world.getBlockState(position146);
                              Block block3 = Blocks.COBWEB;
                              if (state2.isOf(block3)) {
                                 isSetting119 = false;
                                 break;
                              }
                           }

                           if (isSetting119) {
                              setting316 = setting43.iterator();

                              while (setting316.hasNext()) {
                                 BlockPosBlockItemHelper blockPosBlockItemHelper2 = new BlockPosBlockItemHelper(
                                    (BlockPos)setting316.next(), Items.COBWEB, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                                 );
                                 Setting setting317 = this.placeRange;
                                 if (blockPosBlockItemHelper2.isSlot15((Double)setting317.getValue(), (Boolean)this.rotate.getValue(), false, 3.0)) {
                                    event775++;
                                    break;
                                 }
                              }
                           }
                        }

                        if (!setting42.isEmpty()) {
                           int setting318 = 0;
                           Iterator setting319 = setting42.iterator();

                           while (setting319.hasNext()) {
                              BlockPos position147 = (BlockPos)setting319.next();
                              BlockState state3 = client.world.getBlockState(position147);
                              Block block4 = Blocks.COBWEB;
                              if (state3.isOf(block4)) {
                                 setting318++;
                              }
                           }

                           if (setting318 >= (Integer)this.maxPlacements.getValue()) {
                              return;
                           }

                           setting319 = setting42.iterator();

                           while (setting319.hasNext()) {
                              BlockPosBlockItemHelper blockPosBlockItemHelper3 = new BlockPosBlockItemHelper(
                                 (BlockPos)setting319.next(), Items.COBWEB, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()
                              );
                              Setting setting320 = this.placeRange;
                              if (blockPosBlockItemHelper3.isSlot15((Double)setting320.getValue(), (Boolean)this.rotate.getValue(), false, 3.0)) {
                                 if (++event775 >= (Integer)this.firstSurroundBlock.getValue()) {
                                    return;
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
   }

   @EventListener
   private void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet event778 = channelRead0Event.getPacket();
         if (event778 instanceof DeathMessageS2CPacket) {
            ClientWorld event779 = client.world;
            int event780 = ((DeathMessageS2CPacket)event778).playerId();
            if (event779.getEntityById(event780) == client.player && (Boolean)this.disableOnDeath.getValue()) {
               this.disable();
            }
         }
      }
   }

   boolean isPacket8(Entity friend23) {
      if (friend23 instanceof PlayerEntity) {
         ClientPlayerEntity packet110 = client.player;
         if (!friend23.equals(packet110)) {
            Entity distance82 = client.cameraEntity;
            if (!friend23.equals(distance82)) {
               if (!((PlayerEntity)friend23).isDead() && friend23.isAlive()) {
                  if (this.target.getValue() == AutoWebAllOnGroundMode.OnGround && !friend23.isOnGround()) {
                     return false;
                  }

                  if (this.target.getValue() == AutoWebAllOnGroundMode.InAir && friend23.isOnGround()) {
                     return false;
                  }

                  if (client.player.distanceTo(friend23) > (Double)this.targetRange.getValue()) {
                     return false;
                  }

                  if (((PlayerEntity)friend23).isCreative()) {
                     return false;
                  }

                  boolean lastIsFriend;
                  if (!Managers.friendManager.isColor21((PlayerEntity)friend23)) {
                     lastIsFriend = true;
                  } else {
                     lastIsFriend = false;
                  }

                  return lastIsFriend;
               }

               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static Vec3d createVector18(double vector63, double vector64) {
      return new Vec3d(vector63, 0.3, vector64);
   }
}
