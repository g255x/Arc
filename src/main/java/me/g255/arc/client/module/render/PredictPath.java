package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.EntityVec3dUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PredictPath extends ClientModule {
   private static final HashMap module123 = new HashMap();
   private static final HashMap module125 = new HashMap();
   private static final HashMap module126 = new HashMap();
   Setting setting = this.registerSetting(new NumberSetting("v", "", 0, 4, 10));
   private static final long module122 = 0L;
   private static final String module124 = null;

   public PredictPath() {
      super("PredictPath", "", ModuleCategory.RENDER);
   }

   @Override
   public void enable() {
      module123.clear();
      module125.clear();
      module126.clear();
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.otherEVENT) {
         Iterator setting751 = client.world.getPlayers().iterator();

         while (setting751.hasNext()) {
            PlayerEntity setting752 = (PlayerEntity)setting751.next();
            HashMap setting753 = module126;
            ArrayList arrayList = new ArrayList();
            List list = (List)setting753.getOrDefault(setting752, arrayList);
            list.clear();
            module126.put(setting752, list);
            Vec3d vec = EntityVec3dUtils.createRange5(setting752, (Integer)this.setting.getValue(), list);
            Vec3d setting754 = setting752.getPos().add(vec);
            Vec3d setting755 = (Vec3d)module125.getOrDefault(setting752, setting754);
            setting753 = module125;
            Vec3d setting756 = setting752.getPos().add(vec);
            setting753.put(setting752, setting756);
            module123.put(setting752, setting755);
         }
      }
   }

   @EventListener
   public void createEvent39(Render3DContext render3DContext) {
      Iterator event1487 = client.world.getPlayers().iterator();

      while (event1487.hasNext()) {
         PlayerEntity event1488 = (PlayerEntity)event1487.next();
         Vec3d vec = (Vec3d)module125.get(event1488);
         Vec3d event1489 = (Vec3d)module123.get(event1488);
         if (vec != null && event1489 != null) {
            float event1490 = render3DContext.newMatrix;
            Vec3d event1491 = new Vec3d(
               event1488.prevX + (event1488.getX() - event1488.prevX) * event1490,
               event1488.prevY + (event1488.getY() - event1488.prevY) * event1490,
               event1488.prevZ + (event1488.getZ() - event1488.prevZ) * event1490
            );
            Vec3d vector194 = new Vec3d(
               event1489.getX() + (vec.getX() - event1489.getX()) * event1490,
               event1489.getY() + (vec.getY() - event1489.getY()) * event1490,
               event1489.getZ() + (vec.getZ() - event1489.getZ()) * event1490
            );
            BoxRenderer color223 = render3DContext.boxRenderer;
            double color224 = vector194.getX() - 0.1;
            color223 = color223;
            double vector195 = vector194.getY() + 0.2;
            double color225 = color224;
            color223 = color223;
            color224 = vector194.getZ() - 0.1;
            double amount103 = vector195;
            double color226 = color225;
            color223 = color223;
            double amount104 = vector194.getX() + 0.1;
            color225 = color224;
            double amount105 = amount103;
            double color227 = color226;
            color223 = color223;
            color224 = vector194.getY();
            double amount106 = amount104;
            color226 = color225;
            double color228 = amount105;
            double color229 = color227;
            BoxRenderer boxRenderer2 = color223;
            double color230 = vector194.getZ() + 0.1;
            color225 = color224;
            double color231 = amount106;
            color227 = color226;
            double color232 = color228;
            double color233 = color229;
            color223 = boxRenderer2;
            Color color = ColorHelper3.getInstance().createSetting89(100);
            color224 = color230;
            color225 = color225;
            color226 = color231;
            color227 = color227;
            color229 = color232;
            color233 = color233;
            color223 = color223;
            Color color234 = color;
            Color color235 = ColorHelper3.getInstance().createSetting89(100);
            ShapeMode shapeMode = ShapeMode.SIDE;
            Color color236 = color235;
            Color color237 = color234;
            color224 = color224;
            color225 = color225;
            color226 = color226;
            color227 = color227;
            color229 = color229;
            color233 = color233;
            color223.getColor13(color233, color229, color227, color226, color225, color224, color237, color236, shapeMode, 0);
            Vec3d color238 = new Vec3d(
               (event1488.getX() - event1488.prevX) * (event1490 - 1.0F), (event1488.getY() - event1488.prevY) * (event1490 - 1.0F), (event1488.getZ() - event1488.prevZ) * (event1490 - 1.0F)
            );
            Vec3d color239 = event1491;
            Iterator color240 = ((List)module126.get(event1488)).iterator();

            while (color240.hasNext()) {
               Vec3d color241 = (Vec3d)color240.next();
               color224 = color241.x;
               color225 = color239.z;
               color226 = color239.y;
               color227 = color239.x;
               color223 = render3DContext.boxRenderer;
               double color242 = color224 + color238.getX();
               double color243 = color241.y + color238.getY();
               double color244 = color241.z + color238.getZ();
               color = Color.red;
               double color245 = color244;
               double color246 = color243;
               double color247 = color242;
               color229 = color225;
               color233 = color226;
               double color248 = color227;
               color223.computeColor10(color248, color233, color229, color247, color246, color245, color, 2.0);
               color239 = color241.add(color238);
            }
         }
      }
   }
}
