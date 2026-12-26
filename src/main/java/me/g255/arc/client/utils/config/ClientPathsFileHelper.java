package me.g255.arc.client.utils.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Iterator;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.config.FileBase;
import me.g255.arc.client.config.Vec3dConfigContainer;
import me.g255.arc.client.manager.Managers;

public class ClientPathsFileHelper extends FileBase {
   public static boolean nextIsWaypoint;

   public ClientPathsFileHelper(Path path) {
      super(path, "waypoints");
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void load() {
      ClientPathsFileHelper waypoint5 = this;

      Path path;
      JsonArray jsonArray;
      try {
         path = waypoint5.getPath();
         Path file17 = path;
         LinkOption[] linkOptions = new LinkOption[0];
         if (!Files.exists(file17, linkOptions)) {
            Path config130 = path;
            FileAttribute[] fileAttributes = new FileAttribute[0];
            Files.createFile(config130, fileAttributes);
         }

         jsonArray = new JsonArray();
         Iterator waypoint6 = Managers.unidentifiedHelper19.getList().iterator();

         while (waypoint6.hasNext()) {
            Vec3dConfigContainer vec3dConfigContainer = (Vec3dConfigContainer)waypoint6.next();
            if (vec3dConfigContainer instanceof WaypointConfig) {
               jsonArray.add(vec3dConfigContainer.encodeConfigValue(25681, 44222, '\u218e'));
            }
         }
      } catch (IOException ioException) {
         Bootstrap.logError("Could not save file for waypoints.json!");
         ioException.printStackTrace();
         return;
      }

      waypoint5 = this;
      Path waypoint7 = path;

      try {
         waypoint5.createIndex9(waypoint7, this.getConfig2(jsonArray));
      } catch (IOException ioException2) {
         Bootstrap.logError("Could not save file for waypoints.json!");
         ioException2.printStackTrace();
      }
   }

   @Override
   public void save() {
      try {
         Path path = this.getPath();
         if (!Files.exists(path, new LinkOption[0])) {
            return;
         }

         String str = this.createFile6(path);
         JsonArray jsonArray = this.getConfig4(str);
         if (jsonArray != null) {
            Iterator config131 = jsonArray.asList().iterator();

            while (config131.hasNext()) {
               JsonObject jsonObject = ((JsonElement)config131.next()).getAsJsonObject();
               if (jsonObject.has("tag") && jsonObject.has("dimension") && jsonObject.has("ip")) {
                  Managers.unidentifiedHelper19.createConfig11(
                     new WaypointConfig(
                        jsonObject.get("tag").getAsString(),
                        jsonObject.get("ip").getAsString(),
                        jsonObject.get("dimension").getAsInt(),
                        jsonObject.get("x").getAsDouble(),
                        jsonObject.get("y").getAsDouble(),
                        jsonObject.get("z").getAsDouble()
                     )
                  );
               }
            }
         }
      } catch (IOException ioException) {
         Bootstrap.logError("Could not read file for waypoints.json!");
         ioException.printStackTrace();
      }
   }
}
