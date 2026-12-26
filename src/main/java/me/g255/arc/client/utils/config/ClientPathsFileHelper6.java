package me.g255.arc.client.utils.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Iterator;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.config.FileBase;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.config.FriendType;

public class ClientPathsFileHelper6 extends FileBase {
   private final FriendType unidentifiedOption2;
   public static boolean newIsConfig;

   public ClientPathsFileHelper6(Path path, FriendType unidentifiedOption22) {
      super(path, unidentifiedOption22.name());
      this.unidentifiedOption2 = unidentifiedOption22;
   }

   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void load() {
      ClientPathsFileHelper6 file20 = this;

      Path path;
      JsonArray jsonArray;
      try {
         path = file20.getPath();
         Path friend108 = path;
         LinkOption[] linkOptions = new LinkOption[0];
         if (!Files.exists(friend108, linkOptions)) {
            Path friend109 = path;
            FileAttribute[] fileAttributes = new FileAttribute[0];
            Files.createFile(friend109, fileAttributes);
         }

         jsonArray = new JsonArray();
         Iterator friend110 = Managers.friendManager.createMovement17(this.unidentifiedOption2).iterator();

         while (friend110.hasNext()) {
            String str = (String)friend110.next();
            jsonArray.add(new JsonPrimitive(str));
         }
      } catch (IOException ioException) {
         Object[] friend111 = new Object[1];
         FriendType unidentifiedOption22 = this.unidentifiedOption2;
         Object[] friend112 = friend111;
         Object[] friend113 = friend111;
         friend112[0] = unidentifiedOption22.name().toLowerCase();
         Bootstrap.createFile2("Could not save file for {}.json!", friend113);
         ioException.printStackTrace();
         return;
      }

      file20 = this;
      Path file21 = path;

      try {
         file20.createIndex9(file21, this.getConfig2(jsonArray));
      } catch (IOException ioException2) {
         Object[] file22 = new Object[1];
         FriendType unidentifiedOption23 = this.unidentifiedOption2;
         Object[] file23 = file22;
         Object[] file24 = file22;
         file23[0] = unidentifiedOption23.name().toLowerCase();
         Bootstrap.createFile2("Could not save file for {}.json!", file24);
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
            Iterator friend114 = jsonArray.asList().iterator();

            while (friend114.hasNext()) {
               JsonElement jsonElement = (JsonElement)friend114.next();
               Managers.friendManager.computePlayer6(jsonElement.getAsString(), this.unidentifiedOption2);
            }
         }
      } catch (IOException ioException) {
         Object[] friend115 = new Object[]{this.unidentifiedOption2.name().toLowerCase()};
         Bootstrap.createFile2("Could not read file for {}.json!", friend115);
         ioException.printStackTrace();
      }
   }
}
