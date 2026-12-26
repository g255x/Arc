package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.Iterator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.render.TracersFeetTorsoMode;
import me.g255.arc.client.model.render.TracersOnScreenOffScreenMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.player.Freecam;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.BoxEntityUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Tracers extends ClientModule {
   Setting mode = this.registerSetting(new EnumSetting("Mode", "Render tracers to entities not visible on the screen", TracersOnScreenOffScreenMode.NORMAL, TracersOnScreenOffScreenMode.values()));
   Setting target = this.registerSetting(new EnumSetting("Target", "The body part of the entity to target", TracersFeetTorsoMode.TRACERSFEETTORSOMODE, TracersFeetTorsoMode.values()));
   Setting width = this.registerSetting(new NumberSetting("Width", "The line width of the tracer", 1.0F, 1.0F, 5.0F));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Render tracers to player", true));
   Setting playersColor = this.registerSetting(new ColorSetting("PlayersColor", "The render color for players", new Color(200, 60, 60), false, this::isPlayersColorVisible));
   Setting friends = this.registerSetting(new BooleanSetting("Friends", "Render tracers to players that are friended", false, this::isFriendsVisible));
   Setting invisibles = this.registerSetting(new BooleanSetting("Invisibles", "Render tracers to invisible entities", false));
   Setting invisiblesColor = this.registerSetting(new ColorSetting("InvisiblesColor", "The render color for invisibles", new Color(200, 100, 0), false, this::isInvisiblesColorVisible));
   Setting monsters = this.registerSetting(new BooleanSetting("Monsters", "Render tracers to monsters", false));
   Setting monstersColor = this.registerSetting(new ColorSetting("MonstersColor", "The render color for monsters", new Color(200, 60, 60), false, this::isMonstersColorVisible));
   Setting animals = this.registerSetting(new BooleanSetting("Animals", "Render tracers to animals", false));
   Setting animalsColor = this.registerSetting(new ColorSetting("AnimalsColor", "The render color for animals", new Color(0, 200, 0), false, this::isAnimalsColorVisible));
   Setting vehicles = this.registerSetting(new BooleanSetting("Vehicles", "Render tracers to vehicles", false));
   Setting vehiclesColor = this.registerSetting(new ColorSetting("VehiclesColor", "The render color for vehicles", new Color(200, 100, 0), false, this::isVehiclesColorVisible));
   Setting items = this.registerSetting(new BooleanSetting("Items", "Render tracers to items", false));
   Setting itemsColor = this.registerSetting(new ColorSetting("ItemsColor", "The render color for items", new Color(255, 255, 255), false, this::isItemsColorVisible));
   private int setting98;

   public Tracers() {
      super("Tracers", "Draws a tracer to all entities in render distance", ModuleCategory.RENDER);
   }

   @Override
   public String getModuleInfo() {
      return Integer.toString(this.setting98);
   }

   @EventListener
   public void createEvent44(Render3DContext render3DContext) {
      this.setting98 = 0;
      Vector3f vector3f = new Vector3f(0.0F, 0.0F, 1.0F);
      if ((Boolean)client.options.getBobView().getValue() && !Freecam.createSetting110().isEnabled()) {
         MatrixStack matrices = new MatrixStack();
         Entity event1539 = MinecraftClient.getInstance().getCameraEntity();
         if (event1539 instanceof PlayerEntity) {
            float event1540 = client.getRenderTickCounter().getTickDelta(true);
            float event1541 = ((PlayerEntity)event1539).horizontalSpeed - ((PlayerEntity)event1539).prevHorizontalSpeed;
            float event1542 = -(((PlayerEntity)event1539).horizontalSpeed + event1541 * event1540);
            float matrix326 = MathHelper.lerp(event1540, ((PlayerEntity)event1539).prevStrideDistance, ((PlayerEntity)event1539).strideDistance);
            double matrix327 = -(MathHelper.sin(event1542 * (float) Math.PI) * matrix326 * 0.5);
            double matrix328 = Math.abs(MathHelper.cos(event1542 * (float) Math.PI) * matrix326);
            double matrix329 = matrix327;
            matrices.translate(matrix329, matrix328, 0.0);
            RotationAxis rotationAxis = RotationAxis.POSITIVE_Z;
            float yaw141 = MathHelper.sin(event1542 * (float) Math.PI) * matrix326 * 3.0F;
            Quaternionf quaternionf = rotationAxis.rotationDegrees(yaw141);
            matrices.multiply(quaternionf);
            RotationAxis rotationAxis2 = RotationAxis.POSITIVE_X;
            float yaw142 = Math.abs(MathHelper.cos(event1542 * (float) Math.PI - 0.2F) * matrix326) * 5.0F;
            Quaternionf quaternionf2 = rotationAxis2.rotationDegrees(yaw142);
            matrices.multiply(quaternionf2);
         }

         vector3f.mulPosition(matrices.peek().getPositionMatrix().invert());
      }

      Vec3d widget399 = new Vec3d(vector3f.x, -vector3f.y, vector3f.z);
      float widget400 = -((float)Math.toRadians(client.gameRenderer.getCamera().getPitch()));
      widget399 = widget399.rotateX(widget400);
      float widget401 = -((float)Math.toRadians(client.gameRenderer.getCamera().getYaw()));
      widget399 = widget399.rotateY(widget401);
      Vec3d vec = client.gameRenderer.getCamera().getPos();
      Vec3d color434 = widget399.add(vec);
      Iterator widget402 = client.world.getEntities().iterator();

      while (widget402.hasNext()) {
         Entity friend94 = (Entity)widget402.next();
         switch ((TracersOnScreenOffScreenMode)this.mode.getValue()) {
            case ON_SCREEN:
               boolean isWidget15 = RenderUtils.isBoxVisible(friend94.getBoundingBox());
               if (friend94 == null || !friend94.isAlive() || friend94 == client.player || !isWidget15) {
                  continue;
               }
               break;
            case OFF_SCREEN:
               if (RenderUtils.isBoxVisible(friend94.getBoundingBox())) {
                  if (friend94 != null && friend94.isAlive() && friend94 != client.player) {
                  }
                  continue;
               }
            case NORMAL:
               if (friend94 == null || !friend94.isAlive() || friend94 == client.player) {
                  continue;
               }
               break;
            default:
               throw new MatchException(null, null);
         }

         if (!(friend94 instanceof PlayerEntity) || !Managers.friendManager.isColor23(friend94.getDisplayName()) || (Boolean)this.friends.getValue()) {
            Color color = this.computeFriend6(friend94);
            if (color != null) {
               double friend95 = friend94.prevX + (friend94.getX() - friend94.prevX) * render3DContext.newMatrix;
               double friend96 = friend94.prevY + (friend94.getY() - friend94.prevY) * render3DContext.newMatrix;
               double friend97 = friend94.prevZ + (friend94.getZ() - friend94.prevZ) * render3DContext.newMatrix;
               double friend98 = friend94.getBoundingBox().maxY - friend94.getBoundingBox().minY;
               if (this.target.getValue() == TracersFeetTorsoMode.otherTRACERSFEETTORSOMODE) {
                  friend96 += friend98;
               } else if (this.target.getValue() == TracersFeetTorsoMode.TORSO) {
                  friend96 += friend98 / 2.0;
               }

               render3DContext.boxRenderer.computeColor10(color434.x, color434.y, color434.z, friend95, friend96, friend97, color, (Float)this.width.getValue() / 4.0F);
               this.setting98++;
            }
         }
      }
   }

   private Color computeFriend6(Entity friend99) {
      if (friend99.isInvisible() && (Boolean)this.invisibles.getValue()) {
         return (Color)this.invisiblesColor.getValue();
      } else if (friend99 instanceof PlayerEntity && (Boolean)this.players.getValue()) {
         return Managers.friendManager.isColor23(((PlayerEntity)friend99).getName()) ? ColorHelper.createFriend4().computeSetting34() : (Color)this.playersColor.getValue();
      } else if (BoxEntityUtils.isDamage8(friend99) && (Boolean)this.monsters.getValue()) {
         return (Color)this.monstersColor.getValue();
      } else if ((BoxEntityUtils.isEntity18(friend99) || BoxEntityUtils.isTarget7(friend99)) && (Boolean)this.animals.getValue()) {
         return (Color)this.animalsColor.getValue();
      } else if (BoxEntityUtils.isEntity19(friend99) && (Boolean)this.vehicles.getValue()) {
         return (Color)this.vehiclesColor.getValue();
      } else {
         return friend99 instanceof ItemEntity && (Boolean)this.items.getValue() ? (Color)this.itemsColor.getValue() : null;
      }
   }

   private Boolean isItemsColorVisible() {
      return (Boolean)this.items.getValue();
   }

   private Boolean isVehiclesColorVisible() {
      return (Boolean)this.vehicles.getValue();
   }

   private Boolean isAnimalsColorVisible() {
      return (Boolean)this.animals.getValue();
   }

   private Boolean isMonstersColorVisible() {
      return (Boolean)this.monsters.getValue();
   }

   private Boolean isInvisiblesColorVisible() {
      return (Boolean)this.invisibles.getValue();
   }

   private Boolean isFriendsVisible() {
      return (Boolean)this.players.getValue();
   }

   private Boolean isPlayersColorVisible() {
      return (Boolean)this.players.getValue();
   }
}
