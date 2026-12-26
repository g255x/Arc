package me.g255.arc.client.config;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.config.FriendType;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.config.ClientPathsFileHelper;
import me.g255.arc.client.utils.config.ClientPathsFileHelper2;
import me.g255.arc.client.utils.config.ClientPathsFileHelper3;
import me.g255.arc.client.utils.config.ClientPathsFileHelper4;
import me.g255.arc.client.utils.config.ClientPathsFileHelper5;
import me.g255.arc.client.utils.config.ClientPathsFileHelper6;
import me.g255.arc.client.utils.config.FileHelper;

public class ClientPaths {
   public Path path;
   public ClientPathsFileHelper2 clientPathsFileHelper2;
   public ClientPathsFileHelper5 clientPathsFileHelper5;
   public File file;
   public File otherConfig;
   private final Set set = new HashSet();
   private ClientPathsFileHelper4 clientPathsFileHelper4;
   private ClientPathsFileHelper3 clientPathsFileHelper3;

   public ClientPaths() {
      this.setConfig();
   }

   public void setConfig() {
      this.path = Mc.client.runDirectory.toPath().resolve("Arc");
      Path config13 = this.path.resolve("Configs");
      Path config14 = this.path.resolve("Macros");
      Path config15 = this.path.resolve("Fonts");
      Path config16 = this.path.resolve("Kits");
      Path config17 = this.path.resolve("Scripts");
      LinkOption[] linkOptions = new LinkOption[0];
      if (!Files.exists(this.path, linkOptions)) {
         try {
            Files.createDirectory(this.path, new FileAttribute[0]);
         } catch (IOException ioException) {
            Bootstrap.logError("Could not create client dir");
            ioException.printStackTrace();
         }
      }

      if (!Files.exists(config13, linkOptions)) {
         try {
            Files.createDirectory(config13, new FileAttribute[0]);
         } catch (IOException ioException2) {
            Bootstrap.logError("Could not create config dir");
            ioException2.printStackTrace();
         }
      }

      if (!Files.exists(config14, linkOptions)) {
         try {
            Files.createDirectory(config14, new FileAttribute[0]);
         } catch (IOException ioException3) {
            Bootstrap.logError("Could not create marco dir");
            ioException3.printStackTrace();
         }
      }

      if (!Files.exists(config15, linkOptions)) {
         try {
            Files.createDirectory(config15, new FileAttribute[0]);
         } catch (IOException ioException4) {
            Bootstrap.logError("Could not create fonts dir");
            ioException4.printStackTrace();
         }
      }

      if (!Files.exists(config16, linkOptions)) {
         try {
            Files.createDirectory(config16, new FileAttribute[0]);
         } catch (IOException ioException5) {
            Bootstrap.logError("Could not create kit dir");
            ioException5.printStackTrace();
         }
      }

      if (!Files.exists(config17, linkOptions)) {
         try {
            Files.createDirectory(config17, new FileAttribute[0]);
         } catch (IOException ioException6) {
            Bootstrap.logError("Could not create script dir");
            ioException6.printStackTrace();
         }
      }

      this.set.add(new ClientPathsFileHelper3(this.path));
      this.set.add(new ClientPathsFileHelper(this.path));
      FriendType[] unidentifiedOption2s = FriendType.values();
      for (int index23 = 0; index23 < unidentifiedOption2s.length; index23++) {
         this.set.add(new ClientPathsFileHelper6(this.path, unidentifiedOption2s[index23]));
      }

      this.file = config16.toFile();
      this.otherConfig = config17.toFile();
      this.clientPathsFileHelper2 = new ClientPathsFileHelper2(this.path);
      this.clientPathsFileHelper5 = new ClientPathsFileHelper5(this.path);
      Iterator module242 = Managers.moduleManager.createModule11().iterator();

      while (module242.hasNext()) {
         ModuleBase moduleBase = (ModuleBase)module242.next();
         this.set.add(new FileHelper(this.path.resolve("Modules"), moduleBase));
      }
   }

   public void setModule2() {
      Iterator module243 = this.set.iterator();

      while (module243.hasNext()) {
         ((FileBase)module243.next()).load();
      }
   }

   public void setThread() {
      ExecutorService lastThread = Bootstrap.executorService;
      Runnable runnable = this::setFile4;
      lastThread.submit(runnable);
   }

   public void createConfig17() {
      ExecutorService config18 = Bootstrap.executorService;
      Runnable runnable = this::setFile3;
      config18.submit(runnable);
   }

   public void createConfig19(String str, String config19) {
      this.clientPathsFileHelper4 = new ClientPathsFileHelper4(this.path.resolve("Configs"), str, config19);
      this.clientPathsFileHelper4.load();
   }

   public boolean isConfig11(String str, String config20) {
      Path config21 = this.path.resolve("Configs");
      this.clientPathsFileHelper4 = new ClientPathsFileHelper4(config21, str, config20);
      Path config22 = config21;
      String config23 = str + ".json";
      config22 = config22.resolve(config23);
      LinkOption[] linkOptions = new LinkOption[0];
      if (!Files.exists(config22, linkOptions)) {
         ChatUtils.sendError("Could not find config file: " + str);
         return false;
      } else {
         ExecutorService executorService2 = Bootstrap.executorService;
         Runnable runnable = this::setFile2;
         executorService2.submit(runnable);
         return true;
      }
   }

   public void createConfig20(String str) {
      ExecutorService firstThread = Bootstrap.executorService;
      final String tempThread = str;
      final ClientPaths clientPaths = this;
      Runnable runnable = new Runnable() {
         @Override
         public void run() {
            clientPaths.setFile(tempThread);
         }
      };
      firstThread.submit(runnable);
   }

   public boolean isConfig12(String str) {
      Path config24 = this.path.resolve("Macros");
      this.clientPathsFileHelper3 = new ClientPathsFileHelper3(config24, str);
      Path config25 = config24;
      String config26 = str + ".json";
      config25 = config25.resolve(config26);
      LinkOption[] linkOptions = new LinkOption[0];
      if (!Files.exists(config25, linkOptions)) {
         ChatUtils.sendError("Could not find config file: " + str);
         return false;
      } else {
         ExecutorService executorService2 = Bootstrap.executorService;
         Runnable runnable = this::setMovement5;
         executorService2.submit(runnable);
         return true;
      }
   }

   public void findConfig() {
      this.clientPathsFileHelper2.load();
   }

   public void getThread() {
      ExecutorService newThread = Bootstrap.executorService;
      Runnable runnable = this.clientPathsFileHelper2::save;
      newThread.submit(runnable);
   }

   public void setThread2() {
      this.clientPathsFileHelper5.load();
   }

   public void setThread3() {
      ExecutorService oldThread = Bootstrap.executorService;
      Runnable runnable = this.clientPathsFileHelper5::save;
      oldThread.submit(runnable);
   }

   public Set getSet() {
      return this.set;
   }

   public void setMovement3(FileBase fileBase) {
      this.set.add(fileBase);
   }

   public void setMovement4(FileBase fileBase) {
      this.set.remove(fileBase);
   }

   public Path getPath() {
      return this.path;
   }

   private void setMovement5() {
      this.clientPathsFileHelper3.save();
   }

   void setFile(String str) {
      this.clientPathsFileHelper3 = new ClientPathsFileHelper3(this.path.resolve("Macros"), str);
      this.clientPathsFileHelper3.load();
   }

   private void setFile2() {
      this.clientPathsFileHelper4.save();
   }

   private void setFile3() {
      Iterator file5 = this.set.iterator();

      while (file5.hasNext()) {
         FileBase fileBase = (FileBase)file5.next();
         if (fileBase instanceof FileHelper) {
            fileBase.save();
         }
      }
   }

   private void setFile4() {
      Iterator file6 = this.set.iterator();

      while (file6.hasNext()) {
         FileBase fileBase = (FileBase)file6.next();
         if (fileBase instanceof FileHelper) {
            fileBase.load();
         }
      }
   }
}
