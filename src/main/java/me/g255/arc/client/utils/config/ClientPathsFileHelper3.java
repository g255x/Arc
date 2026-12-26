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
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.KeybindAction;

public class ClientPathsFileHelper3 extends FileBase {
   public static boolean firstIsConfig;

   public ClientPathsFileHelper3(Path path) {
      super(path, "macros");
   }

   public ClientPathsFileHelper3(Path path, String str) {
      super(path, str);
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void load() {
      ClientPathsFileHelper3 file18 = this;

      Path path;
      JsonArray jsonArray;
      try {
         path = file18.getPath();
         Path widget413 = path;
         LinkOption[] linkOptions = new LinkOption[0];
         if (!Files.exists(widget413, linkOptions)) {
            Path widget414 = path;
            FileAttribute[] fileAttributes = new FileAttribute[0];
            Files.createFile(widget414, fileAttributes);
         }

         jsonArray = new JsonArray();
         Iterator widget415 = Managers.playerScreenManager.getSet().iterator();

         while (widget415.hasNext()) {
            KeybindAction unidentifiedHelper17 = (KeybindAction)widget415.next();
            jsonArray.add(unidentifiedHelper17.encodeConfigValue(25681, 44222, '\u218e'));
         }
      } catch (IOException ioException) {
         Bootstrap.logError("Could not save macro file!");
         ioException.printStackTrace();
         return;
      }

      file18 = this;
      Path file19 = path;

      try {
         file18.createIndex9(file19, this.getConfig2(jsonArray));
      } catch (IOException ioException2) {
         Bootstrap.logError("Could not save macro file!");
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
         Iterator config134 = jsonArray.getAsJsonArray().iterator();

         while (config134.hasNext()) {
            JsonObject jsonObject = ((JsonElement)config134.next()).getAsJsonObject();
            if (jsonObject.has("id")) {
               String config135 = jsonObject.get("id").getAsString();
               KeybindAction unidentifiedHelper17 = Managers.playerScreenManager.findMovement(helper -> isFile9(config135, (KeybindAction)helper));
               if (unidentifiedHelper17 != null) {
                  if (jsonObject.has("runOnRelease")) {
                     unidentifiedHelper17.lastIsConfig = jsonObject.get("runOnRelease").getAsBoolean();
                  }

                  if (jsonObject.has("value")) {
                     unidentifiedHelper17.createValue36(jsonObject.get("value").getAsInt());
                  }
               }
            }
         }
      } catch (IOException ioException) {
         Bootstrap.logError("Could not read macro file!");
         ioException.printStackTrace();
      }
   }

   static boolean isFile9(String str, KeybindAction unidentifiedHelper17) {
      return unidentifiedHelper17.getConfigKey().equals(str);
   }
}
