package me.g255.arc.client.utils.config;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.config.FileBase;
import me.g255.arc.client.module.ModuleBase;

public class FileHelper extends FileBase {
   private final ModuleBase moduleBase;
   public static boolean isModule90;

   public FileHelper(Path module358, ModuleBase moduleBase2) {
      super(module358, moduleBase2.getConfigKey());
      this.moduleBase = moduleBase2;
   }

   @Override
   public void load() {
      FileHelper module359 = this;

      try {
         Path module360 = module359.getPath();
         Path module361 = module360;
         LinkOption[] linkOptions = new LinkOption[0];
         if (!Files.exists(module361, linkOptions)) {
            Path module362 = module360;
            FileAttribute[] fileAttributes = new FileAttribute[0];
            Files.createFile(module362, fileAttributes);
         }

         JsonObject jsonObject = this.moduleBase.encodeConfigValue(25681, 44222, '\u218e');
         this.createIndex9(module360, this.getConfig2(jsonObject));
      } catch (IOException ioException) {
         Object[] module363 = new Object[]{this.moduleBase.getText2()};
         Bootstrap.createFile2("Could not save file for {}!", module363);
         ioException.printStackTrace();
      }
   }

   @Override
   // restored with Procyon (compiles, call/field/constant fingerprint equals the deobf jar)
   public void save() {
       try {
           final Path path = this.getPath();
           if (Files.exists(path, (LinkOption[])new LinkOption[0])) {
               this.moduleBase.computeSetting14(this.getConfig3(this.createFile6(path)));
           }
       }
       catch (final IOException lastException) {
           Bootstrap.createFile2("Could not read file for {}!", this.moduleBase.getText2());
           lastException.printStackTrace();
       }
   }
}
