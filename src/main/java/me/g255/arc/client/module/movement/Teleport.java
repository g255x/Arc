package me.g255.arc.client.module.movement;

import java.awt.Color;
import java.util.Iterator;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.DefaultDegreesMode;
import me.g255.arc.client.model.movement.TeleportClickFreecamMode;
import me.g255.arc.client.model.movement.TeleportPearlSetPositionMode;
import me.g255.arc.client.model.movement.TeleportShortestAccurateMode;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.model.world.SetPositionVanillaMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.KeybindSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.KeybindAction;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.player.Vec3dPlayerUtils;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.EntityBoxUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class Teleport extends ClientModule {
   private static Teleport INSTANCE;
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", TeleportClickFreecamMode.Click, TeleportClickFreecamMode.values()));
   Setting type = this.registerSetting(new EnumSetting("Type", "Teleport type", TeleportPearlSetPositionMode.Vanilla, TeleportPearlSetPositionMode.values()));
   Setting range = this.registerSetting(new NumberSetting("Range", "The range to air place", 0.0F, 40.0F, 200.0F, DefaultDegreesMode.DEFAULT));
   Setting fluids = this.registerSetting(new BooleanSetting("Fluids", "Teleport against fluids", false));
   Setting accuracy = this.registerSetting(new NumberSetting("Accuracy", "Parabolic accuracy", 5.0F, 70.0F, 90.0F, this::isAccuracyVisible));
   Setting priority = this.registerSetting(
      new EnumSetting("Priority", "Priority throwing angle of pearls", TeleportShortestAccurateMode.Shortest, TeleportShortestAccurateMode.values(), this::isPriorityVisible)
   );
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values(), this::isSwapActionVisible));
   Setting swing = this.registerSetting(new EnumSetting("Swing", "Swing side for throw pearl", SwingMode.Normal, SwingMode.values(), this::isSwingVisible));
   Setting yawExtend = this.registerSetting(new NumberSetting("YawExtend", "Yaw extendw", 0.0F, 5.0F, 20.0F, this::isYawExtendVisible));
   Setting minPitch = this.registerSetting(new NumberSetting("MinPitch", "Min pitch", -90.0F, -90.0F, 90.0F, this::isMinPitchVisible));
   Setting maxPitch = this.registerSetting(new NumberSetting("MaxPitch", "Max pitch", -90.0F, 90.0F, 90.0F, this::isMaxPitchVisible));
   Setting key = this.registerSetting(new KeybindSetting("Key", "key", createPosition47(this.getConfigKey() + "-key", this::computeWidget14), this::isKeyVisible));
   public static boolean isSetting77;

   public Teleport() {
      super("Teleport", "Teleport anyway", ModuleCategory.MOVEMENT);
      INSTANCE = this;
      Managers.playerScreenManager.setMovement((KeybindAction)this.key.getValue());
   }

   public static Teleport createSetting113() {
      return INSTANCE;
   }

   public void computeWidget14() {
      if (client.player != null && this.mode.getValue() == TeleportClickFreecamMode.Click && this.isEnabled()) {
         ClientPlayerEntity widget306 = client.player;
         double widget307 = ((Float)this.range.getValue()).floatValue();
         boolean oldIsRange = (Boolean)this.fluids.getValue();
         double range22 = widget307;
         HitResult hitResult = widget306.raycast(range22, 1.0F, oldIsRange);
         if (hitResult instanceof BlockHitResult) {
            BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
            if (client.world.getBlockState(pos).isAir()) {
               return;
            }

            BlockPos range23 = ((BlockHitResult)hitResult).getBlockPos();
            Direction direction = Direction.UP;
            this.computePosition25(range23.offset(direction).toBottomCenterPos());
         }
      }
   }

   public void computePosition25(Vec3d vec) {
      int position321;
      if ((position321 = ((TeleportPearlSetPositionMode)this.type.getValue()).ordinal()) != 0) {
         if (position321 != 1) {
            if (position321 != 2) {
               if (position321 == 3) {
                  Vec3dPlayerUtils.setPacket3(vec, SetPositionVanillaMode.POSITION);
               }
            } else {
               Vec3dPlayerUtils.setPacket3(vec, SetPositionVanillaMode.Vanilla);
            }
         } else {
            Vec3dPlayerUtils.setPacket3(vec, SetPositionVanillaMode.SetPosition);
         }
      } else {
         StackSlotHelper stackSlotHelper = new StackSlotHelper(Items.ENDER_PEARL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
         if (stackSlotHelper.isSlotValid()) {
            float slot371 = Float.NaN;
            float slot372 = 0.0F;
            double slot373 = 1.0E13F;
            float slot374 = RotationUtils.createVector25(vec);
            float slot375 = 0.0F;
            label378:
            if (0.0F <= (Float)this.yawExtend.getValue()) {
               float[] slot376;
               int slot377;
               int slot378;
               float yaw104;
               float yaw105;
               Vec3d yaw106;
               Iterator yaw107;
               double position322;
               double position323;
               double position324;
               double velocity83;
               double vector156;
               double velocity84;
               label496: {
                  label495: {
                     label561: {
                        slot376 = new float[]{1.0F, -1.0F};
                        slot377 = slot376.length;
                        slot378 = 0;
                        if (0 < slot377) {
                           float packet275 = slot376[0];
                           yaw104 = MathHelper.wrapDegrees(slot374 + 0.0F * packet275);
                           if (!Float.isNaN(Float.NaN) && Math.abs(Float.NaN - slot374) < Math.abs(yaw104 - Float.NaN)) {
                              while (true) {
                                 if (!(++slot375 <= (Float)this.yawExtend.getValue())) {
                                    if (!Float.isNaN(Float.NaN)) {
                                       int packet276 = Managers.inventoryTracker.getSelectedSlot();
                                       RotationUtils.getModule9(Float.NaN, 0.0F);
                                       stackSlotHelper.swapToSlot(packet276);
                                       final float packet277 = 0.0F;
                                       final float packet278 = Float.NaN;
                                       Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                                          public Packet predict(int vec) {
                                             return Teleport.createPacket59(packet278, packet277, vec);
                                          }
                                       });
                                       ((SwingMode)this.swing.getValue()).swingHand(Hand.MAIN_HAND);
                                       stackSlotHelper.swapToSlotWithMode(packet276);
                                       RotationUtils.getMovement6();
                                    }

                                    return;
                                 }

                                 slot376 = new float[]{1.0F, -1.0F};
                                 slot377 = slot376.length;
                                 slot378 = 0;
                                 if (0 < slot377) {
                                    packet275 = slot376[0];
                                    yaw104 = MathHelper.wrapDegrees(slot374 + slot375 * packet275);
                                    if (Float.isNaN(Float.NaN) || !(Math.abs(Float.NaN - slot374) < Math.abs(yaw104 - Float.NaN))) {
                                       yaw105 = (Float)this.minPitch.getValue();
                                       break;
                                    }
                                 }
                              }
                           } else {
                              yaw105 = (Float)this.minPitch.getValue();
                           }
                        } else {
                           label492:
                           while (true) {
                              if (!(++slot375 <= (Float)this.yawExtend.getValue())) {
                                 break label378;
                              }

                              slot376 = new float[]{1.0F, -1.0F};
                              slot377 = slot376.length;
                              slot378 = 0;
                              if (0 < slot377) {
                                 float lastTick = slot376[0];
                                 yaw104 = MathHelper.wrapDegrees(slot374 + slot375 * lastTick);
                                 Float.isNaN(Float.NaN);
                                 yaw105 = (Float)this.minPitch.getValue();
                                 if (yaw105 <= (Float)this.maxPitch.getValue()) {
                                    float firstTick = client.getRenderTickCounter().getTickDelta(true);
                                    position322 = EntityBoxUtils.createVector3(client.player.prevX, client.player.getX(), firstTick);
                                    position323 = EntityBoxUtils.createVector3(client.player.prevY, client.player.getY(), firstTick);
                                    position324 = EntityBoxUtils.createVector3(client.player.prevZ, client.player.getZ(), firstTick);
                                    ClientPlayerEntity tempTick = client.player;
                                    EntityPose entityPose = client.player.getPose();
                                    position323 = position323 + tempTick.getEyeHeight(entityPose) - 0.1000000014901161;
                                    position322 -= MathHelper.cos(yaw104 / 180.0F * (float) Math.PI) * 0.16F;
                                    position324 -= MathHelper.sin(yaw104 / 180.0F * (float) Math.PI) * 0.16F;
                                    velocity83 = -MathHelper.sin(yaw104 / 180.0F * (float) Math.PI) * MathHelper.cos(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                                    vector156 = -MathHelper.sin(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                                    velocity84 = MathHelper.cos(yaw104 / 180.0F * (float) Math.PI) * MathHelper.cos(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                                    float velocity85 = MathHelper.sqrt((float)(velocity83 * velocity83 + vector156 * vector156 + velocity84 * velocity84));
                                    velocity83 /= velocity85;
                                    vector156 /= velocity85;
                                    velocity84 /= velocity85;
                                    velocity83 *= 1.5;
                                    vector156 *= 1.5;
                                    velocity84 *= 1.5;
                                    if (client.player.isOnGround()) {
                                       velocity83 += client.player.getVelocity().getX();
                                       velocity84 += client.player.getVelocity().getZ();
                                       yaw106 = new Vec3d(position322, position323, position324);
                                       position322 += velocity83;
                                       position323 += vector156;
                                       position324 += velocity84;
                                       BlockPos pos = BlockPos.ofFloored(position322, position323, position324);
                                       if (client.world.getBlockState(pos).getBlock() != Blocks.WATER) {
                                          velocity83 *= 0.99;
                                          vector156 *= 0.99;
                                          velocity84 *= 0.99;
                                          vector156 -= 0.03F;
                                          Box box = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                                          yaw107 = client.world.getOtherEntities((Entity)null, box).iterator();
                                          break label496;
                                       }
                                       break label495;
                                    }
                                    break label561;
                                 }

                                 while (++slot378 < slot377) {
                                    lastTick = slot376[slot378];
                                    yaw104 = MathHelper.wrapDegrees(slot374 + slot375 * lastTick);
                                    Float.isNaN(Float.NaN);
                                    yaw105 = (Float)this.minPitch.getValue();
                                    if (yaw105 <= (Float)this.maxPitch.getValue()) {
                                       float newTick = client.getRenderTickCounter().getTickDelta(true);
                                       position322 = EntityBoxUtils.createVector3(client.player.prevX, client.player.getX(), newTick);
                                       position323 = EntityBoxUtils.createVector3(client.player.prevY, client.player.getY(), newTick);
                                       position324 = EntityBoxUtils.createVector3(client.player.prevZ, client.player.getZ(), newTick);
                                       ClientPlayerEntity oldTick = client.player;
                                       EntityPose entityPose2 = client.player.getPose();
                                       position323 = position323 + oldTick.getEyeHeight(entityPose2) - 0.1000000014901161;
                                       position322 -= MathHelper.cos(yaw104 / 180.0F * (float) Math.PI) * 0.16F;
                                       position324 -= MathHelper.sin(yaw104 / 180.0F * (float) Math.PI) * 0.16F;
                                       velocity83 = -MathHelper.sin(yaw104 / 180.0F * (float) Math.PI) * MathHelper.cos(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                                       vector156 = -MathHelper.sin(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                                       velocity84 = MathHelper.cos(yaw104 / 180.0F * (float) Math.PI) * MathHelper.cos(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                                       float velocity86 = MathHelper.sqrt((float)(velocity83 * velocity83 + vector156 * vector156 + velocity84 * velocity84));
                                       velocity83 /= velocity86;
                                       vector156 /= velocity86;
                                       velocity84 /= velocity86;
                                       velocity83 *= 1.5;
                                       vector156 *= 1.5;
                                       velocity84 *= 1.5;
                                       if (!client.player.isOnGround()) {
                                          break label561;
                                       }

                                       velocity83 += client.player.getVelocity().getX();
                                       velocity84 += client.player.getVelocity().getZ();

                                       while (true) {
                                          yaw106 = new Vec3d(position322, position323, position324);
                                          position322 += velocity83;
                                          position323 += vector156;
                                          position324 += velocity84;
                                          BlockPos velocity87 = BlockPos.ofFloored(position322, position323, position324);
                                          if (client.world.getBlockState(velocity87).getBlock() == Blocks.WATER) {
                                             break label495;
                                          }

                                          velocity83 *= 0.99;
                                          vector156 *= 0.99;
                                          velocity84 *= 0.99;
                                          vector156 -= 0.03F;
                                          Box position325 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                                          yaw107 = client.world.getOtherEntities((Entity)null, position325).iterator();
                                          double vector157;
                                          double vector158;
                                          double vector159;
                                          if (!yaw107.hasNext()) {
                                             Vec3d vector160 = new Vec3d(position322, position323, position324);
                                             ClientWorld vector161 = client.world;
                                             RaycastContext raycastContext = new RaycastContext(yaw106, vector160, ShapeType.COLLIDER, FluidHandling.NONE, client.player);
                                             BlockHitResult blockHitResult = vector161.raycast(raycastContext);
                                             if (blockHitResult == null || blockHitResult.getType() != Type.BLOCK) {
                                                continue;
                                             }

                                             double vector162 = yaw106.x - vec.x;
                                             double vector163 = yaw106.z - vec.z;
                                             vector157 = Math.sqrt(vector162 * vector162 + vector163 * vector163);
                                             vector158 = Math.abs(yaw106.y - vec.y);
                                             if (!(yaw106.y > vec.y)) {
                                                if (!(vector158 > 0.5) && !(vector157 > 5.0F * (1.0F - ((Float)this.accuracy.getValue() - 1.0F) / 100.0F))) {
                                                   int index184;
                                                   if ((index184 = ((TeleportShortestAccurateMode)this.priority.getValue()).ordinal()) == 0) {
                                                      if (Float.isNaN(Float.NaN) || yaw105 > 0.0F) {
                                                         slot371 = yaw104;
                                                         slot372 = yaw105;
                                                      }

                                                      yaw105 += 2.0F;
                                                      break label492;
                                                   }

                                                   if (index184 == 1) {
                                                      if (vector157 < 1.0E13F) {
                                                         slot371 = yaw104;
                                                         slot372 = yaw105;
                                                         slot373 = vector157;
                                                      }

                                                      yaw105 += 2.0F;
                                                      break label492;
                                                   }

                                                   if (index184 == 2) {
                                                      Float.isNaN(Float.NaN);
                                                      slot371 = yaw104;
                                                      slot372 = yaw105;
                                                      yaw105 += 2.0F;
                                                      break label492;
                                                   }
                                                }

                                                yaw105 += 2.0F;
                                                break label492;
                                             }

                                             vector159 = 2.0;
                                          } else {
                                             Object vector164 = yaw107.next();
                                             if (vector164 == client.player || !((Entity)vector164).canHit()) {
                                                break label496;
                                             }

                                             Vec3d vector165 = new Vec3d(position322, position323, position324);
                                             ClientWorld world2 = client.world;
                                             RaycastContext raycastContext2 = new RaycastContext(yaw106, vector165, ShapeType.COLLIDER, FluidHandling.NONE, client.player);
                                             BlockHitResult blockHitResult2 = world2.raycast(raycastContext2);
                                             if (blockHitResult2 == null || blockHitResult2.getType() != Type.BLOCK) {
                                                yaw105 += 2.0F;
                                                break label492;
                                             }

                                             double vector166 = yaw106.x - vec.x;
                                             double vector167 = yaw106.z - vec.z;
                                             vector157 = Math.sqrt(vector166 * vector166 + vector167 * vector167);
                                             vector158 = Math.abs(yaw106.y - vec.y);
                                             vector159 = !(yaw106.y > vec.y) ? 0.5 : 2.0;
                                          }

                                          label426:
                                          if (!(vector158 > vector159) && !(vector157 > 5.0F * (1.0F - ((Float)this.accuracy.getValue() - 1.0F) / 100.0F))) {
                                             int index185;
                                             if ((index185 = ((TeleportShortestAccurateMode)this.priority.getValue()).ordinal()) != 0) {
                                                if (index185 == 1) {
                                                   if (vector157 < 1.0E13F) {
                                                      slot371 = yaw104;
                                                      slot372 = yaw105;
                                                      slot373 = vector157;
                                                   }

                                                   yaw105 += 2.0F;
                                                   break label492;
                                                }

                                                if (index185 != 2 || !Float.isNaN(Float.NaN) && !(yaw105 < 0.0F)) {
                                                   break label426;
                                                }

                                                slot371 = yaw104;
                                                slot372 = yaw105;
                                                yaw105 += 2.0F;
                                                break label492;
                                             }

                                             if (Float.isNaN(Float.NaN) || yaw105 > 0.0F) {
                                                slot371 = yaw104;
                                                slot372 = yaw105;
                                             }

                                             yaw105 += 2.0F;
                                             break label492;
                                          }

                                          yaw105 += 2.0F;
                                          break label492;
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        label402:
                        while (!(yaw105 <= (Float)this.maxPitch.getValue())) {
                           if (++slot378 < slot377) {
                              float index186 = slot376[slot378];
                              yaw104 = MathHelper.wrapDegrees(slot374 + slot375 * index186);
                              if (Float.isNaN(slot371) || !(Math.abs(slot371 - slot374) < Math.abs(yaw104 - slot371))) {
                                 yaw105 = (Float)this.minPitch.getValue();
                                 continue;
                              }
                           }

                           while (++slot375 <= (Float)this.yawExtend.getValue()) {
                              slot376 = new float[]{1.0F, -1.0F};
                              slot377 = slot376.length;
                              slot378 = 0;
                              if (0 < slot377) {
                                 float slot379 = slot376[0];
                                 yaw104 = MathHelper.wrapDegrees(slot374 + slot375 * slot379);
                                 if (Float.isNaN(slot371) || !(Math.abs(slot371 - slot374) < Math.abs(yaw104 - slot371))) {
                                    yaw105 = (Float)this.minPitch.getValue();
                                    continue label402;
                                 }
                              }
                           }

                           if (!Float.isNaN(slot371)) {
                              int packet279 = Managers.inventoryTracker.getSelectedSlot();
                              RotationUtils.getModule9(slot371, slot372);
                              stackSlotHelper.swapToSlot(packet279);
                              float packet280 = slot371;
                              float packet281 = slot372;
                              final float packet282 = packet281;
                              final float packet283 = packet280;
                              Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                                 public Packet predict(int vec) {
                                    return Teleport.createPacket59(packet283, packet282, vec);
                                 }
                              });
                              ((SwingMode)this.swing.getValue()).swingHand(Hand.MAIN_HAND);
                              stackSlotHelper.swapToSlotWithMode(packet279);
                              RotationUtils.getMovement6();
                           }

                           return;
                        }

                        float slot380 = client.getRenderTickCounter().getTickDelta(true);
                        position322 = EntityBoxUtils.createVector3(client.player.prevX, client.player.getX(), slot380);
                        position323 = EntityBoxUtils.createVector3(client.player.prevY, client.player.getY(), slot380);
                        position324 = EntityBoxUtils.createVector3(client.player.prevZ, client.player.getZ(), slot380);
                        ClientPlayerEntity yaw108 = client.player;
                        EntityPose entityPose3 = client.player.getPose();
                        position323 = position323 + yaw108.getEyeHeight(entityPose3) - 0.1000000014901161;
                        position322 -= MathHelper.cos(yaw104 / 180.0F * (float) Math.PI) * 0.16F;
                        position324 -= MathHelper.sin(yaw104 / 180.0F * (float) Math.PI) * 0.16F;
                        velocity83 = -MathHelper.sin(yaw104 / 180.0F * (float) Math.PI) * MathHelper.cos(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                        vector156 = -MathHelper.sin(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                        velocity84 = MathHelper.cos(yaw104 / 180.0F * (float) Math.PI) * MathHelper.cos(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                        float velocity88 = MathHelper.sqrt((float)(velocity83 * velocity83 + vector156 * vector156 + velocity84 * velocity84));
                        velocity83 /= velocity88;
                        vector156 /= velocity88;
                        velocity84 /= velocity88;
                        velocity83 *= 1.5;
                        vector156 *= 1.5;
                        velocity84 *= 1.5;
                        if (client.player.isOnGround()) {
                           velocity83 += client.player.getVelocity().getX();
                           velocity84 += client.player.getVelocity().getZ();
                           yaw106 = new Vec3d(position322, position323, position324);
                           position322 += velocity83;
                           position323 += vector156;
                           position324 += velocity84;
                           BlockPos velocity89 = BlockPos.ofFloored(position322, position323, position324);
                           if (client.world.getBlockState(velocity89).getBlock() != Blocks.WATER) {
                              velocity83 *= 0.99;
                              vector156 *= 0.99;
                              velocity84 *= 0.99;
                              vector156 -= 0.03F;
                              Box velocity90 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                              yaw107 = client.world.getOtherEntities((Entity)null, velocity90).iterator();
                           } else {
                              velocity83 *= 0.8;
                              vector156 *= 0.8;
                              velocity84 *= 0.8;
                              vector156 -= 0.03F;
                              Box velocity91 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                              yaw107 = client.world.getOtherEntities((Entity)null, velocity91).iterator();
                           }
                        } else {
                           vector156 += client.player.getVelocity().getY();
                           velocity83 += client.player.getVelocity().getX();
                           velocity84 += client.player.getVelocity().getZ();
                           yaw106 = new Vec3d(position322, position323, position324);
                           position322 += velocity83;
                           position323 += vector156;
                           position324 += velocity84;
                           BlockPos velocity92 = BlockPos.ofFloored(position322, position323, position324);
                           if (client.world.getBlockState(velocity92).getBlock() != Blocks.WATER) {
                              velocity83 *= 0.99;
                              vector156 *= 0.99;
                              velocity84 *= 0.99;
                              vector156 -= 0.03F;
                              Box position326 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                              yaw107 = client.world.getOtherEntities((Entity)null, position326).iterator();
                           } else {
                              velocity83 *= 0.8;
                              vector156 *= 0.8;
                              velocity84 *= 0.8;
                              vector156 -= 0.03F;
                              Box velocity93 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                              yaw107 = client.world.getOtherEntities((Entity)null, velocity93).iterator();
                           }
                        }
                        break label496;
                     }

                     vector156 += client.player.getVelocity().getY();
                     velocity83 += client.player.getVelocity().getX();
                     velocity84 += client.player.getVelocity().getZ();
                     yaw106 = new Vec3d(position322, position323, position324);
                     position322 += velocity83;
                     position323 += vector156;
                     position324 += velocity84;
                     BlockPos velocity94 = BlockPos.ofFloored(position322, position323, position324);
                     if (client.world.getBlockState(velocity94).getBlock() != Blocks.WATER) {
                        velocity83 *= 0.99;
                        vector156 *= 0.99;
                        velocity84 *= 0.99;
                        vector156 -= 0.03F;
                        Box position327 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                        yaw107 = client.world.getOtherEntities((Entity)null, position327).iterator();
                     } else {
                        velocity83 *= 0.8;
                        vector156 *= 0.8;
                        velocity84 *= 0.8;
                        vector156 -= 0.03F;
                        Box box37 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                        yaw107 = client.world.getOtherEntities((Entity)null, box37).iterator();
                     }
                     break label496;
                  }

                  velocity83 *= 0.8;
                  vector156 *= 0.8;
                  velocity84 *= 0.8;
                  vector156 -= 0.03F;
                  Box vector168 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                  yaw107 = client.world.getOtherEntities((Entity)null, vector168).iterator();
               }

               while (true) {
                  while (true) {
                     double vector169;
                     double vector170;
                     double position328;
                     if (!yaw107.hasNext()) {
                        Vec3d position329 = new Vec3d(position322, position323, position324);
                        ClientWorld world3 = client.world;
                        RaycastContext raycastContext3 = new RaycastContext(yaw106, position329, ShapeType.COLLIDER, FluidHandling.NONE, client.player);
                        BlockHitResult blockHitResult3 = world3.raycast(raycastContext3);
                        if (blockHitResult3 == null || blockHitResult3.getType() != Type.BLOCK) {
                           yaw106 = new Vec3d(position322, position323, position324);
                           position322 += velocity83;
                           position323 += vector156;
                           position324 += velocity84;
                           BlockPos position330 = BlockPos.ofFloored(position322, position323, position324);
                           if (client.world.getBlockState(position330).getBlock() != Blocks.WATER) {
                              velocity83 *= 0.99;
                              vector156 *= 0.99;
                              velocity84 *= 0.99;
                              vector156 -= 0.03F;
                              Box position331 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                              yaw107 = client.world.getOtherEntities((Entity)null, position331).iterator();
                           } else {
                              velocity83 *= 0.8;
                              vector156 *= 0.8;
                              velocity84 *= 0.8;
                              vector156 -= 0.03F;
                              Box box38 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                              yaw107 = client.world.getOtherEntities((Entity)null, box38).iterator();
                           }
                           continue;
                        }

                        double vector171 = yaw106.x - vec.x;
                        double vector172 = yaw106.z - vec.z;
                        vector169 = Math.sqrt(vector171 * vector171 + vector172 * vector172);
                        vector170 = Math.abs(yaw106.y - vec.y);
                        position328 = !(yaw106.y > vec.y) ? 0.5 : 2.0;
                     } else {
                        Object vector173 = yaw107.next();
                        if (vector173 == client.player || !((Entity)vector173).canHit()) {
                           continue;
                        }

                        Vec3d vector174 = new Vec3d(position322, position323, position324);
                        ClientWorld world4 = client.world;
                        RaycastContext raycastContext4 = new RaycastContext(yaw106, vector174, ShapeType.COLLIDER, FluidHandling.NONE, client.player);
                        BlockHitResult blockHitResult4 = world4.raycast(raycastContext4);
                        if (blockHitResult4 == null || blockHitResult4.getType() != Type.BLOCK) {
                           yaw105 += 2.0F;
                           break;
                        }

                        double vector175 = yaw106.x - vec.x;
                        double vector176 = yaw106.z - vec.z;
                        vector169 = Math.sqrt(vector175 * vector175 + vector176 * vector176);
                        vector170 = Math.abs(yaw106.y - vec.y);
                        position328 = !(yaw106.y > vec.y) ? 0.5 : 2.0;
                     }

                     label355:
                     if (!(vector170 > position328) && !(vector169 > 5.0F * (1.0F - ((Float)this.accuracy.getValue() - 1.0F) / 100.0F))) {
                        int index187;
                        if ((index187 = ((TeleportShortestAccurateMode)this.priority.getValue()).ordinal()) != 0) {
                           if (index187 == 1) {
                              if (vector169 < slot373) {
                                 slot371 = yaw104;
                                 slot372 = yaw105;
                                 slot373 = vector169;
                              }

                              yaw105 += 2.0F;
                              break;
                           }

                           if (index187 != 2 || !Float.isNaN(slot371) && !(yaw105 < slot372)) {
                              break label355;
                           }

                           slot371 = yaw104;
                           slot372 = yaw105;
                           yaw105 += 2.0F;
                           break;
                        }

                        if (Float.isNaN(slot371) || yaw105 > slot372) {
                           slot371 = yaw104;
                           slot372 = yaw105;
                        }

                        yaw105 += 2.0F;
                        break;
                     }

                     yaw105 += 2.0F;
                     break;
                  }

                  label336:
                  while (!(yaw105 <= (Float)this.maxPitch.getValue())) {
                     if (++slot378 < slot377) {
                        float index188 = slot376[slot378];
                        yaw104 = MathHelper.wrapDegrees(slot374 + slot375 * index188);
                        if (Float.isNaN(slot371) || !(Math.abs(slot371 - slot374) < Math.abs(yaw104 - slot371))) {
                           yaw105 = (Float)this.minPitch.getValue();
                           continue;
                        }
                     }

                     while (++slot375 <= (Float)this.yawExtend.getValue()) {
                        slot376 = new float[]{1.0F, -1.0F};
                        slot377 = slot376.length;
                        slot378 = 0;
                        if (0 < slot377) {
                           float slot381 = slot376[0];
                           yaw104 = MathHelper.wrapDegrees(slot374 + slot375 * slot381);
                           if (Float.isNaN(slot371) || !(Math.abs(slot371 - slot374) < Math.abs(yaw104 - slot371))) {
                              yaw105 = (Float)this.minPitch.getValue();
                              continue label336;
                           }
                        }
                     }

                     if (!Float.isNaN(slot371)) {
                        int packet284 = Managers.inventoryTracker.getSelectedSlot();
                        RotationUtils.getModule9(slot371, slot372);
                        stackSlotHelper.swapToSlot(packet284);
                        float packet285 = slot371;
                        float packet286 = slot372;
                        final float packet287 = packet286;
                        final float packet288 = packet285;
                        Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                           public Packet predict(int vec) {
                              return Teleport.createPacket59(packet288, packet287, vec);
                           }
                        });
                        ((SwingMode)this.swing.getValue()).swingHand(Hand.MAIN_HAND);
                        stackSlotHelper.swapToSlotWithMode(packet284);
                        RotationUtils.getMovement6();
                     }

                     return;
                  }

                  float slot382 = client.getRenderTickCounter().getTickDelta(true);
                  position322 = EntityBoxUtils.createVector3(client.player.prevX, client.player.getX(), slot382);
                  position323 = EntityBoxUtils.createVector3(client.player.prevY, client.player.getY(), slot382);
                  position324 = EntityBoxUtils.createVector3(client.player.prevZ, client.player.getZ(), slot382);
                  ClientPlayerEntity yaw109 = client.player;
                  EntityPose entityPose4 = client.player.getPose();
                  position323 = position323 + yaw109.getEyeHeight(entityPose4) - 0.1000000014901161;
                  position322 -= MathHelper.cos(yaw104 / 180.0F * (float) Math.PI) * 0.16F;
                  position324 -= MathHelper.sin(yaw104 / 180.0F * (float) Math.PI) * 0.16F;
                  velocity83 = -MathHelper.sin(yaw104 / 180.0F * (float) Math.PI) * MathHelper.cos(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                  vector156 = -MathHelper.sin(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                  velocity84 = MathHelper.cos(yaw104 / 180.0F * (float) Math.PI) * MathHelper.cos(yaw105 / 180.0F * (float) Math.PI) * 0.4F;
                  float velocity95 = MathHelper.sqrt((float)(velocity83 * velocity83 + vector156 * vector156 + velocity84 * velocity84));
                  velocity83 /= velocity95;
                  vector156 /= velocity95;
                  velocity84 /= velocity95;
                  velocity83 *= 1.5;
                  vector156 *= 1.5;
                  velocity84 *= 1.5;
                  if (client.player.isOnGround()) {
                     velocity83 += client.player.getVelocity().getX();
                     velocity84 += client.player.getVelocity().getZ();
                     yaw106 = new Vec3d(position322, position323, position324);
                     position322 += velocity83;
                     position323 += vector156;
                     position324 += velocity84;
                     BlockPos velocity96 = BlockPos.ofFloored(position322, position323, position324);
                     if (client.world.getBlockState(velocity96).getBlock() != Blocks.WATER) {
                        velocity83 *= 0.99;
                        vector156 *= 0.99;
                        velocity84 *= 0.99;
                        vector156 -= 0.03F;
                        Box velocity97 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                        yaw107 = client.world.getOtherEntities((Entity)null, velocity97).iterator();
                     } else {
                        velocity83 *= 0.8;
                        vector156 *= 0.8;
                        velocity84 *= 0.8;
                        vector156 -= 0.03F;
                        Box velocity98 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                        yaw107 = client.world.getOtherEntities((Entity)null, velocity98).iterator();
                     }
                  } else {
                     vector156 += client.player.getVelocity().getY();
                     velocity83 += client.player.getVelocity().getX();
                     velocity84 += client.player.getVelocity().getZ();
                     yaw106 = new Vec3d(position322, position323, position324);
                     position322 += velocity83;
                     position323 += vector156;
                     position324 += velocity84;
                     BlockPos velocity99 = BlockPos.ofFloored(position322, position323, position324);
                     if (client.world.getBlockState(velocity99).getBlock() != Blocks.WATER) {
                        velocity83 *= 0.99;
                        vector156 *= 0.99;
                        velocity84 *= 0.99;
                        vector156 -= 0.03F;
                        Box position332 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                        yaw107 = client.world.getOtherEntities((Entity)null, position332).iterator();
                     } else {
                        velocity83 *= 0.8;
                        vector156 *= 0.8;
                        velocity84 *= 0.8;
                        vector156 -= 0.03F;
                        Box box39 = new Box(position322 - 0.25, position323 - 0.25, position324 - 0.25, position322 + 0.25, position323 + 0.25, position324 + 0.25);
                        yaw107 = client.world.getOtherEntities((Entity)null, box39).iterator();
                     }
                  }
               }
            }

            Float.isNaN(Float.NaN);
         }
      }
   }

   @EventListener
   public void in(Render3DContext render3DContext) {
      if (client.player != null) {
         ClientPlayerEntity event1288 = client.player;
         double event1289 = ((Float)this.range.getValue()).floatValue();
         boolean isEvent230 = (Boolean)this.fluids.getValue();
         double event1290 = event1289;
         HitResult hitResult = event1288.raycast(event1290, 1.0F, isEvent230);
         if (hitResult instanceof BlockHitResult) {
            BlockPos pos = ((BlockHitResult)hitResult).getBlockPos();
            if (client.world.getBlockState(pos).isAir()) {
               return;
            }

            BoxRenderer boxRenderer2 = render3DContext.boxRenderer;
            Color color = ColorHelper3.getInstance().createSetting89(30);
            BoxRenderer boxRenderer3 = boxRenderer2;
            Color packet289 = color;
            Color packet290 = ColorHelper3.getInstance().createSetting89(145);
            ShapeMode shapeMode = ShapeMode.SIDE;
            Color packet291 = packet290;
            Color packet292 = packet289;
            boxRenderer3.computeColor17(pos, packet292, packet291, shapeMode);
         }
      }
   }

   static Packet createPacket59(float packet293, float packet294, int packet295) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet295, packet293, packet294);
   }

   private Boolean isKeyVisible() {
      boolean isPacket59;
      if (this.mode.getValue() == TeleportClickFreecamMode.Click) {
         isPacket59 = true;
      } else {
         isPacket59 = false;
      }

      return isPacket59;
   }

   private Boolean isMaxPitchVisible() {
      boolean isPosition87;
      if (this.type.getValue() == TeleportPearlSetPositionMode.Pearl) {
         isPosition87 = true;
      } else {
         isPosition87 = false;
      }

      return isPosition87;
   }

   private Boolean isMinPitchVisible() {
      boolean isPosition88;
      if (this.type.getValue() == TeleportPearlSetPositionMode.Pearl) {
         isPosition88 = true;
      } else {
         isPosition88 = false;
      }

      return isPosition88;
   }

   private Boolean isYawExtendVisible() {
      boolean isPosition89;
      if (this.type.getValue() == TeleportPearlSetPositionMode.Pearl) {
         isPosition89 = true;
      } else {
         isPosition89 = false;
      }

      return isPosition89;
   }

   private Boolean isSwingVisible() {
      boolean isSlot30;
      if (this.type.getValue() == TeleportPearlSetPositionMode.Pearl) {
         isSlot30 = true;
      } else {
         isSlot30 = false;
      }

      return isSlot30;
   }

   private Boolean isSwapActionVisible() {
      boolean isSlot31;
      if (this.type.getValue() == TeleportPearlSetPositionMode.Pearl) {
         isSlot31 = true;
      } else {
         isSlot31 = false;
      }

      return isSlot31;
   }

   private Boolean isPriorityVisible() {
      boolean isPosition90;
      if (this.type.getValue() == TeleportPearlSetPositionMode.Pearl) {
         isPosition90 = true;
      } else {
         isPosition90 = false;
      }

      return isPosition90;
   }

   private Boolean isAccuracyVisible() {
      boolean isPosition91;
      if (this.type.getValue() == TeleportPearlSetPositionMode.Pearl) {
         isPosition91 = true;
      } else {
         isPosition91 = false;
      }

      return isPosition91;
   }

   private static KeybindAction createPosition47(String str, Runnable runnable) {
      return new KeybindAction(str, 76, runnable);
   }
}
