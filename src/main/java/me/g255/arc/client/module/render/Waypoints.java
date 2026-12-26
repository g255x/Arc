package me.g255.arc.client.module.render;

import com.google.common.collect.Maps;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.config.Vec3dConfigContainer;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.movement.MoveToWorldEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.event.world.AddEntityEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.WaypointManager;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.RegistryKeyWorldUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Waypoints extends ClientModule {
   private static Waypoints INSTANCE;
   private final Map map = Maps.newConcurrentMap();
   private final Map otherWaypoint = Maps.newConcurrentMap();
   Setting logoutPoints = this.registerSetting(new BooleanSetting("LogoutPoints", "Marks the position of player logouts", false));
   Setting _3c3u = this.registerSetting(new BooleanSetting("3C3U", "If you are playing 3c3u.org, enable this.", false, this::is_3c3uVisible));
   Setting shape = this.registerSetting(new EnumSetting("Shape", "How the shapes are rendered.", ShapeMode.SIDE, ShapeMode.values(), this::isShapeVisible));
   Setting side = this.registerSetting(new ColorSetting("Side", "Color of side", createConfig23(70), this::isSideVisible));
   Setting line = this.registerSetting(new ColorSetting("Line", "Color of line", createConfig23(100), this::isLineVisible));
   Setting deathPoints = this.registerSetting(new BooleanSetting("DeathPoints", "Marks the position of player deaths", false));
   Setting coords = this.registerSetting(new BooleanSetting("Coords", "Shows the coordinates of the waypoint", true));
   Setting distance = this.registerSetting(new BooleanSetting("Distance", "Shows the distance to the waypoint", true));
   public static boolean otherIsWaypoint;

   public Waypoints() {
      super("Waypoints", "Renders a waypoint at marked locations", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static Waypoints createWaypoint() {
      return INSTANCE;
   }

   @Override
   public void enable() {
      Managers.unidentifiedHelper19.createConfig13();
      this.map.clear();
      this.otherWaypoint.clear();
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.enable();
   }

   @EventListener
   public void onMoveToWorld(MoveToWorldEvent moveToWorldEvent) {
      this.enable();
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && (Boolean)this.logoutPoints.getValue()) {
         Packet event1545 = channelRead0Event.getPacket();
         if (event1545 instanceof BundleS2CPacket) {
            Iterator event1546 = ((BundleS2CPacket)event1545).getPackets().iterator();

            while (event1546.hasNext()) {
               Packet event1547 = (Packet)event1546.next();
               this.computeEvent89(event1547);
            }
         } else {
            this.computeEvent89(channelRead0Event.getPacket());
         }
      }
   }

   public void computeEvent89(Packet event1548) {
      if (event1548 instanceof PlayerListS2CPacket && ((PlayerListS2CPacket)event1548).getActions().contains(Action.ADD_PLAYER)) {
         if ((Boolean)this._3c3u.getValue()) {
            return;
         }

         Iterator packet371 = ((PlayerListS2CPacket)event1548).getPlayerAdditionEntries().iterator();

         while (packet371.hasNext()) {
            Entry entry = (Entry)packet371.next();
            Iterator packet372 = this.otherWaypoint.keySet().iterator();

            while (packet372.hasNext()) {
               UUID packet373 = (UUID)packet372.next();
               if (packet373.equals(entry.profile().getId())) {
                  this.otherWaypoint.remove(packet373);
               }
            }
         }

         this.map.clear();
      } else if (event1548 instanceof PlayerRemoveS2CPacket) {
         List packet374 = ((PlayerRemoveS2CPacket)event1548).profileIds();
         Iterator packet375 = packet374.iterator();

         while (packet375.hasNext()) {
            UUID packet376 = (UUID)packet375.next();
            Iterator packet377 = this.map.keySet().iterator();

            while (packet377.hasNext()) {
               UUID packet378 = (UUID)packet377.next();
               if (packet378.equals(packet376)) {
                  PlayerEntity packet379 = (PlayerEntity)this.map.get(packet378);
                  if (!this.otherWaypoint.containsKey(packet378)) {
                     this.otherWaypoint.put(packet378, packet379);
                  }
               }
            }
         }

         this.map.clear();
      }
   }

   @EventListener
   public void onAddEntity(AddEntityEvent addEntityEvent) {
      if ((Boolean)this._3c3u.getValue()) {
         Entity event1549 = addEntityEvent.getEntity();
         if (event1549 instanceof PlayerEntity) {
            PlayerEntity event1550 = (PlayerEntity)event1549;
            Iterator event1551 = this.otherWaypoint.keySet().iterator();

            while (event1551.hasNext()) {
               UUID event1552 = (UUID)event1551.next();
               UUID event1553 = event1552;
               UUID event1554 = event1550.getGameProfile().getId();
               if (event1553.equals(event1554)) {
                  this.otherWaypoint.remove(event1552);
                  this.map.clear();
               }
            }
         }
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         Iterator event1555 = client.world.getPlayers().iterator();

         while (event1555.hasNext()) {
            PlayerEntity event1556 = (PlayerEntity)event1555.next();
            if (event1556 != null) {
               PlayerEntity event1557 = event1556;
               ClientPlayerEntity event1558 = client.player;
               if (!event1557.equals(event1558)) {
                  Map event1559 = this.map;
                  UUID event1560 = event1556.getGameProfile().getId();
                  event1559.put(event1560, event1556);
               }
            }
         }
      }
   }

   @EventListener
   public void computeEvent90(UpdateDeathEvent updateDeathEvent) {
      if (updateDeathEvent.getLiving() instanceof ClientPlayerEntity && (Boolean)this.deathPoints.getValue()) {
         String str;
         if (client.isInSingleplayer()) {
            str = "Singleplayer";
         } else {
            str = Managers.serverManager.createPacket60();
         }

         String event1561 = str;
         Managers.unidentifiedHelper19.isConfig4();
         WaypointManager event1562 = Managers.unidentifiedHelper19;
         String event1563 = event1561;
         int event1564 = RegistryKeyWorldUtils.computeWorld();
         ClientPlayerEntity event1565 = client.player;
         int event1566 = event1564;
         String event1567 = event1563;
         WaypointManager unidentifiedHelper192 = event1562;
         Vec3dConfigContainer vec3dConfigContainer = createConfig4(event1567, event1566, event1565.getX(), client.player.getY(), client.player.getZ());
         unidentifiedHelper192.createConfig11(vec3dConfigContainer);
      }
   }

   @EventListener
   public void computeEvent91(Render3DContext render3DContext) {
      if (client.player != null && client.world != null) {
         Iterator event1568 = Managers.unidentifiedHelper19.getList().iterator();

         while (event1568.hasNext()) {
            Vec3dConfigContainer vec3dConfigContainer = (Vec3dConfigContainer)event1568.next();
            String event1569 = vec3dConfigContainer.getText();
            boolean isEvent243 = client.isInSingleplayer();
            String str = event1569;
            String event1570;
            if (isEvent243) {
               event1569 = str;
               str = "Singleplayer";
               event1570 = event1569;
            } else {
               event1569 = str;
               str = Managers.serverManager.createPacket60();
               event1570 = event1569;
            }

            event1569 = event1570;
            String config87 = str;
            if (event1569.equalsIgnoreCase(config87) && RegistryKeyWorldUtils.computeWorld() == vec3dConfigContainer.createVector41()) {
               this.computeVector8(render3DContext, vec3dConfigContainer.createVector40(), vec3dConfigContainer.getText2());
            }
         }

         if ((Boolean)this.logoutPoints.getValue()) {
            event1568 = this.otherWaypoint.keySet().iterator();

            while (event1568.hasNext()) {
               UUID config88 = (UUID)event1568.next();
               PlayerEntity config89 = (PlayerEntity)this.otherWaypoint.get(config88);
               if (config89 != null) {
                  Vec3d vec = config89.getPos();
                  String vector201 = config89.getName().getString() + "'s Logout";
                  boolean currentIsVector = config89.isCrawling();
                  String vector202 = vector201;
                  Vec3d vector203 = vec;
                  this.computeColor37(render3DContext, vector203, vector202, currentIsVector);
               }
            }
         }
      }
   }

   private void computeVector8(Render3DContext render3DContext, Vec3d vec, String str) {
      this.computeColor37(render3DContext, vec, str, false);
   }

   private void computeColor37(Render3DContext render3DContext, Vec3d vec, String str, boolean isColor32) {
      Box box;
      if (isColor32) {
         box = EntityDimensions.changing(0.6F, 0.6F).withEyeHeight(0.4F).getBoxAt(vec);
      } else {
         box = EntityDimensions.fixed(0.6F, 2.2F).getBoxAt(vec);
      }

      Box color442 = box;
      double color443 = (box.maxX - box.minX) / 2.0;
      render3DContext.boxRenderer.computeColor18(box, (Color)this.side.getValue(), (Color)this.line.getValue(), (ShapeMode)this.shape.getValue());
      int color444 = (int)Math.sqrt(client.player.squaredDistanceTo(vec));
      String color445;
      if ((Boolean)this.coords.getValue()) {
         Object[] color446 = new Object[3];
         DecimalFormat color447 = module12;
         double color448 = vec.getX();
         color446[0] = color447.format(color448);
         color447 = module12;
         double color449 = vec.getY();
         color446[1] = color447.format(color449);
         color447 = module12;
         double distance156 = vec.getZ();
         color446[2] = color447.format(distance156);
         Object[] distance157 = color446;
         color445 = String.format(" XYZ %s %s %s", distance157);
      } else {
         color445 = "";
      }

      String distance158 = color445;
      boolean isDistance26 = (Boolean)this.distance.getValue();
      String distance159 = distance158;
      String distance160;
      String distance161;
      if (isDistance26) {
         distance158 = distance159;
         Object[] distance162 = new Object[]{color444};
         distance161 = String.format(" %sm", distance162);
         distance160 = distance158;
      } else {
         distance158 = distance159;
         distance161 = "";
         distance160 = distance158;
      }

      distance158 = distance160;
      String side18 = distance161;
      String side19 = distance158;
      String side20 = "§7" + str + side19 + side18;
      RenderUtils.renderMatrix27(render3DContext.matrices, side20, color442.minX + color443, color442.maxY + 0.4, color442.minZ + color443, -1);
   }

   private Boolean isLineVisible() {
      return (Boolean)this.logoutPoints.getValue();
   }

   private Boolean isSideVisible() {
      return (Boolean)this.logoutPoints.getValue();
   }

   private Boolean isShapeVisible() {
      return (Boolean)this.logoutPoints.getValue();
   }

   private Boolean is_3c3uVisible() {
      return (Boolean)this.logoutPoints.getValue();
   }

   private static Vec3dConfigContainer createConfig4(String str, int config90, double config91, double config92, double config93) {
      return new Vec3dConfigContainer("Last Death", str, config90, config91, config92, (short)0, 1882252337, 24401, config93);
   }

   private static Color createConfig23(int config94) {
      return new Color(0, 0, 0, config94);
   }
}
