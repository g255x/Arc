package me.g255.arc.client.module.client;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.Mc;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.Enabled;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting5;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.config.FileHelper;
import me.g255.arc.client.utils.render.DrawMatrixHelper;
import java.util.ArrayList;

public class PlayerModule extends ModuleBase {
   public static final List module18 = new ArrayList();
   public static final HashMap module20 = new HashMap();
   private static final long module17 = 0L;
   private static final String[] module19 = null;
   private static final String[] module21 = null;
   private static final Map module22 = new HashMap();

   public PlayerModule() {
      super("Scripts", "Manage your scripts", ModuleCategory.CLIENT);
      this.registerSetting(createSetting97("Reload", "Reload scripts from directory", PlayerModule::createModule18));
   }

   public static void createSetting106(short setting228, int setting229) {
      if (setting228 >= 0) {
         createModule17();
         computeIndex7();
         if (setting228 >= 0 && setting229 > 0) {
            return;
         }
      }
   }

   public static void computeIndex7() {
      try {
         File file = Bootstrap.clientPaths.otherConfig;
         if (file.exists() && file.isDirectory()) {
            File[] files = file.listFiles(File::isFile);
            int index76 = files.length;

            for (int index77 = 0; index77 < index76; index77++) {
               File chat38 = files[index77];
               if (chat38.getName().endsWith(".script")) {
                  try {
                     String str = Files.readString(chat38.toPath());
                     String widget181 = computeModule7(str, "func onEnable {");
                     String widget182 = computeModule7(str, "func onDisable {");
                     String[] widget183 = widget181.split("\n");
                     String[] widget184 = widget182.split("\n");
                     String widget185 = chat38.getName();
                     Enabled enabled = new Enabled(widget185.substring(0, widget185.lastIndexOf(".")), ModuleCategory.CLIENT, widget183, widget184);
                     Managers.moduleManager.getModule6(enabled);
                     Managers.playerScreenManager.setMovement(enabled.computeSetting2());
                     CategoryPanel categoryPanel = computeModule6();
                     FileHelper fileHelper = new FileHelper(Bootstrap.clientPaths.path.resolve("Modules"), enabled);
                     Bootstrap.clientPaths.getSet().add(fileHelper);
                     module20.put(enabled, fileHelper);
                     module18.add(enabled);
                     computeModule6().getList().add(new DrawMatrixHelper(enabled, categoryPanel, 0.0F, 0.0F));
                  } catch (Exception exception) {
                     Bootstrap.logError("Failed load script " + chat38.getName() + "!");
                     if (Mc.client.player != null) {
                        ChatUtils.sendError("Failed load script " + chat38.getName() + "!");
                     }

                     exception.printStackTrace();
                  }
               }
            }
         }
      } catch (Exception exception2) {
         Bootstrap.logError("Failed load scripts!");
         if (Mc.client.player != null) {
            ChatUtils.sendError("Failed load scripts!");
         }

         exception2.printStackTrace();
      }
   }

   public static void createModule17() {
      Iterator module282 = module18.iterator();

      while (module282.hasNext()) {
         ClientModule clientModule = (ClientModule)module282.next();
         Managers.moduleManager.createModule9(clientModule);
         Managers.playerScreenManager.setMovement2(clientModule.computeSetting2());
         List module283 = computeModule6().getList();
         final ClientModule clientModule2 = clientModule;
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object module284) {
               return PlayerModule.isModule8(clientModule2, (DrawMatrixHelper)module284);
            }
         };
         module283.removeIf(predicate);
         Set set = Bootstrap.clientPaths.getSet();
         Object module285 = module20.get(clientModule);
         set.remove(module285);
      }

      module18.clear();
      module20.clear();
   }

   private static CategoryPanel computeModule6() {
      return UI.drawScreenScreen == null ? null : (CategoryPanel)UI.drawScreenScreen.getList().getLast();
   }

   public static String computeModule7(String str, String module286) {
      int module287 = str.indexOf(module286);
      if (module287 == -1) {
         return null;
      }

      module287 += module286.length();
      int module288 = str.indexOf("}", module287);
      return module288 == -1 ? null : str.substring(module287, module288).trim();
   }

   static boolean isModule8(ClientModule clientModule, DrawMatrixHelper drawMatrixHelper) {
      boolean isModule109;
      if (drawMatrixHelper.getModuleBase() == clientModule) {
         isModule109 = true;
      } else {
         isModule109 = false;
      }

      return isModule109;
   }

   private static void createModule18() {
      createModule17();
      computeIndex7();
   }

   private static BooleanSetting5 createSetting97(String str, String setting230, Runnable runnable) {
      return new BooleanSetting5(str, setting230, runnable);
   }
}
