package me.g255.arc.client;

import java.io.InputStream;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import me.g255.arc.client.command.ClientCommand;
import me.g255.arc.client.config.ClientPaths;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.config.FileBase;
import me.g255.arc.client.manager.AntiCheatManager;
import me.g255.arc.client.manager.BlockPosWorldManager;
import me.g255.arc.client.manager.BreakManager;
import me.g255.arc.client.manager.CommandSourceChatScreenHelper;
import me.g255.arc.client.manager.DrawMatrixManager;
import me.g255.arc.client.manager.EntityEntityStatusS2CPacketManager;
import me.g255.arc.client.manager.EntityEntityTrackerUpdateS2CPacketHelper;
import me.g255.arc.client.manager.EntityManager;
import me.g255.arc.client.manager.FileManager;
import me.g255.arc.client.manager.FramebufferBuilderHelper;
import me.g255.arc.client.manager.FriendManager;
import me.g255.arc.client.manager.InventoryTracker;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ModuleManager;
import me.g255.arc.client.manager.MovementTracker;
import me.g255.arc.client.manager.PlayerScreenManager;
import me.g255.arc.client.manager.PlayerStateManager;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.manager.TextManager;
import me.g255.arc.client.manager.WaypointManager;
import me.g255.arc.client.manager.FontLoaderInitListener;
import me.g255.arc.client.manager.Vec3dPlayerHelper;
import me.g255.arc.client.module.client.PlayerModule;
import me.g255.arc.client.render.BufferVertexBase;
import me.g255.arc.client.utils.render.DrawTextLayerTypeHelper;
import me.g255.arc.client.utils.render.MatrixUtils;
import me.g255.arc.client.utils.render.ColorManagerHolder;

public class Bootstrap {
   public static final String otherModule = "Arc";
   public static final String nextModule = "1.1.1";
   private static final Logger targetModule = LogManager.getLogger("Arc");
   public static ClientPaths clientPaths;
   public static Thread thread;
   public static ExecutorService executorService;
   public static boolean isThread;

   public static void computeConfig2() {
      logInfo("Initializing Renderer ...");
      MatrixUtils.createMatrix();
      ColorManagerHolder.createColor36();
      DrawTextLayerTypeHelper.createColor57();
   }

   public static void createConfig2() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      Mc.client = client2;
      ClientCommand.client = client2;
      ConfigContainer.client = client2;
      BufferVertexBase.client = client2;
      logInfo("Starting preInit ...");
      executorService = Executors.newFixedThreadPool(2);
      logInfo("Initializing NetworkManager ...");
      Managers.serverManager = new ServerManager();
      logInfo("Initializing MacroManager ...");
      Managers.playerScreenManager = new PlayerScreenManager();
      logInfo("Initializing HUDManager ...");
      Managers.drawMatrixManager = new DrawMatrixManager();
      logInfo("Initializing ModuleManager ...");
      Managers.moduleManager = new ModuleManager();
      logInfo("Initializing ReloadManager ...");
      Managers.unidentifiedHelper3 = new FontLoaderInitListener();
      logInfo("Initializing SocialManager ...");
      Managers.friendManager = new FriendManager();
      logInfo("Initializing WaypointManager ...");
      Managers.unidentifiedHelper19 = new WaypointManager();
      logInfo("Initializing TickManager ...");
      Managers.entityManager = new EntityManager();
      logInfo("Initializing InventoryManager ...");
      Managers.inventoryTracker = new InventoryTracker();
      logInfo("Initializing PositionManager ...");
      Managers.vec3dPlayerHelper = new Vec3dPlayerHelper();
      logInfo("Initializing RotationManager ...");
      Managers.movementTracker = new MovementTracker();
      Managers.movementTracker.text = null;
      logInfo("Initializing HitboxManager ...");
      Managers.entityEntityTrackerUpdateS2CPacketHelper = new EntityEntityTrackerUpdateS2CPacketHelper();
      logInfo("Initializing BreakManager ...");
      Managers.breakManager = new BreakManager();
      logInfo("Initializing AntiCheatManager ...");
      Managers.antiCheatManager = new AntiCheatManager();
      logInfo("Initializing MovementManager ...");
      Managers.playerStateManager = new PlayerStateManager();
      logInfo("Initializing HoleManager ...");
      Managers.blockPosWorldManager = new BlockPosWorldManager();
      logInfo("Initializing TotemManager ...");
      Managers.entityEntityStatusS2CPacketManager = new EntityEntityStatusS2CPacketManager();
      logInfo("Initializing I18NManager ...");
      Managers.textManager = new TextManager();
      logInfo("Initializing CommandManager ...");
      Managers.commandSourceChatScreenHelper = new CommandSourceChatScreenHelper();
      logInfo("Initializing SoundManager ...");
      Managers.soundManager = new SoundManager();
      logInfo("Initializing ShaderManager ...");
      Managers.framebufferBuilderHelper = new FramebufferBuilderHelper();
      logInfo("Initializing LookupManager ...");
      Managers.fileManager = new FileManager();
      logInfo("Initializing RenderManager ...");
      Managers.renderUtils = new RenderUtils();
      logInfo("Starting postInit ...");
      clientPaths = new ClientPaths();
      logInfo("Loading Scripts ...");
      PlayerModule.computeIndex7();
      logInfo("Loading Config ...");
      ExecutorService config12 = executorService;
      final MinecraftClient client3 = client2;
      Runnable runnable = new Runnable() {
         @Override
         public void run() {
            Bootstrap.createFile4(client3);
         }
      };
      config12.submit(runnable);
      logInfo("Initializing shutdown hook ...");
      thread = new Thread();
      Runtime runtime = Runtime.getRuntime();
      Thread thread2 = thread;
      runtime.addShutdownHook(thread2);
   }

   public static boolean isMouse() {
      return FabricLoader.getInstance().getModContainer("baritone").isPresent() || FabricLoader.getInstance().getModContainer("baritone-meteor").isPresent();
   }

   public static boolean isMouse2() {
      return FabricLoader.getInstance().getModContainer("mousetweaks").isPresent();
   }

   public static boolean isMouse3() {
      return FabricLoader.getInstance().getModContainer("immediatelyfast").isPresent();
   }

   public static boolean isMouse4() {
      return FabricLoader.getInstance().getModContainer("ias").isPresent();
   }

   public static void logInfo(String str) {
      targetModule.info("[{}] {}", "Arc", str);
   }

   public static void createValue15(String str, Object... value) {
      Logger logger = targetModule;
      Object[] value63 = new Object[]{str};
      logger.info(String.format("[{}] %s", value63), "Arc", value);
   }

   public static void logError(String str) {
      targetModule.error("[{}] {}", "Arc", str);
   }

   public static void createFile2(String str, Object... value) {
      Logger prevFile = targetModule;
      Object[] currentFile = new Object[]{str};
      prevFile.error(String.format("[{}] %s", currentFile), "Arc", value);
   }

   public static InputStream createFile3(String str) {
      return Bootstrap.class.getClassLoader().getResourceAsStream(str);
   }

   static void createFile4(MinecraftClient client2) {
      Iterator lastFile = clientPaths.getSet().iterator();

      while (lastFile.hasNext()) {
         FileBase fileBase = (FileBase)lastFile.next();
         FileBase firstFile = fileBase;

         try {
            firstFile.save();
         } catch (Exception exception) {
            exception.printStackTrace();
            logError("An error occurred while loading the file " + fileBase.getText());
         }
      }

      Runnable runnable = Bootstrap::computeConfig3;
      client2.executeSync(runnable);
   }

   private static void computeConfig3() {
      isThread = true;
      logInfo("Config loaded");
   }
}
