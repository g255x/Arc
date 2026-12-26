package me.g255.arc.client.utils.config;

import com.google.gson.JsonArray;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Iterator;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.config.FileBase;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.client.UI;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class ClientPathsFileHelper2 extends FileBase {
   public ClientPathsFileHelper2(Path module351) {
      super(module351, "clickgui");
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void load() {
      ClientPathsFileHelper2 config132 = this;

      Path widget408;
      JsonArray jsonArray;
      try {
         widget408 = config132.getPath();
         Path widget409 = widget408;
         LinkOption[] linkOptions = new LinkOption[0];
         if (!Files.exists(widget409, linkOptions)) {
            Path widget410 = widget408;
            FileAttribute[] fileAttributes = new FileAttribute[0];
            Files.createFile(widget410, fileAttributes);
         }

         jsonArray = new JsonArray();
         // UI 未初始化时（例如启动阶段崩溃）drawScreenScreen 为 null，
         // 关闭钩子仍会走到这里，这里跳过而不是抛 NPE 打断配置保存。
         java.util.List list = UI.drawScreenScreen == null
               ? new java.util.ArrayList()
               : UI.drawScreenScreen.getList();
         Iterator widget411 = list.iterator();

         while (widget411.hasNext()) {
            CategoryPanel categoryPanel = (CategoryPanel)widget411.next();
            jsonArray.add(categoryPanel.encodeConfigValue(25681, 44222, '\u218e'));
         }
      } catch (IOException ioException) {
         Bootstrap.logError("Could not save clickgui file!");
         ioException.printStackTrace();
         return;
      }

      config132 = this;
      Path widget412 = widget408;

      try {
         config132.createIndex9(widget412, this.getConfig2(jsonArray));
      } catch (IOException ioException2) {
         Bootstrap.logError("Could not save clickgui file!");
         ioException2.printStackTrace();
      }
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
           iterator = this.getConfig4(string).getAsJsonArray().iterator();
       }
       catch (Exception exception) {
           Bootstrap.logError("Could not read clickgui file!");
           exception.printStackTrace();
           return;
       }
       while (iterator.hasNext()) {
           JsonObject jsonObject = iterator.next().getAsJsonObject();
           if (!jsonObject.has("category")) continue;
           JsonElement jsonElement = jsonObject.get("category");
           this.computeConfig21(ModuleCategory.createMovement5(jsonElement.getAsString())).createConfig21(jsonObject);
       }
       return;
   }

   public CategoryPanel computeConfig21(ModuleCategory moduleCategory) {
      Iterator config133 = UI.drawScreenScreen.getList().iterator();

      while (config133.hasNext()) {
         CategoryPanel categoryPanel = (CategoryPanel)config133.next();
         if (categoryPanel.getModuleCategory().equals(moduleCategory)) {
            return categoryPanel;
         }
      }

      return null;
   }
}
