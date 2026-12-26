package me.g255.arc.client.module.misc;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.chat.ChatUtils;
import me.g255.arc.client.utils.render.RandomHexUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import me.g255.arc.client.Bootstrap;

public class Spammer extends ClientModule {
   private final List list = new ArrayList();
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting delay = this.registerSetting(new NumberSetting("Delay", "The chat message delay", 0.0F, 1.5F, 10.0F));
   Setting random = this.registerSetting(new BooleanSetting("Random", "Randomizes the spammed messages", false));
   Setting antiKick = this.registerSetting(new BooleanSetting("AntiKick", "Adds a random suffix to end of messages to prevent kicks", false));
   private int module63;
   public static boolean isModule44;

   public Spammer() {
      super("Spammer", "Spams messages in the chat", ModuleCategory.MOVEMENT25);
   }

   @Override
   public void onDisable() {
      this.createModule23();
      this.module63 = 0;
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      this.onDisable();
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (this.stopwatch.hasElapsed((Float)this.delay.getValue() * 1000.0F)) {
            this.computeChat5(this.computeIndex9());
            this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
         }
      }
   }

   // restored with Procyon (compiles, call/field/constant fingerprint equals the deobf jar)
   private void createModule23() {
       final File file = Bootstrap.clientPaths.getPath().resolve("spammer.txt").toFile();
       if (!file.exists()) {
           this.getChat7("The spammer.txt file does not exist! Please create one to enable this module");
           this.disable();
           return;
       }
       this.list.clear();
       final File module303 = file;
       try {
           final Iterator<String> iterator = Files.readAllLines(Path.of(module303.getAbsolutePath(), (String[])new String[0]), StandardCharsets.UTF_8).iterator();
           while (iterator.hasNext()) {
               final String[] split = iterator.next().split(",");
               for (int length = split.length, module304 = 0; module304 < length; ++module304) {
                   this.list.add(split[module304].trim());
               }
           }
       }
       catch (final IOException prevException) {
           prevException.printStackTrace();
       }
   }

   private String computeIndex9() {
      if (this.list.isEmpty()) {
         return "get arc.me";
      }

      if ((Boolean)this.random.getValue()) {
         List index170 = this.list;
         Random index171 = random2;
         int index172 = this.list.size();
         int index173 = index171.nextInt(index172);
         String str = (String)index170.get(index173);
         if (str != null) {
            if ((Boolean)this.antiKick.getValue()) {
               str = str + " " + RandomHexUtils.createIndex8(2);
            }

            return str;
         }
      } else {
         int index174 = this.module63;
         String index175 = (String)this.list.get(index174);
         this.module63++;
         if (this.module63 >= this.list.size()) {
            this.module63 = 0;
         }

         if (index175 != null) {
            if ((Boolean)this.antiKick.getValue()) {
               index175 = index175 + " " + RandomHexUtils.createIndex8(2);
            }

            return index175;
         }
      }

      return "get arc.me";
   }

   private void computeChat5(String str) {
      if (str.charAt(0) == '/') {
         str = str.substring(1);
         client.player.networkHandler.sendCommand(str);
      } else {
         String chat73 = Managers.commandSourceChatScreenHelper.getText2();
         if (str.startsWith(chat73)) {
            String chat74 = str.substring(1);
            client.inGameHud.getChatHud().addToMessageHistory(str);

            try {
               Managers.commandSourceChatScreenHelper
                  .getCommandDispatcher()
                  .execute(Managers.commandSourceChatScreenHelper.getCommandDispatcher().parse(chat74, Managers.commandSourceChatScreenHelper.getCommandSource()));
            } catch (Exception exception) {
            }
         } else {
            if (client.isInSingleplayer()) {
               ChatUtils.createChat6(str);
            } else {
               ChatUtils.getChat3(str);
            }
         }
      }
   }
}
