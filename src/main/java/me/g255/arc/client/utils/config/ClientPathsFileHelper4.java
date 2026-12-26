package me.g255.arc.client.utils.config;

import com.google.gson.JsonArray;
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
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.client.Font;
import me.g255.arc.client.module.client.HUD;
import me.g255.arc.client.module.client.UI;
import com.google.gson.JsonElement;

public class ClientPathsFileHelper4 extends FileBase {
   private final String text;

   public ClientPathsFileHelper4(Path module352, String str, String module353) {
      super(module352, str);
      this.text = module353;
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void load() {
      ClientPathsFileHelper4 config136 = this;

      Path config137;
      JsonObject jsonObject2;
      JsonArray jsonArray;
      try {
         config137 = config136.getPath();
         Path config138 = config137;
         LinkOption[] linkOptions = new LinkOption[0];
         if (!Files.exists(config138, linkOptions)) {
            Path config139 = config137;
            FileAttribute[] fileAttributes = new FileAttribute[0];
            Files.createFile(config139, fileAttributes);
         }

         jsonObject2 = new JsonObject();
         JsonObject jsonObject3 = jsonObject2;
         Object[] module354 = new Object[]{"Arc", "1.1.1"};
         jsonObject3.addProperty("version", String.format("%s %s", module354));
         jsonArray = new JsonArray();
         Iterator module355 = Managers.moduleManager.createModule11().iterator();

         while (module355.hasNext()) {
            ModuleBase moduleBase2 = (ModuleBase)module355.next();
            if (!this.isModule5(moduleBase2, this.text)) {
               jsonArray.add(moduleBase2.encodeConfigValue(25681, 44222, '\u218e'));
            }
         }
      } catch (IOException ioException) {
         Object[] module356 = new Object[]{this.getPath()};
         Bootstrap.createFile2("Could not save file for {}!", module356);
         ioException.printStackTrace();
         return;
      }

      JsonObject jsonObject4 = jsonObject2;

      try {
         jsonObject4.add("configs", jsonArray);
         this.createIndex9(config137, this.getConfig2(jsonObject2));
      } catch (IOException ioException2) {
         Object[] module357 = new Object[]{this.getPath()};
         Bootstrap.createFile2("Could not save file for {}!", module357);
         ioException2.printStackTrace();
      }
   }

   private boolean isModule5(ModuleBase moduleBase2, String str) {
      boolean isModule114;
      if (moduleBase2.getModuleCategory() != ModuleCategory.RENDER
         && moduleBase2.getModuleCategory() != ModuleCategory.otherMOVEMENT
         && !(moduleBase2 instanceof HUD)
         && !(moduleBase2 instanceof UI)
         && !(moduleBase2 instanceof Font)
         && !(moduleBase2 instanceof ColorHelper3)) {
         isModule114 = false;
         if (str.equalsIgnoreCase("visual")) {
            return true;
         }
      } else {
         isModule114 = true;
         if (str.equalsIgnoreCase("visual")) {
            return false;
         }
      }

      return str.equalsIgnoreCase("module") ? isModule114 : false;
   }

   @Override
   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public void save() {
       Iterator<JsonElement> iterator;
       try {
           Path path = this.getPath();
           LinkOption[] linkOptionArray = new LinkOption[]{};
           if (!Files.exists(path, linkOptionArray)) {
               return;
           }
           String string = this.createFile6(path);
           JsonObject jsonObject = this.getConfig3(string);
           if (!jsonObject.has("configs")) return;
           iterator = jsonObject.getAsJsonArray("configs").asList().iterator();
       }
       catch (IOException iOException) {
           Object[] objectArray = new Object[]{this.getPath()};
           Bootstrap.createFile2("Could not read file for {}!", objectArray);
           iOException.printStackTrace();
           return;
       }
       while (iterator.hasNext()) {
           ModuleBase moduleBase;
           JsonObject jsonObject = iterator.next().getAsJsonObject();
           if (!jsonObject.has("id") || (moduleBase = Managers.moduleManager.createModule10(jsonObject.get("id").getAsString())) == null || this.isModule5(moduleBase, this.text)) continue;
           moduleBase.computeSetting14(jsonObject);
       }
       return;
   }
}
