package me.g255.arc.client.module.render;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.world.RemoveEntityEvent;
import me.g255.arc.client.model.world.PosTime;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.EntityBoxUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Breadcrumbs extends ClientModule {
   private final Map map = new ConcurrentHashMap();
   Setting infinite = this.registerSetting(new BooleanSetting("Infinite", "Renders breadcrumbs for all positions since toggle", true));
   Setting maxPosition = this.registerSetting(new NumberSetting("MaxPosition", "The maximum time for a given position", 1.0F, 2.0F, 100.0F));
   Setting fadeTime = this.registerSetting(new NumberSetting("Fade-Time", "Timer for the fade", 0, 1000, 5000));
   Setting width = this.registerSetting(new NumberSetting("Width", "The line width of the path", 1.0F, 1.0F, 5.0F));
   Setting module111 = this.registerSetting(new BooleanSetting("Self", "Renders breadcrumbs on player", true));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Renders breadcrumbs on other players", false));
   Setting pearls = this.registerSetting(new BooleanSetting("Pearls", "Renders breadcrumbs on thrown pearls", false));
   Setting arrows = this.registerSetting(new BooleanSetting("Arrows", "Renders breadcrumbs on arrows", false));
   Setting xPBottles = this.registerSetting(new BooleanSetting("XPBottles", "Renders breadcrumbs on thrown experience bottles", false));

   public Breadcrumbs() {
      super("Breadcrumbs", "Renders a line connecting all previous positions", ModuleCategory.RENDER);
   }

   @Override
   public void enable() {
      this.map.clear();
   }

   @EventListener
   public void computeEvent65(TickEntitiesPreEvent tickEntitiesPreEvent) {
      Iterator event1418 = client.world.getEntities().iterator();

      while (event1418.hasNext()) {
         Entity event1419 = (Entity)event1418.next();
         if (this.isColor17(event1419)) {
            Vec3d vec = EntityBoxUtils.createVector(event1419, client.getRenderTickCounter().getTickDelta(true));
            Map event1420 = this.map;
            Integer integer = event1419.getId();
            if (event1420.containsKey(integer)) {
               event1420 = this.map;
               Integer integer2 = event1419.getId();
               List list = (List)event1420.get(integer2);
               PosTime posTime = new PosTime(vec, System.currentTimeMillis());
               list.add(posTime);
            } else {
               CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();
               PosTime posTime2 = new PosTime(vec, System.currentTimeMillis());
               copyOnWriteArrayList.add(posTime2);
               event1420 = this.map;
               Integer integer3 = event1419.getId();
               event1420.put(integer3, copyOnWriteArrayList);
            }
         }
      }

      if (!(Boolean)this.infinite.getValue()) {
         event1418 = this.map.entrySet().iterator();

         while (event1418.hasNext()) {
            Entry entry = (Entry)event1418.next();
            Iterator movement101 = ((List)entry.getValue()).iterator();

            while (movement101.hasNext()) {
               PosTime posTime3 = (PosTime)movement101.next();
               if ((float)(System.currentTimeMillis() - posTime3.getTime()) > (Float)this.maxPosition.getValue() * 1000.0F) {
                  Map event1421 = this.map;
                  Object event1422 = entry.getKey();
                  ((List)event1421.get(event1422)).remove(posTime3);
               }
            }
         }
      }
   }

   @EventListener
   public void onRemoveEntity(RemoveEntityEvent removeEntityEvent) {
      if ((Boolean)this.infinite.getValue()) {
         Map event1423 = this.map;
         Integer integer = removeEntityEvent.getEntity().getId();
         event1423.remove(integer);
      }
   }

   @EventListener
   public void computeEvent66(Render3DContext render3DContext) {
      Iterator event1424 = this.map.entrySet().iterator();

      while (event1424.hasNext()) {
         List list = (List)((Entry)event1424.next()).getValue();
         int event1425 = 0;
         if (0 < list.size()) {
            PosTime event1426 = (PosTime)list.get(0);

            while (++event1425 < list.size()) {
               PosTime posTime = (PosTime)list.get(event1425);
               if (event1425 > 1) {
                  int vector181 = event1425 - 1;
                  Vec3d vec = ((PosTime)list.get(vector181)).getPos();
                  Vec3d color165 = posTime.getPos();
                  if (!(Boolean)this.infinite.getValue()) {
                     float color166 = 1.0F
                        - MathHelper.clamp((float)(System.currentTimeMillis() - posTime.getTime()) / ((Integer)this.fadeTime.getValue()).intValue(), 0.0F, 1.0F);
                     render3DContext.boxRenderer
                        .computeColor10(
                           vec.x,
                           vec.y,
                           vec.z,
                           color165.x,
                           color165.y,
                           color165.z,
                           ColorHelper3.getInstance().createSetting89((int)(color166 * 255.0F)),
                           ((Float)this.width.getValue()).floatValue()
                        );
                  } else {
                     render3DContext.boxRenderer
                        .computeColor10(vec.x, vec.y, vec.z, color165.x, color165.y, color165.z, ColorHelper3.getInstance().createSetting87(), ((Float)this.width.getValue()).floatValue());
                  }
               }
            }
         }
      }
   }

   public boolean isColor17(Entity color167) {
      return color167 instanceof PlayerEntity
         ? (Boolean)this.players.getValue() || color167 == client.player && (Boolean)this.module111.getValue()
         : color167 instanceof EnderPearlEntity && (Boolean)this.pearls.getValue()
            || color167 instanceof ArrowEntity && (Boolean)this.arrows.getValue()
            || color167 instanceof ExperienceBottleEntity && (Boolean)this.xPBottles.getValue();
   }
}
