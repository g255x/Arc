package me.g255.arc.client.manager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import java.util.stream.Stream;
import me.g255.arc.client.config.Vec3dConfigContainer;
import me.g255.arc.client.utils.config.WaypointConfig;

public class WaypointManager {
   private final List list = new CopyOnWriteArrayList();
   public static boolean targetIsConfig;

   public void createConfig11(Vec3dConfigContainer vec3dConfigContainer) {
      this.list.add(vec3dConfigContainer);
   }

   public void createConfig12(Vec3dConfigContainer... value) {
      for (int index64 = 0; index64 < value.length; index64++) {
         this.createConfig11(value[index64]);
      }
   }

   public boolean isConfig3(Vec3dConfigContainer vec3dConfigContainer) {
      return this.list.remove(vec3dConfigContainer);
   }

   public boolean isConfig4() {
      List config50 = this.list;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object config51) {
            return WaypointManager.isConfig10((Vec3dConfigContainer)config51);
         }
      };
      return config50.removeIf(predicate);
   }

   public boolean isConfig5(String str) {
      List config52 = this.list;
      final String config53 = str;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object str) {
            return WaypointManager.isConfig9(config53, (Vec3dConfigContainer)str);
         }
      };
      return config52.removeIf(predicate);
   }

   public boolean isConfig6(String str) {
      Stream config54 = this.list.stream();
      final String config55 = str;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object str) {
            return WaypointManager.isConfig8(config55, (Vec3dConfigContainer)str);
         }
      };
      return config54.anyMatch(predicate);
   }

   public void createConfig13() {
      List config56 = this.list;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object config57) {
            return WaypointManager.isConfig7((Vec3dConfigContainer)config57);
         }
      };
      config56.removeIf(predicate);
   }

   public List getList() {
      return this.list;
   }

   public List createConfig14() {
      ArrayList arrayList = new ArrayList();
      Iterator config58 = this.getList().iterator();

      while (config58.hasNext()) {
         Vec3dConfigContainer vec3dConfigContainer = (Vec3dConfigContainer)config58.next();
         ArrayList config59 = arrayList;
         String str = vec3dConfigContainer.getText();
         config59.add(str);
      }

      return arrayList;
   }

   static boolean isConfig7(Vec3dConfigContainer vec3dConfigContainer) {
      boolean isConfig17;
      if (!(vec3dConfigContainer instanceof WaypointConfig)) {
         isConfig17 = true;
      } else {
         isConfig17 = false;
      }

      return isConfig17;
   }

   static boolean isConfig8(String str, Vec3dConfigContainer vec3dConfigContainer) {
      return vec3dConfigContainer.getText2().contains(str);
   }

   static boolean isConfig9(String str, Vec3dConfigContainer vec3dConfigContainer) {
      return vec3dConfigContainer.getText2().equalsIgnoreCase(str);
   }

   static boolean isConfig10(Vec3dConfigContainer vec3dConfigContainer) {
      return vec3dConfigContainer.getText2().contains("Last Death");
   }
}
