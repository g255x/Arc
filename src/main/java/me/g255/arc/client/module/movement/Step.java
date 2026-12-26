package me.g255.arc.client.module.movement;

import java.util.Iterator;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.passive.MuleEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEvent5;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.event.movement.GetStepHeightEvent;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.event.network.PacketEvent;
import me.g255.arc.client.event.network.SendMovementPacketsTailEvent;
import me.g255.arc.client.manager.EntityManager;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.movement.StepVanillaNormalMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.utils.world.DirectionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Step extends ClientModule {
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting mode = this.registerSetting(new EnumSetting("Mode", "Step mode", StepVanillaNormalMode.NORMAL, StepVanillaNormalMode.values()));
   Setting height = this.registerSetting(new NumberSetting("Height", "The maximum height for stepping up blocks", 1.0F, 2.5F, 10.0F, this::isHeightVisible));
   Setting strict = this.registerSetting(new BooleanSetting("Strict", "Confirms the step height for NCP servers", false, this::isStrictVisible));
   Setting useTimer = this.registerSetting(new BooleanSetting("UseTimer", "Slows down packets by applying timer when stepping", true, this::isUseTimerVisible));
   Setting entityStep = this.registerSetting(new BooleanSetting("EntityStep", "Allows entities to step up blocks", false, this::isEntityStepVisible));
   private boolean isModule60;
   private boolean isModule61;
   private float module89;

   public Step() {
      super("Step", "Allows the player to step up blocks", ModuleCategory.MOVEMENT);
   }

   @Override
   public String getModuleInfo() {
      return DirectionUtils.getWorld2((Enum)this.mode.getValue());
   }

   @Override
   public void onDisable() {
      if (client.player != null) {
         float entity72;
         if (this.isEntity20(client.player.getVehicle())) {
            entity72 = 1.0F;
         } else {
            entity72 = 0.6F;
         }

         this.module89 = entity72;
         Managers.entityManager.computeEvent95(1.0F);
      }
   }

   @Override
   public void enable() {
      Managers.entityManager.computeEvent95(1.0F);
   }

   @EventListener
   public void onSendMovementPacketsTail(SendMovementPacketsTailEvent sendMovementPacketsTailEvent) {
      if (sendMovementPacketsTailEvent.getEventPhase() == EventPhase.EVENT) {
         if (this.mode.getValue() == StepVanillaNormalMode.NORMAL) {
            double event1270 = client.player.getY() - client.player.prevY;
            if (event1270 <= 0.5 || event1270 > ((Float)this.height.getValue()).floatValue()) {
               return;
            }

            double[] event1271 = this.createEvent70(event1270);
            if ((Boolean)this.useTimer.getValue()) {
               double event1272;
               int event1273 = (event1272 = event1270 - 1.0) == 0.0 ? 0 : (event1272 < 0.0 ? -1 : 1);
               EntityManager entityManager2 = Managers.entityManager;
               float entity73;
               if (event1273 > 0) {
                  EntityManager entity74 = entityManager2;
                  entity73 = 0.15F;
                  entityManager2 = entity74;
               } else {
                  EntityManager entityManager3 = entityManager2;
                  entity73 = 0.35F;
                  entityManager2 = entityManager3;
               }

               entityManager2.computeEvent95(entity73);
               this.isModule60 = true;
            }

            int timestamp26 = event1271.length;

            for (int index183 = 0; index183 < timestamp26; index183++) {
               double event1274 = event1271[index183];
               Managers.serverManager.sendPacket('\uf560', createPosition41(client.player.prevX, client.player.prevY + event1274, client.player.prevZ));
            }

            this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         }
      }
   }

   @EventListener(priority = -100)
   public void onTick_Pre(Tick_PreEvent tickPreEvent) {
      if (this.mode.getValue() == StepVanillaNormalMode.INSTANT && tickPreEvent.getEventPhase() == EventPhase.otherEVENT && this.isModule61) {
         client.player.input.jumping = true;
      }
   }

   @EventListener
   public void onTickEvent5(TickEvent5 tickEvent5) {
      if (this.mode.getValue() == StepVanillaNormalMode.INSTANT && this.isModule61 && client.player.input.jumping) {
         tickEvent5.cancel();
         tickEvent5.getEvent45(4);
         this.isModule61 = false;
      }
   }

   @EventListener(priority = -9999)
   public void onMove(MoveEvent moveEvent) {
      if (this.mode.getValue() == StepVanillaNormalMode.INSTANT) {
         this.createSpeed4(moveEvent.createMovement32(), moveEvent.getAmount49());
      }
   }

   private boolean isEvent30() {
      boolean isEvent229;
      if (client.player.isOnGround() && !client.player.isSneaking() && !client.player.hasVehicle() && MovementUtils.isMovement3()) {
         isEvent229 = true;
      } else {
         isEvent229 = false;
      }

      return isEvent229;
   }

   protected void createSpeed4(double speed19, double speed20) {
      if (this.isEvent30()) {
         Vec3d vec = client.player.getPos();
         Vec3d speed21 = vec.add(speed19, 0.0, speed20);
         Vec3d speed22 = new Vec3d(speed19, 0.0, speed20);
         float speed23 = client.player.getMovementSpeed();
         float speed24 = (float)speed22.lengthSquared();
         if (speed24 <= 0.001F) {
            Vec2f vec2f = client.player.input.getMovementInput();
            float speed25 = speed23 * vec2f.x;
            float speed26 = speed23 * vec2f.y;
            float speed27 = MathHelper.sin(client.player.getYaw() * (float) (Math.PI / 180.0));
            float speed28 = MathHelper.cos(client.player.getYaw() * (float) (Math.PI / 180.0));
            speed22 = new Vec3d(speed25 * speed28 - speed26 * speed27, speed22.y, speed26 * speed28 + speed25 * speed27);
            speed24 = (float)speed22.lengthSquared();
            if (speed24 <= 0.001F) {
               return;
            }
         }

         float yaw99 = MathHelper.inverseSqrt(speed24);
         Vec3d yaw100 = speed22;
         double yaw101 = yaw99;
         Vec3d yaw102 = yaw100.multiply(yaw101);
         Vec3d yaw103 = client.player.getRotationVecClient();
         if (!((float)(yaw103.x * yaw102.x + yaw103.z * yaw102.z) < -0.15F)) {
            ShapeContext shapeContext = ShapeContext.of((Entity)client.player);
            BlockPos pos = BlockPos.ofFloored(client.player.getX(), client.player.getBoundingBox().maxY, client.player.getZ());
            BlockState state = client.player.getWorld().getBlockState(pos);
            World world2 = client.player.getWorld();
            if (state.getCollisionShape((BlockView)world2, pos, shapeContext).isEmpty()) {
               pos = pos.up();
               BlockState state2 = client.player.getWorld().getBlockState(pos);
               World world3 = client.player.getWorld();
               if (state2.getCollisionShape((BlockView)world3, pos, shapeContext).isEmpty()) {
                  float oldJump = 1.2F;
                  RegistryEntry registryEntry = StatusEffects.JUMP_BOOST;
                  if (client.player.hasStatusEffect(registryEntry)) {
                     RegistryEntry registryEntry2 = StatusEffects.JUMP_BOOST;
                     oldJump = 1.2F + (client.player.getStatusEffect(registryEntry2).getAmplifier() + 1) * 0.75F;
                  }

                  float jump2 = Math.max(speed23 * 7.0F, 1.0F / yaw99);
                  yaw100 = speed21;
                  Vec3d jump3 = yaw102;
                  double jump4 = jump2;
                  Vec3d jump5 = jump3.multiply(jump4);
                  Vec3d jump6 = yaw100.add(jump5);
                  float jump7 = client.player.getWidth();
                  float vector140 = client.player.getHeight();
                  Vec3d vector141 = vec;
                  Vec3d vector142 = jump6;
                  double vector143 = vector140;
                  Box box = new Box(vector141, vector142.add(0.0, vector143, 0.0));
                  double vector144;
                  double vector145 = vector144 = jump7;
                  Box vector146 = box.expand(vector145, 0.0, vector144);
                  Vec3d vector147 = vec.add(0.0, 0.51F, 0.0);
                  jump6 = jump6.add(0.0, 0.51F, 0.0);
                  yaw100 = yaw102;
                  Vec3d vector148 = new Vec3d(0.0, 1.0, 0.0);
                  yaw100 = yaw100.crossProduct(vector148);
                  double vector149 = jump7 * 0.5F;
                  Vec3d vector150 = yaw100.multiply(vector149);
                  Vec3d vector151 = vector147.subtract(vector150);
                  Vec3d vector152 = jump6.subtract(vector150);
                  Vec3d vector153 = vector147.add(vector150);
                  Vec3d vector154 = jump6.add(vector150);
                  World world4 = client.player.getWorld();
                  ClientPlayerEntity vector155 = client.player;
                  Stream stream2 = StreamSupport.stream(world4.getCollisions((Entity)vector155, vector146).spliterator(), false);
                  Function function2 = new Function() {
                     @Override
                     public Object apply(Object position308) {
                        return Step.computeBox3((VoxelShape)position308);
                     }
                  };
                  Iterator position309 = stream2.flatMap(function2).iterator();
                  float position310 = Float.MIN_VALUE;

                  while (position309.hasNext()) {
                     Box position311 = (Box)position309.next();
                     if (position311.intersects(vector151, vector152) || position311.intersects(vector153, vector154)) {
                        position310 = (float)position311.maxY;
                        BlockPos position312 = BlockPos.ofFloored(position311.getCenter());

                        for (int position313 = 1; position313 < oldJump; position313++) {
                           BlockPos position314 = position312;
                           int position315 = position313;
                           BlockPos position316 = position314.up(position315);
                           BlockState state3 = client.player.getWorld().getBlockState(position316);
                           World world5 = client.player.getWorld();
                           VoxelShape voxelShape;
                           if (!(voxelShape = state3.getCollisionShape((BlockView)world5, position316, shapeContext)).isEmpty()) {
                              VoxelShape voxelShape2 = voxelShape;
                              Axis position317 = Axis.Y;
                              position310 = (float)voxelShape2.getMax(position317) + position316.getY();
                              if (position310 - client.player.getY() > oldJump) {
                                 return;
                              }
                           }

                           if (position313 > 1) {
                              pos = pos.up();
                              BlockState state4 = client.player.getWorld().getBlockState(pos);
                              World world6 = client.player.getWorld();
                              if (!state4.getCollisionShape((BlockView)world6, pos, shapeContext).isEmpty()) {
                                 return;
                              }
                           }
                        }
                        break;
                     }
                  }

                  if (position310 != Float.MIN_VALUE) {
                     float event1275 = (float)(position310 - client.player.getY());
                     if (!(event1275 <= 0.5F) && !(event1275 > oldJump)) {
                        this.isModule61 = true;
                     }
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (!client.player.isTouchingWater() && !client.player.isInLava() && !client.player.isFallFlying()) {
            if (this.isModule60 && client.player.isOnGround()) {
               Managers.entityManager.computeEvent95(1.0F);
               this.isModule60 = false;
            }

            if (client.player.isOnGround() && this.stopwatch.hasElapsed(200)) {
               this.module89 = (Float)this.height.getValue();
            } else {
               float event1276;
               if (this.isEntity20(client.player.getVehicle())) {
                  event1276 = 1.0F;
               } else {
                  event1276 = 0.6F;
               }

               this.module89 = event1276;
            }
         } else {
            Managers.entityManager.computeEvent95(1.0F);
            float entity75;
            if (this.isEntity20(client.player.getVehicle())) {
               entity75 = 1.0F;
            } else {
               entity75 = 0.6F;
            }

            this.module89 = entity75;
         }
      }
   }

   @EventListener
   public void onGetStepHeight(GetStepHeightEvent getStepHeightEvent) {
      if (this.mode.getValue() != StepVanillaNormalMode.INSTANT) {
         if (client.player != null
            && (
               getStepHeightEvent.getLiving() == client.player
                  || (Boolean)this.entityStep.getValue() && client.player.getVehicle() != null && getStepHeightEvent.getLiving() == client.player.getVehicle()
            )) {
            getStepHeightEvent.cancel();
            getStepHeightEvent.computeEntity(this.module89);
         }
      }
   }

   @EventListener
   public void createEvent69(PacketEvent packetEvent) {
      if (client.player != null) {
         if (packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
            this.disable();
         }
      }
   }

   private double[] createEvent70(double event1277) {
      double[] event1278 = new double[0];
      if ((Boolean)this.strict.getValue()) {
         if (event1277 > 1.1661) {
            event1278 = new double[]{0.42, 0.7532, 1.001, 1.1661, event1277};
         } else if (event1277 > 1.015) {
            event1278 = new double[]{0.42, 0.7532, 1.001, event1277};
         } else if (event1277 > 0.6) {
            event1278 = new double[]{0.42 * event1277, 0.7532 * event1277, event1277};
         }

         return event1278;
      } else {
         if (event1277 > 2.019) {
            event1278 = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869, 2.019, 1.919};
         } else if (event1277 > 1.5) {
            event1278 = new double[]{0.42, 0.78, 0.63, 0.51, 0.9, 1.21, 1.45, 1.43};
         } else if (event1277 > 1.015) {
            event1278 = new double[]{0.42, 0.7532, 1.01, 1.093, 1.015};
         } else if (event1277 > 0.6) {
            event1278 = new double[]{0.42 * event1277, 0.7532 * event1277};
         }

         return event1278;
      }
   }

   private boolean isEntity20(Entity entity76) {
      boolean firstIsBox;
      if (!(entity76 instanceof HorseEntity) && !(entity76 instanceof LlamaEntity) && !(entity76 instanceof MuleEntity)) {
         firstIsBox = false;
      } else {
         firstIsBox = true;
      }

      return firstIsBox;
   }

   static Stream computeBox3(VoxelShape voxelShape) {
      return voxelShape.getBoundingBoxes().stream();
   }

   private Boolean isEntityStepVisible() {
      boolean tempIsBox;
      if (this.mode.getValue() != StepVanillaNormalMode.INSTANT) {
         tempIsBox = true;
      } else {
         tempIsBox = false;
      }

      return tempIsBox;
   }

   private Boolean isUseTimerVisible() {
      boolean isFlag141;
      if (this.mode.getValue() == StepVanillaNormalMode.NORMAL) {
         isFlag141 = true;
      } else {
         isFlag141 = false;
      }

      return isFlag141;
   }

   private Boolean isStrictVisible() {
      boolean isFlag142;
      if (this.mode.getValue() == StepVanillaNormalMode.NORMAL && (Float)this.height.getValue() <= 2.5F) {
         isFlag142 = true;
      } else {
         isFlag142 = false;
      }

      return isFlag142;
   }

   private Boolean isHeightVisible() {
      boolean isPosition86;
      if (this.mode.getValue() != StepVanillaNormalMode.INSTANT) {
         isPosition86 = true;
      } else {
         isPosition86 = false;
      }

      return isPosition86;
   }

   private static PositionAndOnGround createPosition41(double position318, double position319, double position320) {
      return new PositionAndOnGround(position318, position319, position320, false);
   }
}
