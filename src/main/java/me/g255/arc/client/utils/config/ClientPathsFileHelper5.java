package me.g255.arc.client.utils.config;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import me.g255.arc.client.config.FileBase;
import me.g255.arc.client.utils.render.FontLoader;

public class ClientPathsFileHelper5 extends FileBase {
   public static boolean tempIsConfig;

   public ClientPathsFileHelper5(Path path) {
      super(path, "font");
   }

   @Override
   public void load() {
      try {
         Path path = this.getPath();
         if (!Files.exists(path, new LinkOption[0])) {
            Files.createFile(path, new FileAttribute[0]);
         }

         JsonObject jsonObject = new JsonObject();
         jsonObject.addProperty("font", FontLoader.text);
         this.createIndex9(path, this.getConfig2(jsonObject));
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   @Override
   public void save() {
      try {
         Path path = this.getPath();
         if (Files.exists(path, new LinkOption[0])) {
            String str = this.createFile6(path);
            JsonObject jsonObject = this.getConfig3(str);
            FontLoader.text = jsonObject.get("font").getAsString();
         }
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }
}
